package com.thesis.Repository;



import com.thesis.Entity.ProgressRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProgressRecordRepository extends JpaRepository<ProgressRecord, Integer> {

    // 通过选择ID查找进度记录
    List<ProgressRecord> findBySelectionId(Integer selectionId);

    // 通过创建者ID查找进度记录
    List<ProgressRecord> findByCreatedBy(Integer createdBy);

    // 通过批准者ID查找进度记录
    List<ProgressRecord> findByApprovedBy(Integer approvedBy);

    // 通过批准状态查找进度记录
    List<ProgressRecord> findByIsApproved(Boolean isApproved);

    // 通过里程碑查找进度记录
    List<ProgressRecord> findByMilestone(String milestone);

    // 通过选择ID和批准状态查找进度记录
    List<ProgressRecord> findBySelectionIdAndIsApproved(Integer selectionId, Boolean isApproved);

    // 通过选择ID查找并按创建时间排序
    List<ProgressRecord> findBySelectionIdOrderByCreatedAtDesc(Integer selectionId);

    // 通过选择ID查找并按完成百分比排序
    List<ProgressRecord> findBySelectionIdOrderByCompletionPercentageDesc(Integer selectionId);

    // 查找需要批准的进度记录（未批准）
    List<ProgressRecord> findByIsApprovedFalse();

    // 查找已批准的进度记录
    List<ProgressRecord> findByIsApprovedTrue();

    // 统计某个选择的进度记录数量
    Long countBySelectionId(Integer selectionId);

    // 查找某个选择的最近进度记录
    ProgressRecord findFirstBySelectionIdOrderByCreatedAtDescIdDesc(Integer selectionId);

    // 查找某个选择的最高完成百分比
    @Query("SELECT MAX(pr.completionPercentage) FROM ProgressRecord pr WHERE pr.selectionId = :selectionId")
    Integer findMaxCompletionPercentageBySelectionId(@Param("selectionId") Integer selectionId);

    // 查找有附件的进度记录
    @Query("SELECT pr FROM ProgressRecord pr WHERE pr.attachmentUrl IS NOT NULL AND pr.attachmentUrl != ''")
    List<ProgressRecord> findRecordsWithAttachment();

    // 查找某个选择的里程碑记录
    @Query("SELECT pr FROM ProgressRecord pr WHERE pr.selectionId = :selectionId AND pr.milestone IS NOT NULL AND pr.milestone != ''")
    List<ProgressRecord> findMilestonesBySelectionId(@Param("selectionId") Integer selectionId);

    // 通过完成百分比范围查找进度记录
    @Query("SELECT pr FROM ProgressRecord pr WHERE pr.completionPercentage BETWEEN :min AND :max")
    List<ProgressRecord> findByCompletionPercentageBetween(@Param("min") Integer min, @Param("max") Integer max);

    // 查找某个时间范围内的进度记录
    @Query("SELECT pr FROM ProgressRecord pr WHERE pr.createdAt BETWEEN :startDate AND :endDate")
    List<ProgressRecord> findByCreatedAtBetween(@Param("startDate") java.util.Date startDate, @Param("endDate") java.util.Date endDate);

    // 查找有反馈的进度记录
    @Query("SELECT pr FROM ProgressRecord pr WHERE pr.feedback IS NOT NULL AND pr.feedback != ''")
    List<ProgressRecord> findRecordsWithFeedback();

    // 统计某个选择的平均完成百分比
    @Query("SELECT AVG(pr.completionPercentage) FROM ProgressRecord pr WHERE pr.selectionId = :selectionId")
    Double findAverageCompletionPercentageBySelectionId(@Param("selectionId") Integer selectionId);

    // 查找某个选择的进度记录并按里程碑分组
    @Query("SELECT pr.milestone, COUNT(pr) FROM ProgressRecord pr WHERE pr.selectionId = :selectionId GROUP BY pr.milestone")
    List<Object[]> groupByMilestoneForSelection(@Param("selectionId") Integer selectionId);
}
