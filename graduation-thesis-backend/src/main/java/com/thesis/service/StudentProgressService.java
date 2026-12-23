package com.thesis.service;

import com.thesis.Entity.*;
import com.thesis.Repository.ProgressAttachmentRepository;
import com.thesis.Repository.ProjectRepository;
import com.thesis.Repository.SelectionRepository;
import com.thesis.Repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class StudentProgressService {
    public record Submission(Integer studentId, Integer topicId, Integer step, String title,
                             String description, String fileUrl) {}
    public record Info(String topicId, int currentStep, String status, LocalDateTime submitTime,
                       LocalDateTime reviewTime, String reviewComment, boolean completed) {}
    private static final List<String> STAGES = List.of("选题确认", "开题报告", "中期检查", "论文提交", "答辩评审");
    private final UserRepository users;
    private final SelectionRepository selections;
    private final ProjectApplicationService applications;
    private final ProjectRepository projects;
    private final ProgressRecordService records;
    private final ProgressAttachmentRepository attachments;

    public StudentProgressService(UserRepository users, SelectionRepository selections,
                                  ProjectApplicationService applications, ProjectRepository projects,
                                  ProgressRecordService records, ProgressAttachmentRepository attachments) {
        this.users = users;
        this.selections = selections;
        this.applications = applications;
        this.projects = projects;
        this.records = records;
        this.attachments = attachments;
    }

    @Transactional(readOnly = true)
    public Info info(Integer userId, Integer studentId) {
        Selection selection = resolve(userId, studentId, false);
        return selection == null ? null : describe(selection);
    }

    public String upload(Integer userId, MultipartFile file) {
        Selection selection = resolve(userId, userId, true);
        Info info = writableStage(selection);
        byte[] bytes = checkedContents(file);
        attachments.discardDrafts(userId, LocalDateTime.now().minusHours(1));
        return attachments.save(new ProgressAttachment(userId, selection.getProjectId(), info.currentStep(),
                file.getOriginalFilename(), bytes)).getReference();
    }

    public Info submit(Integer userId, Submission form) {
        Selection selection = resolve(userId, form.studentId(), true);
        Info info = writableStage(selection);
        if (!selection.getProjectId().equals(form.topicId()) || !Integer.valueOf(info.currentStep()).equals(form.step())) {
            throw new ResponseStatusException(CONFLICT, "选题或阶段已变化，请刷新后重试");
        }
        if (!valid(form.title(), 5, 100) || !valid(form.description(), 20, 500)) {
            throw new ResponseStatusException(BAD_REQUEST, "标题需 5 至 100 字，描述需 20 至 500 字");
        }
        ProgressAttachment attachment = attachments.findDraft(form.fileUrl(), userId, form.topicId(),
                form.step(), LocalDateTime.now().minusHours(1)).orElseThrow(() ->
                new ResponseStatusException(BAD_REQUEST, "请重新上传本阶段的材料"));
        selection.startProgress();
        selection = selections.save(selection);
        ProgressRecord record = new ProgressRecord();
        record.setSelectionId(selection.getId());
        record.setCreatedBy(userId);
        record.setMilestone(STAGES.get(form.step()));
        record.setContent(form.title().strip() + "\n" + form.description().strip());
        record.setCompletionPercentage(form.step() * 25);
        record.setIsApproved(null);
        record.setAttachmentUrl(attachment.getReference());
        attachment.bind(records.submitProgressRecord(record).getId());
        return describe(selection);
    }

    // 写操作按学生串行，防止并发重复建档或重用同一份附件。查询不会创建选题记录。
    private Selection resolve(Integer userId, Integer studentId, boolean writing) {
        if (!userId.equals(studentId)) {
            throw new ResponseStatusException(FORBIDDEN, "仅可处理本人的进度");
        }
        User student = (writing ? users.lockById(userId) : users.findById(userId))
                .filter(u -> u.isStudent() && Boolean.TRUE.equals(u.getIsEnabled()))
                .orElseThrow(() -> new ResponseStatusException(FORBIDDEN, "需要有效的学生账号"));
        Selection existing = selections.findByStudentId(userId).orElse(null);
        if (existing != null) {
            return existing.isSelected() || existing.isInProgress() || existing.isCompleted()
                    || "FINALIZED".equals(existing.getStatus()) ? existing : null;
        }
        ProjectApplication approved = applications.getApprovedApplicationByStudent(userId);
        if (approved == null) return null;
        Project project = projects.findById(approved.getProjectId()).orElse(null);
        if (project == null) return null;
        Selection selection = new Selection();
        selection.setStudentId(userId);
        selection.setStudentName(student.getName());
        selection.setProjectId(project.getId());
        selection.setProjectTitle(project.getTitle());
        selection.setTeacherId(project.getTeacherId());
        selection.setTeacherName(project.getTeacherName());
        selection.setSelectionDate(approved.getReviewedAt());
        return selection;
    }

    private Info writableStage(Selection selection) {
        if (selection == null) throw new ResponseStatusException(CONFLICT, "请先完成选题确认");
        Info info = describe(selection);
        if (info.completed() || "待审核".equals(info.status())) {
            throw new ResponseStatusException(CONFLICT, "当前阶段已提交或已完成");
        }
        return info;
    }

    private Info describe(Selection selection) {
        ProgressRecord latest = selection.getId() == null ? null : records.getLatestProgressRecord(selection.getId());
        String topicId = selection.getProjectId().toString();
        int last = STAGES.size() - 1;
        if (latest == null) {
            return new Info(topicId, selection.isCompleted() ? last : 1, selection.isCompleted() ? "已完成" : "待提交",
                    null, null, null, selection.isCompleted());
        }
        int step = latest.getMilestone() == null ? -1 : STAGES.indexOf(latest.getMilestone());
        if (step < 1) {
            Integer percentage = latest.getCompletionPercentage();
            step = percentage == null ? 1 : Math.max(1, Math.min(last, (percentage + 24) / 25));
        }
        boolean approved = Boolean.TRUE.equals(latest.getIsApproved());
        boolean reviewed = approved || latest.getApprovedBy() != null;
        boolean done = selection.isCompleted() || (approved && step == last);
        String status = done ? "已完成" : approved ? "待提交" : reviewed ? "需修改" : "待审核";
        return new Info(topicId, done ? last : approved ? step + 1 : step, status, latest.getCreatedAt(),
                reviewed ? latest.getUpdatedAt() : null, latest.getFeedback(), done);
    }

    private static boolean valid(String text, int min, int max) {
        return text != null && text.strip().length() >= min && text.length() <= max;
    }

    private static byte[] checkedContents(MultipartFile file) {
        String name = file.getOriginalFilename();
        if (file.isEmpty() || name == null || !name.matches("[^/\\\\:\\p{Cntrl}]{1,200}") || !name.contains(".")) {
            throw new ResponseStatusException(BAD_REQUEST, "请上传有效文件");
        }
        if (file.getSize() > 10L * 1024 * 1024) {
            throw new ResponseStatusException(PAYLOAD_TOO_LARGE, "文件不能超过 10 MB");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(BAD_REQUEST, "无法读取上传文件");
        }
        // 仅辨别容器签名，服务端不解压、不执行，也不把附件作为静态文件提供。
        String header = new String(bytes, 0, Math.min(bytes.length, 8), StandardCharsets.ISO_8859_1);
        boolean matches = switch (name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)) {
            case "pdf" -> header.startsWith("%PDF-");
            case "zip", "docx" -> header.startsWith("PK\003\004");
            case "rar" -> header.startsWith("Rar!\032\007\000") || header.startsWith("Rar!\032\007\001\000");
            default -> false;
        };
        if (!matches) throw new ResponseStatusException(BAD_REQUEST, "仅支持格式正确的 DOCX、PDF、ZIP 或 RAR");
        return bytes;
    }
}
