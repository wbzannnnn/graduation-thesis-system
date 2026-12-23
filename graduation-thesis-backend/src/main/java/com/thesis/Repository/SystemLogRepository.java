package com.thesis.Repository;

import com.thesis.Entity.SystemLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemLogRepository extends JpaRepository<SystemLog, Integer> {

    // 基本查询
    List<SystemLog> findByUserId(Integer userId);
    List<SystemLog> findByUsername(String username);
    List<SystemLog> findByAction(String action);
    List<SystemLog> findByModule(String module);
    List<SystemLog> findByStatus(String status);

    // 排序查询
    List<SystemLog> findAllByOrderByCreatedAtDesc();

    // 统计方法
    @Query("SELECT s.action, COUNT(s) FROM SystemLog s GROUP BY s.action ORDER BY COUNT(s) DESC")
    List<Object[]> countByAction();

    @Query("SELECT s.module, COUNT(s) FROM SystemLog s GROUP BY s.module ORDER BY COUNT(s) DESC")
    List<Object[]> countByModule();

    @Query("SELECT s.status, COUNT(s) FROM SystemLog s GROUP BY s.status")
    List<Object[]> countByStatus();
}