package com.thesis.service;

import com.thesis.Entity.Project;
import java.util.List;
import java.util.Map;

public interface ProjectService {

    // 教师申报题目
    Project createProject(Project project);

    // 更新题目信息
    Project updateProject(Project project);

    // 删除题目
    boolean deleteProject(Integer id);

    // 根据ID获取题目
    Project getProjectById(Integer id);

    // 获取所有题目
    List<Project> getAllProjects();

    // 根据教师ID获取题目
    List<Project> getProjectsByTeacherId(Integer teacherId);

    // 根据状态获取题目
    List<Project> getProjectsByStatus(String status);

    // 根据专业获取题目
    List<Project> getProjectsByMajor(String major);

    // 搜索题目
    List<Project> searchProjects(String keyword);

    // 学院审核题目
    boolean reviewProject(Integer id, String status, String comment, Integer reviewerId);

    // 获取可选的题目（已审核且未满）
    List<Project> getAvailableProjects();

    // 分页获取题目
    Map<String, Object> getProjectsByPage(int page, int size, String status, String major);

    // 获取题目统计信息
    Map<String, Long> getProjectStatistics();

    // 检查题目是否可选
    boolean isProjectAvailable(Integer projectId);

    // 获取教师统计数据
    Map<String, Object> getTeacherStats(Integer teacherId);
}