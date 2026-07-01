package com.example.restapi.repository;

import com.example.restapi.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface cho Candidate – kế thừa JpaRepository để có sẵn các CRUD cơ bản
 */
@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    /**
     * Tìm ứng viên theo email
     */
    Optional<Candidate> findByEmail(String email);

    /**
     * Tìm ứng viên theo email (ngoại trừ id đã cho – dùng khi update để kiểm tra trùng)
     */
    Optional<Candidate> findByEmailAndIdNot(String email, Long id);

    /**
     * Tìm ứng viên theo vị trí ứng tuyển
     */
    List<Candidate> findByPositionContainingIgnoreCase(String position);

    /**
     * Tìm ứng viên theo trạng thái
     */
    List<Candidate> findByStatus(Candidate.CandidateStatus status);

    /**
     * Kiểm tra email đã tồn tại chưa
     */
    boolean existsByEmail(String email);

    /**
     * Tìm kiếm ứng viên theo họ tên (không phân biệt hoa/thường)
     */
    @Query("SELECT c FROM Candidate c WHERE LOWER(c.fullName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Candidate> searchByName(@Param("name") String name);
}
