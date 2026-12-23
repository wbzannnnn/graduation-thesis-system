package com.thesis.service.impl;

import com.thesis.Entity.User;
import com.thesis.Repository.UserRepository;
import com.thesis.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public User register(User user) {
        // 验证必填字段
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }
        
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new RuntimeException("姓名不能为空");
        }
        
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            throw new RuntimeException("用户角色不能为空");
        }

        // 验证角色是否有效
        String role = user.getRole().toUpperCase();
        if (!role.equals("STUDENT") && !role.equals("TEACHER") && !role.equals("ADMIN")) {
            throw new RuntimeException("无效的用户角色，必须是 STUDENT、TEACHER 或 ADMIN");
        }
        user.setRole(role);

        // 检查用户名是否已存在
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查邮箱是否已存在（如果提供了邮箱）
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()
                && userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已被注册");
        }

        // 设置默认值
        user.setCreatedAt(LocalDateTime.now());
        user.setIsEnabled(true);

        // 保存用户
        try {
            return userRepository.save(user);
        } catch (Exception e) {
            // 捕获数据库约束错误
            if (e.getMessage().contains("username") || e.getMessage().contains("用户名")) {
                throw new RuntimeException("用户名已存在");
            }
            throw new RuntimeException("注册失败: " + e.getMessage());
        }
    }

    @Override
    public User login(String username, String password, String role) {
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isEmpty()) {
            throw new RuntimeException("用户不存在");
        }

        User user = userOptional.get();

        // 检查用户是否被禁用
        if (user.getIsEnabled() != null && !user.getIsEnabled()) {
            throw new RuntimeException("用户已被禁用");
        }

        // 验证密码（简化：不强制验证角色）
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }

        // 可选：如果提供了角色参数，验证角色是否匹配（但不强制）
        if (role != null && !role.trim().isEmpty()) {
            String userRole = user.getRole();
            if (userRole != null && !userRole.equalsIgnoreCase(role)) {
                // 角色不匹配，但不阻止登录（根据需求简化）
                System.out.println("警告：用户角色 " + userRole + " 与登录角色 " + role + " 不匹配，但允许登录");
            }
        }

        return user;
    }

    @Override
    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在，ID: " + id));
    }

    @Override
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在，用户名: " + username));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> getUsersByRole(String role) {
        return userRepository.findByRole(role);
    }

    @Override
    public User updateUser(User user) {
        User existingUser = getUserById(user.getId());

        // 更新基本信息
        if (user.getName() != null) {
            existingUser.setName(user.getName());
        }

        if (user.getEmail() != null) {
            // 检查邮箱是否被其他用户使用
            Optional<User> emailUser = userRepository.findByEmail(user.getEmail());
            if (emailUser.isPresent() && !emailUser.get().getId().equals(user.getId())) {
                throw new RuntimeException("邮箱已被其他用户使用");
            }
            existingUser.setEmail(user.getEmail());
        }

        if (user.getPhone() != null) {
            existingUser.setPhone(user.getPhone());
        }

        if (user.getMajor() != null) {
            existingUser.setMajor(user.getMajor());
        }

        if (user.getClassName() != null) {
            existingUser.setClassName(user.getClassName());
        }

        if (user.getStudentId() != null) {
            existingUser.setStudentId(user.getStudentId());
        }

        if (user.getTeacherId() != null) {
            existingUser.setTeacherId(user.getTeacherId());
        }

        if (user.getRole() != null) {
            existingUser.setRole(user.getRole());
        }

        return userRepository.save(existingUser);
    }

    @Override
    public boolean deleteUser(Integer id) {
        try {
            userRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean toggleUserStatus(Integer id, Boolean enabled) {
        User user = getUserById(id);
        user.setIsEnabled(enabled);
        userRepository.save(user);
        return true;
    }

    @Override
    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        User user = getUserById(userId);

        // 验证旧密码
        if (!user.getPassword().equals(oldPassword)) {
            throw new RuntimeException("旧密码错误");
        }

        // 更新密码
        user.setPassword(newPassword);
        userRepository.save(user);
        return true;
    }

    @Override
    public boolean resetPassword(Integer userId, String newPassword) {
        User user = getUserById(userId);
        user.setPassword(newPassword);
        userRepository.save(user);
        return true;
    }

    @Override
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    @Override
    public List<User> searchUsers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return userRepository.findAll();
        }

        String searchTerm = keyword.trim();
        List<User> byUsername = userRepository.findByUsernameContaining(searchTerm);
        List<User> byName = userRepository.findByNameContaining(searchTerm);

        // 合并结果并去重
        Map<Integer, User> resultMap = new HashMap<>();
        byUsername.forEach(user -> resultMap.put(user.getId(), user));
        byName.forEach(user -> resultMap.put(user.getId(), user));

        return List.copyOf(resultMap.values());
    }

    @Override
    public Map<String, Object> getUsersByPage(int page, int size, String role) {
        // 简单分页实现
        List<User> allUsers;
        if (role != null && !role.isEmpty()) {
            allUsers = userRepository.findByRole(role);
        } else {
            allUsers = userRepository.findAll();
        }

        // 手动分页
        int total = allUsers.size();
        int totalPages = (int) Math.ceil((double) total / size);
        int start = Math.min((page - 1) * size, total);
        int end = Math.min(start + size, total);

        List<User> pageContent = allUsers.subList(start, end);

        Map<String, Object> result = new HashMap<>();
        result.put("users", pageContent);
        result.put("total", (long) total);
        result.put("pages", totalPages);
        result.put("currentPage", page);
        result.put("pageSize", size);

        return result;
    }

    @Override
    public Map<String, Long> getUserStatistics() {
        Map<String, Long> statistics = new HashMap<>();

        // 统计用户总数
        statistics.put("total", userRepository.count());

        // 统计各角色用户数
        List<Object[]> roleCounts = userRepository.countUsersByRole();
        for (Object[] count : roleCounts) {
            String role = (String) count[0];
            Long number = (Long) count[1];
            statistics.put(role.toLowerCase() + "Count", number);
        }

        // 统计启用/禁用用户数
        Long enabledCount = userRepository.countByEnabledTrue();
        Long disabledCount = userRepository.countByEnabledFalse();

        statistics.put("enabledCount", enabledCount != null ? enabledCount : 0L);
        statistics.put("disabledCount", disabledCount != null ? disabledCount : 0L);

        return statistics;
    }
}