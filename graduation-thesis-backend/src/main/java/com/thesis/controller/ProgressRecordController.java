package com.thesis.controller;

import com.thesis.Entity.ProgressRecord;
import com.thesis.service.ProgressRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/progress-records")
public class ProgressRecordController {

    @Autowired
    private ProgressRecordService progressRecordService;

    // 提交进度记录
    @PostMapping
    public ResponseEntity<?> submitProgressRecord(@RequestBody ProgressRecord progressRecord) {
        try {
            ProgressRecord created = progressRecordService.submitProgressRecord(progressRecord);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 更新进度记录
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProgressRecord(@PathVariable Integer id, @RequestBody ProgressRecord progressRecord) {
        try {
            progressRecord.setId(id);
            ProgressRecord updated = progressRecordService.updateProgressRecord(progressRecord);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 删除进度记录
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProgressRecord(@PathVariable Integer id) {
        try {
            boolean success = progressRecordService.deleteProgressRecord(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "删除成功" : "删除失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据ID获取进度记录
    @GetMapping("/{id}")
    public ResponseEntity<?> getProgressRecordById(@PathVariable Integer id) {
        try {
            ProgressRecord record = progressRecordService.getProgressRecordById(id);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 根据选择ID获取进度记录
    @GetMapping("/selection/{selectionId}")
    public ResponseEntity<?> getProgressRecordsBySelectionId(@PathVariable Integer selectionId) {
        try {
            List<ProgressRecord> records = progressRecordService.getProgressRecordsBySelectionId(selectionId);
            return ResponseEntity.ok(records);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取最新进度记录
    @GetMapping("/selection/{selectionId}/latest")
    public ResponseEntity<?> getLatestProgressRecord(@PathVariable Integer selectionId) {
        try {
            ProgressRecord record = progressRecordService.getLatestProgressRecord(selectionId);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 教师审核进度记录
    @PutMapping("/{id}/review")
    public ResponseEntity<?> reviewProgressRecord(
            @PathVariable Integer id,
            @RequestParam Boolean isApproved,
            @RequestParam(required = false) String feedback,
            @RequestParam Integer reviewerId) {
        try {
            boolean success = progressRecordService.reviewProgressRecord(id, isApproved, feedback, reviewerId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "审核成功" : "审核失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 分页获取进度记录
    @GetMapping
    public ResponseEntity<?> getProgressRecordsByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer selectionId,
            @RequestParam(required = false) Boolean isApproved) {
        try {
            Map<String, Object> result = progressRecordService.getProgressRecordsByPage(page, size, selectionId, isApproved);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取进度统计
    @GetMapping("/selection/{selectionId}/statistics")
    public ResponseEntity<?> getProgressStatistics(@PathVariable Integer selectionId) {
        try {
            Map<String, Object> statistics = progressRecordService.getProgressStatistics(selectionId);
            return ResponseEntity.ok(statistics);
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