package com.thesis.controller;

import com.thesis.Entity.Selection;
import com.thesis.service.SelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/selections")
public class SelectionController {

    @Autowired
    private SelectionService selectionService;

    // 创建双选结果
    @PostMapping
    public ResponseEntity<?> createSelection(@RequestBody Selection selection) {
        try {
            Selection created = selectionService.createSelection(selection);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 更新双选状态
    @PutMapping("/{selectionId}/status")
    public ResponseEntity<?> updateSelectionStatus(
            @PathVariable Integer selectionId,
            @RequestParam String status) {
        try {
            boolean success = selectionService.updateSelectionStatus(selectionId, status);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "状态更新成功" : "状态更新失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 删除双选结果
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSelection(@PathVariable Integer id) {
        try {
            boolean success = selectionService.deleteSelection(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "删除成功" : "删除失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据ID获取双选结果
    @GetMapping("/{id}")
    public ResponseEntity<?> getSelectionById(@PathVariable Integer id) {
        try {
            Selection selection = selectionService.getSelectionById(id);
            return ResponseEntity.ok(selection);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据学生ID获取双选结果
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getSelectionByStudentId(@PathVariable Integer studentId) {
        try {
            Selection selection = selectionService.getSelectionByStudentId(studentId);
            return ResponseEntity.ok(selection);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据项目ID获取双选结果
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getSelectionsByProjectId(@PathVariable Integer projectId) {
        try {
            List<Selection> selections = selectionService.getSelectionsByProjectId(projectId);
            return ResponseEntity.ok(selections);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据教师ID获取双选结果
    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<?> getSelectionsByTeacherId(@PathVariable Integer teacherId) {
        try {
            List<Selection> selections = selectionService.getSelectionsByTeacherId(teacherId);
            return ResponseEntity.ok(selections);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据状态获取双选结果
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getSelectionsByStatus(@PathVariable String status) {
        try {
            List<Selection> selections = selectionService.getSelectionsByStatus(status);
            return ResponseEntity.ok(selections);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取所有双选结果
    @GetMapping
    public ResponseEntity<?> getAllSelections() {
        try {
            List<Selection> selections = selectionService.getAllSelections();
            return ResponseEntity.ok(selections);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 分页获取双选结果
    @GetMapping("/page")
    public ResponseEntity<?> getSelectionsByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer studentId,
            @RequestParam(required = false) Integer projectId,
            @RequestParam(required = false) Integer teacherId,
            @RequestParam(required = false) String status) {
        try {
            Map<String, Object> result = selectionService.getSelectionsByPage(page, size, studentId, projectId, teacherId, status);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取双选统计信息
    @GetMapping("/statistics")
    public ResponseEntity<?> getSelectionStatistics() {
        try {
            Map<String, Long> statistics = selectionService.getSelectionStatistics();
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 检查学生是否已有双选结果
    @GetMapping("/check/student/{studentId}")
    public ResponseEntity<?> hasSelection(@PathVariable Integer studentId) {
        try {
            boolean hasSelection = selectionService.hasSelection(studentId);
            Map<String, Object> response = new HashMap<>();
            response.put("hasSelection", hasSelection);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 最终确认双选结果
    @PutMapping("/{selectionId}/finalize")
    public ResponseEntity<?> finalizeSelection(
            @PathVariable Integer selectionId,
            @RequestParam Integer finalizedBy) {
        try {
            boolean success = selectionService.finalizeSelection(selectionId, finalizedBy);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "最终确认成功" : "最终确认失败");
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
