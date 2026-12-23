package com.thesis.Repository;

import com.thesis.Entity.ProjectApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectApplicationRepository extends JpaRepository<ProjectApplication, Integer> {

    // 基本查询
    List<ProjectApplication> findByStudentId(Integer studentId);
    List<ProjectApplication> findByProjectId(Integer projectId);
    List<ProjectApplication> findByStatus(String status);

    // 分页查询
    Page<ProjectApplication> findByStudentId(Integer studentId, Pageable pageable);
    Page<ProjectApplication> findByProjectId(Integer projectId, Pageable pageable);
    Page<ProjectApplication> findByStatus(String status, Pageable pageable);
    Page<ProjectApplication> findByStudentIdAndProjectId(Integer studentId, Integer projectId, Pageable pageable);
    Page<ProjectApplication> findByStudentIdAndStatus(Integer studentId, String status, Pageable pageable);
    Page<ProjectApplication> findByProjectIdAndStatus(Integer projectId, String status, Pageable pageable);
    Page<ProjectApplication> findByStudentIdAndProjectIdAndStatus(Integer studentId, Integer projectId, String status, Pageable pageable);

    // 组合查询
    Optional<ProjectApplication> findByStudentIdAndProjectId(Integer studentId, Integer projectId);
    List<ProjectApplication> findByStudentIdAndStatus(Integer studentId, String status);
    List<ProjectApplication> findByProjectIdAndStatus(Integer projectId, String status);

    // 存在性检查
    boolean existsByStudentIdAndProjectId(Integer studentId, Integer projectId);

    // 检查学生是否有通过的申请
    @Query("SELECT COUNT(pa) > 0 FROM ProjectApplication pa WHERE pa.studentId = :studentId AND pa.status = 'APPROVED'")
    boolean hasApprovedApplication(@Param("studentId") Integer studentId);

    // 统计方法
    Long countByStudentId(Integer studentId);
    Long countByProjectId(Integer projectId);

    @Query("SELECT pa.status, COUNT(pa) FROM ProjectApplication pa WHERE pa.projectId = :projectId GROUP BY pa.status")
    List<Object[]> countApplicationsByStatusForProject(@Param("projectId") Integer projectId);

    Long countByStudentIdAndStatus(Integer studentId, String status);
    Long countByStatus(String status);

    // 教师相关查询
    @Query("SELECT pa FROM ProjectApplication pa, Project p WHERE pa.projectId = p.id AND p.teacherId = :teacherId AND pa.status = :status")
    List<ProjectApplication> findApplicationsForTeacherByStatus(@Param("teacherId") Integer teacherId, @Param("status") String status);

    @Query("SELECT pa FROM ProjectApplication pa, Project p WHERE pa.projectId = p.id AND p.teacherId = :teacherId")
    List<ProjectApplication> findPendingApplicationsByTeacher(@Param("teacherId") Integer teacherId);

    // 教师统计
    @Query("SELECT COUNT(pa) FROM ProjectApplication pa, Project p WHERE pa.projectId = p.id AND p.teacherId = :teacherId")
    Long countApplicationsForTeacher(@Param("teacherId") Integer teacherId);

    @Query("SELECT COUNT(pa) FROM ProjectApplication pa, Project p WHERE pa.projectId = p.id AND p.teacherId = :teacherId AND pa.status != 'PENDING'")
    Long countProcessedApplicationsForTeacher(@Param("teacherId") Integer teacherId);

    // 获取教师的所有申请（分页，按申请时间倒序）
    @Query("SELECT pa FROM ProjectApplication pa, Project p WHERE pa.projectId = p.id AND p.teacherId = :teacherId ORDER BY pa.appliedAt DESC")
    Page<ProjectApplication> findApplicationsByTeacher(@Param("teacherId") Integer teacherId, Pageable pageable);
}