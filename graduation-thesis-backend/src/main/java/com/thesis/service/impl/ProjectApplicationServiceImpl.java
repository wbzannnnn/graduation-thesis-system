package com.thesis.service.impl;

import com.thesis.Entity.Project;
import com.thesis.Entity.ProjectApplication;
import com.thesis.Repository.ProjectApplicationRepository;
import com.thesis.Repository.ProjectRepository;
import com.thesis.service.ProjectApplicationService;
import com.thesis.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ProjectApplicationServiceImpl implements ProjectApplicationService {

    @Autowired
    private ProjectApplicationRepository applicationRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectService projectService;

    @Override
    public ProjectApplication submitApplication(ProjectApplication application) {
        // 验证必要字段
        if (application.getStudentId() == null) {
            throw new RuntimeException("学生ID不能为空");
        }

        if (application.getProjectId() == null) {
            throw new RuntimeException("选题ID不能为空");
        }

        // 检查选题是否存在
        Project project = projectRepository.findById(application.getProjectId())
                .orElseThrow(() -> new RuntimeException("选题不存在"));

        // 检查学生是否已申请该选题
        if (applicationRepository.existsByStudentIdAndProjectId(
                application.getStudentId(), application.getProjectId())) {
            throw new RuntimeException("已申请过该选题");
        }

        // 设置默认值
        application.setStatus("PENDING");
        application.setAppliedAt(LocalDateTime.now());

        return applicationRepository.save(application);
    }

    @Override
    public boolean withdrawApplication(Integer applicationId, Integer studentId) {
        ProjectApplication application = getApplicationById(applicationId);

        // 验证申请属于该学生
        if (!application.getStudentId().equals(studentId)) {
            throw new RuntimeException("无权撤销此申请");
        }

        // 只能撤销待处理的申请
        if (!"PENDING".equals(application.getStatus())) {
            throw new RuntimeException("只能撤销待处理的申请");
        }

        application.setStatus("WITHDRAWN");
        application.setReviewedAt(LocalDateTime.now());
        applicationRepository.save(application);

        return true;
    }

    @Override
    public boolean reviewApplication(Integer applicationId, String status, String feedback, Integer teacherId) {
        ProjectApplication application = getApplicationById(applicationId);

        // 验证教师是否有权审核
        Project project = projectRepository.findById(application.getProjectId())
                .orElseThrow(() -> new RuntimeException("关联的选题不存在"));

        if (!project.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("无权审核此申请");
        }

        // 只能审核待处理的申请
        if (!"PENDING".equals(application.getStatus())) {
            throw new RuntimeException("只能审核待处理的申请");
        }

        // 验证状态
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new RuntimeException("无效的审核状态");
        }

        // 如果是批准，检查选题是否还有名额
        if ("APPROVED".equals(status)) {
            if (!projectService.isProjectAvailable(project.getId())) {
                throw new RuntimeException("选题已满员，无法批准");
            }
        }

        application.setStatus(status);
        application.setTeacherFeedback(feedback);
        application.setReviewedAt(LocalDateTime.now());

        applicationRepository.save(application);

        return true;
    }

    @Override
    public ProjectApplication getApplicationById(Integer id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("申请不存在，ID: " + id));
    }

    @Override
    public List<ProjectApplication> getApplicationsByStudentId(Integer studentId) {
        return applicationRepository.findByStudentId(studentId);
    }

    @Override
    public List<ProjectApplication> getApplicationsByProjectId(Integer projectId) {
        return applicationRepository.findByProjectId(projectId);
    }

    @Override
    public boolean hasApplied(Integer studentId, Integer projectId) {
        return applicationRepository.existsByStudentIdAndProjectId(studentId, projectId);
    }

    @Override
    public ProjectApplication getApprovedApplicationByStudent(Integer studentId) {
        List<ProjectApplication> approvedApplications =
                applicationRepository.findByStudentIdAndStatus(studentId, "APPROVED");

        return approvedApplications.isEmpty() ? null : approvedApplications.get(0);
    }

    @Override
    public long countApplicationsByStudent(Integer studentId) {
        return applicationRepository.countByStudentId(studentId);
    }

    @Override
    public Map<String, Object> getApplicationsByPage(int page, int size, Integer studentId, Integer projectId, String status) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "appliedAt"));
        Page<ProjectApplication> pageResult;

        if (studentId != null && projectId != null && status != null) {
            pageResult = applicationRepository.findByStudentIdAndProjectIdAndStatus(studentId, projectId, status, pageable);
        } else if (studentId != null && projectId != null) {
            pageResult = applicationRepository.findByStudentIdAndProjectId(studentId, projectId, pageable);
        } else if (studentId != null && status != null) {
            pageResult = applicationRepository.findByStudentIdAndStatus(studentId, status, pageable);
        } else if (projectId != null && status != null) {
            pageResult = applicationRepository.findByProjectIdAndStatus(projectId, status, pageable);
        } else if (studentId != null) {
            pageResult = applicationRepository.findByStudentId(studentId, pageable);
        } else if (projectId != null) {
            pageResult = applicationRepository.findByProjectId(projectId, pageable);
        } else if (status != null) {
            pageResult = applicationRepository.findByStatus(status, pageable);
        } else {
            pageResult = applicationRepository.findAll(pageable);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("applications", pageResult.getContent());
        result.put("total", pageResult.getTotalElements());
        result.put("pages", pageResult.getTotalPages());
        result.put("currentPage", page);
        result.put("pageSize", size);

        return result;
    }

    @Override
    public List<ProjectApplication> getPendingApplicationsByTeacher(Integer teacherId) {
        return applicationRepository.findPendingApplicationsByTeacher(teacherId);
    }

    @Override
    public Map<String, Object> getRecentApplicationsByTeacher(Integer teacherId, int page, int size) {
        // 不在Pageable中添加Sort，因为@Query中已经指定了ORDER BY
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<ProjectApplication> pageResult = applicationRepository.findApplicationsByTeacher(teacherId, pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getContent());
        result.put("total", pageResult.getTotalElements());
        result.put("pages", pageResult.getTotalPages());
        result.put("currentPage", page);
        result.put("pageSize", size);

        return result;
    }
}