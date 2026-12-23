package com.thesis.service;

import com.thesis.Entity.User;
import java.util.List;
import java.util.Map;

public interface UserService {

    // 用户注册（学生、教师、管理员）
    User register(User user);

    // 用户登录（带角色验证）
    User login(String username, String password, String role);

    // 根据ID获取用户
    User getUserById(Integer id);

    // 根据用户名获取用户
    User getUserByUsername(String username);

    // 获取所有用户
    List<User> getAllUsers();

    // 根据角色获取用户
    List<User> getUsersByRole(String role);

    // 更新用户信息
    User updateUser(User user);

    // 删除用户
    boolean deleteUser(Integer id);

    // 启用/禁用用户
    boolean toggleUserStatus(Integer id, Boolean enabled);

    // 修改密码
    boolean changePassword(Integer userId, String oldPassword, String newPassword);

    // 重置密码
    boolean resetPassword(Integer userId, String newPassword);

    // 检查用户名是否可用
    boolean isUsernameAvailable(String username);

    // 搜索用户
    List<User> searchUsers(String keyword);

    // 分页获取用户
    Map<String, Object> getUsersByPage(int page, int size, String role);

    // 获取用户统计信息
    Map<String, Long> getUserStatistics();
}