package com.thesis.Repository;

import com.thesis.Entity.Selection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SelectionRepository extends JpaRepository<Selection, Integer> {

    // 基本查询
    Optional<Selection> findByStudentId(Integer studentId);
    List<Selection> findByProjectId(Integer projectId);
    List<Selection> findByTeacherId(Integer teacherId);
    List<Selection> findByStatus(String status);

    // 分页查询
    Page<Selection> findByStudentId(Integer studentId, Pageable pageable);
    Page<Selection> findByProjectId(Integer projectId, Pageable pageable);
    Page<Selection> findByTeacherId(Integer teacherId, Pageable pageable);
    Page<Selection> findByStatus(String status, Pageable pageable);

    // 存在性检查
    boolean existsByStudentId(Integer studentId);

    // 统计方法
    Long countByProjectId(Integer projectId);

    @Query("SELECT s.status, COUNT(s) FROM Selection s GROUP BY s.status")
    List<Object[]> countSelectionsByStatus();

    @Query("SELECT COUNT(DISTINCT s.teacherId) FROM Selection s")
    Long countByTeacherIdGroup();

    // 专业相关查询
    @Query("SELECT s FROM Selection s, User u WHERE s.studentId = u.id AND u.major = :major")
    List<Selection> findByStudentMajor(@Param("major") String major);

    // 搜索功能
    @Query("SELECT s FROM Selection s WHERE s.studentName LIKE %:studentName%")
    List<Selection> findByStudentNameContaining(@Param("studentName") String studentName);

    @Query("SELECT s FROM Selection s WHERE s.projectTitle LIKE %:projectTitle%")
    List<Selection> findByProjectTitleContaining(@Param("projectTitle") String projectTitle);

    @Query("SELECT s FROM Selection s WHERE s.teacherName LIKE %:teacherName%")
    List<Selection> findByTeacherNameContaining(@Param("teacherName") String teacherName);
}
