package com.example.restapi.controller;

import com.example.restapi.dto.CandidateDTO;
import com.example.restapi.service.CandidateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller cho Candidate API
 * Base URL: /api/v1/candidates
 */
@RestController
@RequestMapping("/api/v1/candidates")
@RequiredArgsConstructor
@Slf4j
public class CandidateController {

    private final CandidateService candidateService;

    // ==================== GET ALL ====================

    /**
     * GET /api/v1/candidates
     * Lấy danh sách tất cả ứng viên
     */
    @GetMapping
    public ResponseEntity<List<CandidateDTO.Response>> getAllCandidates() {
        log.info("GET /api/v1/candidates - Lấy danh sách tất cả ứng viên");
        List<CandidateDTO.Response> candidates = candidateService.getAllCandidates();
        return ResponseEntity.ok(candidates);
    }

    // ==================== GET BY ID ====================

    /**
     * GET /api/v1/candidates/{id}
     * Lấy thông tin ứng viên theo ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CandidateDTO.Response> getCandidateById(@PathVariable Long id) {
        log.info("GET /api/v1/candidates/{} - Lấy thông tin ứng viên", id);
        CandidateDTO.Response candidate = candidateService.getCandidateById(id);
        return ResponseEntity.ok(candidate);
    }

    // ==================== POST (CREATE) ====================

    /**
     * POST /api/v1/candidates
     * Tạo mới ứng viên
     */
    @PostMapping
    public ResponseEntity<CandidateDTO.Response> createCandidate(
            @Valid @RequestBody CandidateDTO.Request request) {
        log.info("POST /api/v1/candidates - Tạo mới ứng viên: {}", request.getEmail());
        CandidateDTO.Response createdCandidate = candidateService.createCandidate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCandidate);
    }

    // ==================== PUT (UPDATE) ====================

    /**
     * PUT /api/v1/candidates/{id}
     * Cập nhật thông tin ứng viên theo ID
     */
    @PutMapping("/{id}")
    public ResponseEntity<CandidateDTO.Response> updateCandidate(
            @PathVariable Long id,
            @Valid @RequestBody CandidateDTO.Request request) {
        log.info("PUT /api/v1/candidates/{} - Cập nhật thông tin ứng viên", id);
        CandidateDTO.Response updatedCandidate = candidateService.updateCandidate(id, request);
        return ResponseEntity.ok(updatedCandidate);
    }

    // ==================== DELETE ====================

    /**
     * DELETE /api/v1/candidates/{id}
     * Xóa ứng viên theo ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCandidate(@PathVariable Long id) {
        log.info("DELETE /api/v1/candidates/{} - Xóa ứng viên", id);
        candidateService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }
}
