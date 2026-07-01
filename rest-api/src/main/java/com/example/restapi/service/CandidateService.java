package com.example.restapi.service;

import com.example.restapi.dto.CandidateDTO;

import java.util.List;

/**
 * Service interface định nghĩa các nghiệp vụ liên quan đến Candidate
 */
public interface CandidateService {

    /**
     * Lấy danh sách tất cả ứng viên
     */
    List<CandidateDTO.Response> getAllCandidates();

    /**
     * Lấy thông tin ứng viên theo ID
     */
    CandidateDTO.Response getCandidateById(Long id);

    /**
     * Tạo mới ứng viên
     */
    CandidateDTO.Response createCandidate(CandidateDTO.Request request);

    /**
     * Cập nhật thông tin ứng viên theo ID
     */
    CandidateDTO.Response updateCandidate(Long id, CandidateDTO.Request request);

    /**
     * Xóa ứng viên theo ID
     */
    void deleteCandidate(Long id);
}
