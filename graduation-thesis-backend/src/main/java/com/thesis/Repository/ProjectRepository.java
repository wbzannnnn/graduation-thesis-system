package com.thesis.Repository;

import com.thesis.Entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Integer> {

    // 基本查询
    List<Project> findByTeacherId(Integer teacherId);
    List<Project> findByStatus(String status);
    List<Project> findByMajor(String major);

    // 分页查询
    Page<Project> findByStatus(String status, Pageable pageable);
    Page<Project> findByMajor(String major, Pageable pageable);
    Page<Project> findByStatusAndMajor(String status, String major, Pageable pageable);

    // 搜索功能
    List<Project> findByTitleContaining(String title);

    // 获取可用选题
    @Query("SELECT p FROM Project p WHERE p.currentStudents < p.maxStudents AND p.status = 'APPROVED'")
    List<Project> findAvailableProjects();

    @Query("SELECT p FROM Project p WHERE p.teacherId = :teacherId AND p.currentStudents < p.maxStudents AND p.status = 'APPROVED'")
    List<Project> findAvailableProjectsByTeacherId(@Param("teacherId") Integer teacherId);

    @Query("SELECT p FROM Project p WHERE p.major = :major AND p.currentStudents < p.maxStudents AND p.status = 'APPROVED'")
    List<Project> findAvailableProjectsByMajor(@Param("major") String major);

    // 统计方法
    @Query("SELECT p.status, COUNT(p) FROM Project p GROUP BY p.status")
    List<Object[]> countProjectsByStatus();

    @Query("SELECT p.difficulty, COUNT(p) FROM Project p GROUP BY p.difficulty")
    List<Object[]> countProjectsByDifficulty();

    // 热门选题（修复：用@Query明确按currentStudents降序查询）
    @Query("SELECT p FROM Project p ORDER BY p.currentStudents DESC")
    Page<Project> findPopularProjects(Pageable pageable);
}