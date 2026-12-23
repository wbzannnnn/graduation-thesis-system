package com.thesis.service;

import com.thesis.Entity.ProgressRecord;
import java.util.List;
import java.util.Map;

public interface ProgressRecordService {

    // 提交进度记录
    ProgressRecord submitProgressRecord(ProgressRecord progressRecord);

    // 更新进度记录
    ProgressRecord updateProgressRecord(ProgressRecord progressRecord);

    // 删除进度记录
    boolean deleteProgressRecord(Integer id);

    // 根据ID获取进度记录
    ProgressRecord getProgressRecordById(Integer id);

    // 根据选择ID获取进度记录
    List<ProgressRecord> getProgressRecordsBySelectionId(Integer selectionId);

    // 获取最新进度记录
    ProgressRecord getLatestProgressRecord(Integer selectionId);

    // 教师审核进度记录
    boolean reviewProgressRecord(Integer recordId, Boolean isApproved, String feedback, Integer reviewerId);

    // 分页获取进度记录
    Map<String, Object> getProgressRecordsByPage(int page, int size, Integer selectionId, Boolean isApproved);

    // 获取进度统计
    Map<String, Object> getProgressStatistics(Integer selectionId);
}
