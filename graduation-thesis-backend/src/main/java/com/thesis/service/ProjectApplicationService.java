package com.thesis.service;

import com.thesis.Entity.ProjectApplication;
import java.util.List;
import java.util.Map;

public interface ProjectApplicationService {

    // 学生申请选题
    ProjectApplication submitApplication(ProjectApplication application);

    // 学生撤销申请
    boolean withdrawApplication(Integer applicationId, Integer studentId);

    // 教师审核申请
    boolean reviewApplication(Integer applicationId, String status, String feedback, Integer teacherId);

    // 根据ID获取申请
    ProjectApplication getApplicationById(Integer id);

    // 获取学生所有申请
    List<ProjectApplication> getApplicationsByStudentId(Integer studentId);

    // 获取选题所有申请
    List<ProjectApplication> getApplicationsByProjectId(Integer projectId);

    // 检查学生是否已申请选题
    boolean hasApplied(Integer studentId, Integer projectId);

    // 获取学生已通过的申请
    ProjectApplication getApprovedApplicationByStudent(Integer studentId);

    // 统计学生申请数量
    long countApplicationsByStudent(Integer studentId);

    // 分页获取申请
    Map<String, Object> getApplicationsByPage(int page, int size, Integer studentId, Integer projectId, String status);

    // 获取教师待处理的申请
    List<ProjectApplication> getPendingApplicationsByTeacher(Integer teacherId);

    // 获取教师最近的申请（分页）
    Map<String, Object> getRecentApplicationsByTeacher(Integer teacherId, int page, int size);
}
