package com.thesis.service.impl;

import com.thesis.Entity.Selection;
import com.thesis.Repository.SelectionRepository;
import com.thesis.service.SelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class SelectionServiceImpl implements SelectionService {

    @Autowired
    private SelectionRepository selectionRepository;

    @Override
    public Selection createSelection(Selection selection) {
        return selectionRepository.save(selection);
    }

    @Override
    public boolean updateSelectionStatus(Integer selectionId, String status) {
        Optional<Selection> optional = selectionRepository.findById(selectionId);
        if (optional.isPresent()) {
            Selection selection = optional.get();
            selection.setStatus(status);
            selectionRepository.save(selection);
            return true;
        }
        return false;
    }

    @Override
    public boolean deleteSelection(Integer id) {
        if (selectionRepository.existsById(id)) {
            selectionRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public Selection getSelectionById(Integer id) {
        return selectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("双选结果不存在，ID: " + id));
    }

    @Override
    public Selection getSelectionByStudentId(Integer studentId) {
        return selectionRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("该学生暂无双选结果"));
    }

    @Override
    public List<Selection> getSelectionsByProjectId(Integer projectId) {
        return selectionRepository.findByProjectId(projectId);
    }

    @Override
    public List<Selection> getSelectionsByTeacherId(Integer teacherId) {
        return selectionRepository.findByTeacherId(teacherId);
    }

    @Override
    public List<Selection> getSelectionsByStatus(String status) {
        return selectionRepository.findByStatus(status);
    }

    @Override
    public List<Selection> getAllSelections() {
        return selectionRepository.findAll();
    }

    @Override
    public Map<String, Object> getSelectionsByPage(int page, int size, Integer studentId, Integer projectId, Integer teacherId, String status) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Selection> pageResult;

        if (studentId != null) {
            pageResult = selectionRepository.findByStudentId(studentId, pageable);
        } else if (projectId != null) {
            pageResult = selectionRepository.findByProjectId(projectId, pageable);
        } else if (teacherId != null) {
            pageResult = selectionRepository.findByTeacherId(teacherId, pageable);
        } else if (status != null) {
            pageResult = selectionRepository.findByStatus(status, pageable);
        } else {
            pageResult = selectionRepository.findAll(pageable);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("selections", pageResult.getContent());
        result.put("total", pageResult.getTotalElements());
        result.put("pages", pageResult.getTotalPages());
        result.put("currentPage", page);
        result.put("pageSize", size);

        return result;
    }

    @Override
    public Map<String, Long> getSelectionStatistics() {
        Map<String, Long> stats = new HashMap<>();

        // 统计总双选数量
        stats.put("totalSelections", selectionRepository.count());

        // 按状态统计
        List<Object[]> statusStats = selectionRepository.countSelectionsByStatus();
        for (Object[] stat : statusStats) {
            stats.put("status_" + stat[0], (Long) stat[1]);
        }

        // 按教师统计
        Long teacherCount = selectionRepository.countByTeacherIdGroup();
        if (teacherCount != null) {
            stats.put("teacherSelections", teacherCount);
        }

        return stats;
    }

    @Override
    public boolean hasSelection(Integer studentId) {
        return selectionRepository.existsByStudentId(studentId);
    }

    @Override
    public boolean finalizeSelection(Integer selectionId, Integer finalizedBy) {
        Optional<Selection> optional = selectionRepository.findById(selectionId);
        if (optional.isPresent()) {
            Selection selection = optional.get();
            // 假设状态变为"FINALIZED"表示最终确认
            selection.setStatus("FINALIZED");
            // 可以记录确认人
            selectionRepository.save(selection);
            return true;
        }
        return false;
    }
}