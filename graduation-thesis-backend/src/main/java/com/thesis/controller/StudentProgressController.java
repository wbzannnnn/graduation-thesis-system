package com.thesis.controller;

import com.thesis.service.LoginTokens;
import com.thesis.service.StudentProgressService;
import com.thesis.service.StudentProgressService.Info;
import com.thesis.service.StudentProgressService.Submission;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;

@RestController
@RequestMapping("/api/progress")
public class StudentProgressController {
    private final StudentProgressService progress;
    private final LoginTokens tokens;

    public StudentProgressController(StudentProgressService progress, LoginTokens tokens) {
        this.progress = progress;
        this.tokens = tokens;
    }

    @GetMapping("/student/info")
    public ResponseEntity<Info> info(HttpServletRequest request, @RequestParam Integer studentId) {
        Info info = progress.info(currentUser(request), studentId);
        return info == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(info);
    }

    @PostMapping("/upload")
    public Map<String, String> upload(HttpServletRequest request, @RequestParam MultipartFile file) {
        return Map.of("fileUrl", progress.upload(currentUser(request), file));
    }

    @PostMapping("/student/submit")
    public Info submit(HttpServletRequest request, @RequestBody Submission submission) {
        return progress.submit(currentUser(request), submission);
    }

    private Integer currentUser(HttpServletRequest request) {
        // 现有管理功能仅适用于本机演示，不能依赖代理传入的转发头判断来源。
        try {
            if (InetAddress.getByName(request.getRemoteAddr()).isLoopbackAddress()) {
                return tokens.requireUser(request.getHeader("Authorization"));
            }
        } catch (UnknownHostException ignored) {
            // 无法核实来源时拒绝访问。
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "进度功能仅限本机演示");
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> error(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("message", ex.getReason()));
    }
}
