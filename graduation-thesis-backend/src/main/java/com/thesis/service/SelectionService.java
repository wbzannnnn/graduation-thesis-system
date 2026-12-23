package com.thesis.service;

import com.thesis.Entity.Selection;
import java.util.List;
import java.util.Map;

public interface SelectionService {

    // 创建双选结果（学生选定题目）
    Selection createSelection(Selection selection);

    // 更新双选状态（开始进度、完成、终止）
    boolean updateSelectionStatus(Integer selectionId, String status);

    // 删除双选结果
    boolean deleteSelection(Integer id);

    // 根据ID获取双选结果
    Selection getSelectionById(Integer id);

    // 根据学生ID获取双选结果
    Selection getSelectionByStudentId(Integer studentId);

    // 根据项目ID获取双选结果
    List<Selection> getSelectionsByProjectId(Integer projectId);

    // 根据教师ID获取双选结果
    List<Selection> getSelectionsByTeacherId(Integer teacherId);

    // 根据状态获取双选结果
    List<Selection> getSelectionsByStatus(String status);

    // 获取所有双选结果
    List<Selection> getAllSelections();

    // 分页获取双选结果
    Map<String, Object> getSelectionsByPage(int page, int size, Integer studentId, Integer projectId, Integer teacherId, String status);

    // 获取双选统计信息
    Map<String, Long> getSelectionStatistics();

    // 检查学生是否已有双选结果
    boolean hasSelection(Integer studentId);

    // 最终确认双选结果
    boolean finalizeSelection(Integer selectionId, Integer finalizedBy);
}
