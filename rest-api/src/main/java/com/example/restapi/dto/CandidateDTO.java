package com.example.restapi.dto;

import com.example.restapi.entity.Candidate;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO cho request tạo / cập nhật Candidate
 */
public class CandidateDTO {

    // ==================== REQUEST DTO ====================

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên không được vượt quá 100 ký tự")
        private String fullName;

        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không hợp lệ")
        @Size(max = 150, message = "Email không được vượt quá 150 ký tự")
        private String email;

        @Pattern(regexp = "^[0-9+\\-\\s]{9,20}$", message = "Số điện thoại không hợp lệ")
        private String phone;

        @NotBlank(message = "Vị trí ứng tuyển không được để trống")
        @Size(max = 100, message = "Vị trí không được vượt quá 100 ký tự")
        private String position;

        @Min(value = 0, message = "Số năm kinh nghiệm phải >= 0")
        @Max(value = 50, message = "Số năm kinh nghiệm phải <= 50")
        private Integer experienceYears;

        private String skills;

        @Size(max = 200, message = "Học vấn không được vượt quá 200 ký tự")
        private String education;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dateOfBirth;

        private Candidate.CandidateStatus status;
    }

    // ==================== RESPONSE DTO ====================

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {

        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private String position;
        private Integer experienceYears;
        private String skills;
        private String education;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dateOfBirth;

        private Candidate.CandidateStatus status;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate applyDate;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAt;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updatedAt;
    }
}
