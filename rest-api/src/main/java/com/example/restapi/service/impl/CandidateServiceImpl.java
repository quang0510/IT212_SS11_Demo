package com.example.restapi.service.impl;

import com.example.restapi.dto.CandidateDTO;
import com.example.restapi.entity.Candidate;
import com.example.restapi.exception.DuplicateResourceException;
import com.example.restapi.exception.ResourceNotFoundException;
import com.example.restapi.repository.CandidateRepository;
import com.example.restapi.service.CandidateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation của CandidateService – chứa toàn bộ business logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CandidateServiceImpl implements CandidateService {

    private final CandidateRepository candidateRepository;

    // ==================== GET ALL ====================

    @Override
    @Transactional(readOnly = true)
    public List<CandidateDTO.Response> getAllCandidates() {
        log.info("Lấy danh sách tất cả ứng viên");
        return candidateRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ==================== GET BY ID ====================

    @Override
    @Transactional(readOnly = true)
    public CandidateDTO.Response getCandidateById(Long id) {
        log.info("Lấy thông tin ứng viên với ID: {}", id);
        Candidate candidate = findCandidateById(id);
        return mapToResponse(candidate);
    }

    // ==================== CREATE ====================

    @Override
    public CandidateDTO.Response createCandidate(CandidateDTO.Request request) {
        log.info("Tạo mới ứng viên với email: {}", request.getEmail());

        // Kiểm tra email trùng lặp
        if (candidateRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Ứng viên", "email", request.getEmail());
        }

        Candidate candidate = mapToEntity(request);
        Candidate savedCandidate = candidateRepository.save(candidate);

        log.info("Đã tạo ứng viên mới với ID: {}", savedCandidate.getId());
        return mapToResponse(savedCandidate);
    }

    // ==================== UPDATE ====================

    @Override
    public CandidateDTO.Response updateCandidate(Long id, CandidateDTO.Request request) {
        log.info("Cập nhật ứng viên với ID: {}", id);

        Candidate existingCandidate = findCandidateById(id);

        // Kiểm tra email trùng với ứng viên khác
        candidateRepository.findByEmailAndIdNot(request.getEmail(), id)
                .ifPresent(c -> {
                    throw new DuplicateResourceException("Ứng viên", "email", request.getEmail());
                });

        // Cập nhật thông tin
        existingCandidate.setFullName(request.getFullName());
        existingCandidate.setEmail(request.getEmail());
        existingCandidate.setPhone(request.getPhone());
        existingCandidate.setPosition(request.getPosition());
        existingCandidate.setExperienceYears(request.getExperienceYears());
        existingCandidate.setSkills(request.getSkills());
        existingCandidate.setEducation(request.getEducation());
        existingCandidate.setDateOfBirth(request.getDateOfBirth());

        if (request.getStatus() != null) {
            existingCandidate.setStatus(request.getStatus());
        }

        Candidate updatedCandidate = candidateRepository.save(existingCandidate);
        log.info("Đã cập nhật ứng viên với ID: {}", id);
        return mapToResponse(updatedCandidate);
    }

    // ==================== DELETE ====================

    @Override
    public void deleteCandidate(Long id) {
        log.info("Xóa ứng viên với ID: {}", id);
        Candidate candidate = findCandidateById(id);
        candidateRepository.delete(candidate);
        log.info("Đã xóa ứng viên với ID: {}", id);
    }

    // ==================== HELPER METHODS ====================

    /**
     * Tìm Candidate theo ID, ném exception nếu không tìm thấy
     */
    private Candidate findCandidateById(Long id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ứng viên", "id", id));
    }

    /**
     * Map Request DTO → Entity
     */
    private Candidate mapToEntity(CandidateDTO.Request request) {
        return Candidate.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .position(request.getPosition())
                .experienceYears(request.getExperienceYears())
                .skills(request.getSkills())
                .education(request.getEducation())
                .dateOfBirth(request.getDateOfBirth())
                .status(request.getStatus() != null ? request.getStatus() : Candidate.CandidateStatus.PENDING)
                .build();
    }

    /**
     * Map Entity → Response DTO
     */
    private CandidateDTO.Response mapToResponse(Candidate candidate) {
        return CandidateDTO.Response.builder()
                .id(candidate.getId())
                .fullName(candidate.getFullName())
                .email(candidate.getEmail())
                .phone(candidate.getPhone())
                .position(candidate.getPosition())
                .experienceYears(candidate.getExperienceYears())
                .skills(candidate.getSkills())
                .education(candidate.getEducation())
                .dateOfBirth(candidate.getDateOfBirth())
                .status(candidate.getStatus())
                .applyDate(candidate.getApplyDate())
                .createdAt(candidate.getCreatedAt())
                .updatedAt(candidate.getUpdatedAt())
                .build();
    }
}
