package com.thesis.Repository;

import com.thesis.Entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> lockById(@Param("id") Integer id);

    // 基本查询
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByStudentId(String studentId);
    Optional<User> findByTeacherId(String teacherId);

    // 根据角色查询
    List<User> findByRole(String role);

    // 根据专业查询
    List<User> findByMajor(String major);

    // 根据班级查询
    List<User> findByClassName(String className);

    // 搜索功能
    List<User> findByUsernameContaining(String keyword);
    List<User> findByNameContaining(String keyword);

    // 存在性检查
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByStudentId(String studentId);
    boolean existsByTeacherId(String teacherId);

    // 统计方法
    @Query("SELECT u.role, COUNT(u) FROM User u GROUP BY u.role")
    List<Object[]> countUsersByRole();

    @Query("SELECT COUNT(u) FROM User u WHERE u.isEnabled = true")
    Long countByEnabledTrue();

    @Query("SELECT COUNT(u) FROM User u WHERE u.isEnabled = false")
    Long countByEnabledFalse();

    @Query("SELECT COUNT(u) FROM User u WHERE u.major = :major AND u.role = :role")
    Long countByMajorAndRole(@Param("major") String major, @Param("role") String role);
}
