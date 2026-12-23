package com.thesis.controller;

import com.thesis.Entity.ProjectApplication;
import com.thesis.service.ProjectApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/project-applications")
public class ProjectApplicationController {

    @Autowired
    private ProjectApplicationService projectApplicationService;

    // 学生申请选题
    @PostMapping
    public ResponseEntity<?> submitApplication(@RequestBody ProjectApplication application) {
        try {
            ProjectApplication created = projectApplicationService.submitApplication(application);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 学生撤销申请
    @PutMapping("/{applicationId}/withdraw")
    public ResponseEntity<?> withdrawApplication(
            @PathVariable Integer applicationId,
            @RequestParam Integer studentId) {
        try {
            boolean success = projectApplicationService.withdrawApplication(applicationId, studentId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "撤销成功" : "撤销失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 教师审核申请
    @PutMapping("/{applicationId}/review")
    public ResponseEntity<?> reviewApplication(
            @PathVariable Integer applicationId,
            @RequestParam String status,
            @RequestParam(required = false) String feedback,
            @RequestParam Integer teacherId) {
        try {
            boolean success = projectApplicationService.reviewApplication(applicationId, status, feedback, teacherId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "审核成功" : "审核失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据ID获取申请
    @GetMapping("/{id}")
    public ResponseEntity<?> getApplicationById(@PathVariable Integer id) {
        try {
            ProjectApplication application = projectApplicationService.getApplicationById(id);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取学生所有申请
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getApplicationsByStudent(@PathVariable Integer studentId) {
        try {
            List<ProjectApplication> applications = projectApplicationService.getApplicationsByStudentId(studentId);
            return ResponseEntity.ok(applications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取选题所有申请
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getApplicationsByProject(@PathVariable Integer projectId) {
        try {
            List<ProjectApplication> applications = projectApplicationService.getApplicationsByProjectId(projectId);
            return ResponseEntity.ok(applications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 检查学生是否已申请选题
    @GetMapping("/check")
    public ResponseEntity<?> hasApplied(
            @RequestParam Integer studentId,
            @RequestParam Integer projectId) {
        try {
            boolean hasApplied = projectApplicationService.hasApplied(studentId, projectId);
            Map<String, Object> response = new HashMap<>();
            response.put("hasApplied", hasApplied);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取学生已通过的申请
    @GetMapping("/student/{studentId}/approved")
    public ResponseEntity<?> getApprovedApplicationByStudent(@PathVariable Integer studentId) {
        try {
            ProjectApplication application = projectApplicationService.getApprovedApplicationByStudent(studentId);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 统计学生申请数量
    @GetMapping("/student/{studentId}/count")
    public ResponseEntity<?> countApplicationsByStudent(@PathVariable Integer studentId) {
        try {
            long count = projectApplicationService.countApplicationsByStudent(studentId);
            Map<String, Object> response = new HashMap<>();
            response.put("count", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 分页获取申请
    @GetMapping("/page")
    public ResponseEntity<?> getApplicationsByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer studentId,
            @RequestParam(required = false) Integer projectId,
            @RequestParam(required = false) String status) {
        try {
            Map<String, Object> result = projectApplicationService.getApplicationsByPage(page, size, studentId, projectId, status);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取教师待处理的申请
    @GetMapping("/teacher/{teacherId}/pending")
    public ResponseEntity<?> getPendingApplicationsByTeacher(@PathVariable Integer teacherId) {
        try {
            List<ProjectApplication> applications = projectApplicationService.getPendingApplicationsByTeacher(teacherId);
            return ResponseEntity.ok(applications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取教师最近的申请（分页）
    @GetMapping("/teacher/recent")
    public ResponseEntity<?> getRecentApplicationsByTeacher(
            @RequestParam Integer teacherId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            Map<String, Object> result = projectApplicationService.getRecentApplicationsByTeacher(teacherId, pageNum, pageSize);
            return ResponseEntity.ok(result);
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
