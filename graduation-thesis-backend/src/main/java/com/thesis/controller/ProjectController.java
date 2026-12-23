package com.thesis.controller;

import com.thesis.Entity.Project;
import com.thesis.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    // 教师申报题目
    @PostMapping
    public ResponseEntity<?> createProject(@RequestBody Project project) {
        try {
            Project created = projectService.createProject(project);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 更新题目信息
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Integer id, @RequestBody Project project) {
        try {
            project.setId(id);
            Project updated = projectService.updateProject(project);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 删除题目
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Integer id) {
        try {
            boolean success = projectService.deleteProject(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "删除成功" : "删除失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据ID获取题目
    @GetMapping("/{id}")
    public ResponseEntity<?> getProjectById(@PathVariable Integer id) {
        try {
            Project project = projectService.getProjectById(id);
            return ResponseEntity.ok(project);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取所有题目
    @GetMapping
    public ResponseEntity<?> getAllProjects() {
        try {
            List<Project> projects = projectService.getAllProjects();
            return ResponseEntity.ok(projects);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据教师ID获取题目
    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<?> getProjectsByTeacherId(@PathVariable Integer teacherId) {
        try {
            List<Project> projects = projectService.getProjectsByTeacherId(teacherId);
            return ResponseEntity.ok(projects);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据状态获取题目
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getProjectsByStatus(@PathVariable String status) {
        try {
            List<Project> projects = projectService.getProjectsByStatus(status);
            return ResponseEntity.ok(projects);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据专业获取题目
    @GetMapping("/major/{major}")
    public ResponseEntity<?> getProjectsByMajor(@PathVariable String major) {
        try {
            List<Project> projects = projectService.getProjectsByMajor(major);
            return ResponseEntity.ok(projects);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 搜索题目
    @GetMapping("/search")
    public ResponseEntity<?> searchProjects(@RequestParam String keyword) {
        try {
            List<Project> projects = projectService.searchProjects(keyword);
            return ResponseEntity.ok(projects);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 学院审核题目
    @PutMapping("/{id}/review")
    public ResponseEntity<?> reviewProject(
            @PathVariable Integer id,
            @RequestParam String status,
            @RequestParam(required = false) String comment,
            @RequestParam Integer reviewerId) {
        try {
            boolean success = projectService.reviewProject(id, status, comment, reviewerId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "审核成功" : "审核失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取可选的题目（已审核且未满）
    @GetMapping("/available")
    public ResponseEntity<?> getAvailableProjects() {
        try {
            List<Project> projects = projectService.getAvailableProjects();
            return ResponseEntity.ok(projects);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 分页获取题目
    @GetMapping("/page")
    public ResponseEntity<?> getProjectsByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String major) {
        try {
            Map<String, Object> result = projectService.getProjectsByPage(page, size, status, major);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取题目统计信息
    @GetMapping("/statistics")
    public ResponseEntity<?> getProjectStatistics() {
        try {
            Map<String, Long> statistics = projectService.getProjectStatistics();
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取教师统计数据
    @GetMapping("/teacher/stats")
    public ResponseEntity<?> getTeacherStats(@RequestParam Integer teacherId) {
        try {
            Map<String, Object> stats = projectService.getTeacherStats(teacherId);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 检查题目是否可选
    @GetMapping("/{id}/available-check")
    public ResponseEntity<?> isProjectAvailable(@PathVariable Integer id) {
        try {
            boolean available = projectService.isProjectAvailable(id);
            Map<String, Object> response = new HashMap<>();
            response.put("available", available);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}