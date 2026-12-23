package com.thesis.service.impl;

import com.thesis.Entity.ProgressRecord;
import com.thesis.Repository.ProgressRecordRepository;
import com.thesis.service.ProgressRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
 class ProgressRecordServiceImpl implements ProgressRecordService {

    @Autowired
    private ProgressRecordRepository progressRecordRepository;

    @Override
    public ProgressRecord submitProgressRecord(ProgressRecord progressRecord) {
        // 设置默认值
        progressRecord.setCreatedAt(LocalDateTime.now());

        return progressRecordRepository.save(progressRecord);
    }

    @Override
    public ProgressRecord updateProgressRecord(ProgressRecord progressRecord) {
        // 检查记录是否存在
        if (!progressRecordRepository.existsById(progressRecord.getId())) {
            throw new RuntimeException("进度记录不存在，ID: " + progressRecord.getId());
        }

        return progressRecordRepository.save(progressRecord);
    }

    @Override
    public boolean deleteProgressRecord(Integer id) {
        // 检查记录是否存在
        if (!progressRecordRepository.existsById(id)) {
            return false;
        }

        progressRecordRepository.deleteById(id);
        return true;
    }

    @Override
    public ProgressRecord getProgressRecordById(Integer id) {
        return progressRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("进度记录不存在，ID: " + id));
    }

    @Override
    public List<ProgressRecord> getProgressRecordsBySelectionId(Integer selectionId) {
        return progressRecordRepository.findBySelectionId(selectionId);
    }

    @Override
    public ProgressRecord getLatestProgressRecord(Integer selectionId) {
        return progressRecordRepository.findFirstBySelectionIdOrderByCreatedAtDescIdDesc(selectionId);
    }

    @Override
    public boolean reviewProgressRecord(Integer recordId, Boolean isApproved, String feedback, Integer reviewerId) {
        ProgressRecord record = getProgressRecordById(recordId);

        record.setIsApproved(isApproved);
        record.setFeedback(feedback);
        record.setApprovedBy(reviewerId);

        progressRecordRepository.save(record);
        return true;
    }

    @Override
    public Map<String, Object> getProgressRecordsByPage(int page, int size, Integer selectionId, Boolean isApproved) {
        // 获取所有符合条件的记录
        List<ProgressRecord> allRecords;

        if (selectionId != null && isApproved != null) {
            allRecords = progressRecordRepository.findBySelectionIdAndIsApproved(selectionId, isApproved);
        } else if (selectionId != null) {
            allRecords = progressRecordRepository.findBySelectionId(selectionId);
        } else if (isApproved != null) {
            allRecords = progressRecordRepository.findByIsApproved(isApproved);
        } else {
            allRecords = progressRecordRepository.findAll();
        }

        // 手动分页
        int total = allRecords.size();
        int totalPages = (int) Math.ceil((double) total / size);
        int start = Math.min((page - 1) * size, total);
        int end = Math.min(start + size, total);

        List<ProgressRecord> pageContent = allRecords.subList(start, end);

        Map<String, Object> result = new HashMap<>();
        result.put("progressRecords", pageContent);
        result.put("total", total);
        result.put("pages", totalPages);
        result.put("currentPage", page);
        result.put("pageSize", size);

        return result;
    }

    @Override
    public Map<String, Object> getProgressStatistics(Integer selectionId) {
        Map<String, Object> stats = new HashMap<>();

        // 获取该选择的所有进度记录
        List<ProgressRecord> records = getProgressRecordsBySelectionId(selectionId);

        // 统计总数
        stats.put("totalRecords", records.size());

        // 统计待审核的记录数
        long pendingCount = records.stream()
                .filter(r -> r.getIsApproved() == null)
                .count();
        stats.put("pendingRecords", pendingCount);

        // 统计已通过的记录数
        long approvedCount = records.stream()
                .filter(r -> Boolean.TRUE.equals(r.getIsApproved()))
                .count();
        stats.put("approvedRecords", approvedCount);

        // 统计未通过的记录数
        long rejectedCount = records.stream()
                .filter(r -> Boolean.FALSE.equals(r.getIsApproved()))
                .count();
        stats.put("rejectedRecords", rejectedCount);

        // 获取最新记录
        ProgressRecord latestRecord = getLatestProgressRecord(selectionId);
        stats.put("latestRecord", latestRecord);

        // 统计里程碑记录
        List<ProgressRecord> milestones = progressRecordRepository.findMilestonesBySelectionId(selectionId);
        stats.put("milestones", milestones.size());

        // 按完成百分比排序
        List<ProgressRecord> byPercentage = progressRecordRepository.findBySelectionIdOrderByCompletionPercentageDesc(selectionId);
        if (!byPercentage.isEmpty() && byPercentage.get(0).getCompletionPercentage() != null) {
            stats.put("highestPercentage", byPercentage.get(0).getCompletionPercentage());
        }

        return stats;
    }
}
