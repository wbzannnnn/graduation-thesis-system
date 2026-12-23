package com.thesis.service.impl;

import com.thesis.Entity.Project;
import com.thesis.Entity.ProjectApplication;
import com.thesis.Entity.Selection;
import com.thesis.Repository.ProjectApplicationRepository;
import com.thesis.Repository.ProjectRepository;
import com.thesis.Repository.SelectionRepository;
import com.thesis.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;  // 添加这行导入

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectApplicationRepository projectApplicationRepository;

    @Autowired
    private SelectionRepository selectionRepository;

    @Override
    public Project createProject(Project project) {
        // 验证必要字段
        if (project.getTitle() == null || project.getTitle().trim().isEmpty()) {
            throw new RuntimeException("选题标题不能为空");
        }

        if (project.getTeacherId() == null) {
            throw new RuntimeException("教师ID不能为空");
        }

        // 设置默认值
        project.setStatus("PENDING");
        project.setCurrentStudents(0);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());

        // 如果没有设置最大学生数，默认为1
        if (project.getMaxStudents() == null || project.getMaxStudents() <= 0) {
            project.setMaxStudents(1);
        }

        return projectRepository.save(project);
    }

    @Override
    public Project updateProject(Project project) {
        Project existingProject = getProjectById(project.getId());

        // 只有特定状态可以更新
        if (!"PENDING".equals(existingProject.getStatus()) &&
                !"APPROVED".equals(existingProject.getStatus())) {
            throw new RuntimeException("当前状态的选题不能修改");
        }

        // 验证权限：只有创建教师可以修改
        if (!existingProject.getTeacherId().equals(project.getTeacherId())) {
            throw new RuntimeException("只能修改自己的选题");
        }

        // 更新可修改的字段
        if (project.getTitle() != null) {
            existingProject.setTitle(project.getTitle());
        }

        if (project.getDescription() != null) {
            existingProject.setDescription(project.getDescription());
        }

        if (project.getRequirements() != null) {
            existingProject.setRequirements(project.getRequirements());
        }

        if (project.getMaxStudents() != null && project.getMaxStudents() > 0) {
            // 确保最大学生数不小于当前学生数
            if (project.getMaxStudents() < existingProject.getCurrentStudents()) {
                throw new RuntimeException("最大学生数不能小于当前学生数");
            }
            existingProject.setMaxStudents(project.getMaxStudents());
        }

        if (project.getMajor() != null) {
            existingProject.setMajor(project.getMajor());
        }

        existingProject.setUpdatedAt(LocalDateTime.now());

        return projectRepository.save(existingProject);
    }

    @Override
    public boolean deleteProject(Integer id) {
        Project project = getProjectById(id);

        // 只有待审核或已拒绝的选题可以删除
        if (!"PENDING".equals(project.getStatus()) &&
                !"REJECTED".equals(project.getStatus())) {
            throw new RuntimeException("当前状态的选题不能删除");
        }

        projectRepository.deleteById(id);
        return true;
    }

    @Override
    public Project getProjectById(Integer id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("选题不存在，ID: " + id));
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    public List<Project> getProjectsByTeacherId(Integer teacherId) {
        return projectRepository.findByTeacherId(teacherId);
    }

    @Override
    public List<Project> getProjectsByStatus(String status) {
        return projectRepository.findByStatus(status);
    }

    @Override
    public List<Project> getProjectsByMajor(String major) {
        return projectRepository.findByMajor(major);
    }

    @Override
    public List<Project> searchProjects(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return projectRepository.findAll();
        }
        return projectRepository.findByTitleContaining(keyword.trim());
    }

    @Override
    public boolean reviewProject(Integer id, String status, String comment, Integer reviewerId) {
        Project project = getProjectById(id);

        // 只能审核待审核的选题
        if (!"PENDING".equals(project.getStatus())) {
            throw new RuntimeException("只有待审核的选题可以审核");
        }

        // 验证状态
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new RuntimeException("无效的审核状态");
        }

        project.setStatus(status);
        project.setApprovalComment(comment);
        project.setApprovedBy(reviewerId);
        project.setApprovedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());

        projectRepository.save(project);
        return true;
    }

    @Override
    public List<Project> getAvailableProjects() {
        return projectRepository.findAvailableProjects();
    }

    @Override
    public Map<String, Object> getProjectsByPage(int page, int size, String status, String major) {
        // 手动分页实现
        List<Project> allProjects;

        if (status != null && !status.isEmpty() && major != null && !major.isEmpty()) {

            allProjects = projectRepository.findByStatus(status).stream()
                    .filter(p -> major.equals(p.getMajor()))
                    .collect(Collectors.toList());
        } else if (status != null && !status.isEmpty()) {
            allProjects = projectRepository.findByStatus(status);
        } else if (major != null && !major.isEmpty()) {
            allProjects = projectRepository.findByMajor(major);
        } else {
            allProjects = projectRepository.findAll();
        }

        // 手动分页
        int total = allProjects.size();
        int totalPages = (int) Math.ceil((double) total / size);
        int start = Math.min((page - 1) * size, total);
        int end = Math.min(start + size, total);

        List<Project> pageContent = allProjects.subList(start, end);

        Map<String, Object> result = new HashMap<>();
        result.put("projects", pageContent);
        result.put("total", (long) total);
        result.put("pages", totalPages);
        result.put("currentPage", page);
        result.put("pageSize", size);

        return result;
    }

    @Override
    public Map<String, Long> getProjectStatistics() {
        Map<String, Long> statistics = new HashMap<>();

        // 统计选题总数
        statistics.put("total", projectRepository.count());

        // 统计各状态选题数
        List<Object[]> statusCounts = projectRepository.countProjectsByStatus();
        for (Object[] count : statusCounts) {
            String status = (String) count[0];
            Long number = (Long) count[1];
            statistics.put(status.toLowerCase() + "Count", number);
        }

        return statistics;
    }

    @Override
    public boolean isProjectAvailable(Integer projectId) {
        Project project = getProjectById(projectId);
        return "APPROVED".equals(project.getStatus()) &&
                project.getCurrentStudents() < project.getMaxStudents();
    }

    // 辅助方法：增加当前学生数（供其他Service调用）
    public boolean incrementCurrentStudents(Integer projectId) {
        Project project = getProjectById(projectId);

        if (project.getCurrentStudents() >= project.getMaxStudents()) {
            throw new RuntimeException("选题已满员");
        }

        project.setCurrentStudents(project.getCurrentStudents() + 1);
        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.save(project);
        return true;
    }

    // 辅助方法：减少当前学生数（供其他Service调用）
    public boolean decrementCurrentStudents(Integer projectId) {
        Project project = getProjectById(projectId);

        if (project.getCurrentStudents() <= 0) {
            project.setCurrentStudents(0);
        } else {
            project.setCurrentStudents(project.getCurrentStudents() - 1);
        }

        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.save(project);
        return true;
    }

    @Override
    public Map<String, Object> getTeacherStats(Integer teacherId) {
        Map<String, Object> stats = new HashMap<>();

        // 统计已申报题目数（教师的所有题目）
        List<Project> allProjects = projectRepository.findByTeacherId(teacherId);
        stats.put("declaredCount", (long) allProjects.size());

        // 统计审核通过的题目数
        long approvedCount = allProjects.stream()
                .filter(p -> "APPROVED".equals(p.getStatus()))
                .count();
        stats.put("approvedCount", approvedCount);

        // 统计待确认申请数（该教师题目的PENDING申请）
        List<ProjectApplication> pendingApplications =
                projectApplicationRepository.findPendingApplicationsByTeacher(teacherId);
        stats.put("appliedCount", (long) pendingApplications.size());

        // 统计已确认学生数（Selection中CONFIRMED状态且teacherId为该教师）
        List<Selection> selections = selectionRepository.findByTeacherId(teacherId);
        long selectedCount = selections.stream()
                .filter(s -> "CONFIRMED".equals(s.getStatus()))
                .count();
        stats.put("selectedCount", selectedCount);

        return stats;
    }
}