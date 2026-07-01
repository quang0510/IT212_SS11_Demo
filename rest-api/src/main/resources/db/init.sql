-- ================================================================
-- Script khởi tạo database cho dự án REST API - Candidate
-- ================================================================

-- Tạo database nếu chưa tồn tại
CREATE DATABASE IF NOT EXISTS candidate_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE candidate_db;

-- Tạo bảng candidates
CREATE TABLE IF NOT EXISTS candidates (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name        VARCHAR(100)  NOT NULL COMMENT 'Họ và tên ứng viên',
    email            VARCHAR(150)  NOT NULL UNIQUE COMMENT 'Email liên hệ',
    phone            VARCHAR(20)   NULL COMMENT 'Số điện thoại',
    position         VARCHAR(100)  NOT NULL COMMENT 'Vị trí ứng tuyển',
    experience_years INT           NULL COMMENT 'Số năm kinh nghiệm',
    skills           TEXT          NULL COMMENT 'Kỹ năng (danh sách phân cách bằng dấu phẩy)',
    education        VARCHAR(200)  NULL COMMENT 'Trình độ học vấn',
    date_of_birth    DATE          NULL COMMENT 'Ngày sinh',
    status           VARCHAR(20)   NOT NULL DEFAULT 'PENDING' COMMENT 'Trạng thái: PENDING, INTERVIEWING, ACCEPTED, REJECTED',
    apply_date       DATE          NULL COMMENT 'Ngày nộp hồ sơ',
    created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời gian tạo',
    updated_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Thời gian cập nhật'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Bảng thông tin ứng viên';

-- ================================================================
-- Dữ liệu mẫu
-- ================================================================

INSERT INTO candidates (full_name, email, phone, position, experience_years, skills, education, date_of_birth, status, apply_date)
VALUES
    ('Nguyễn Văn An', 'nguyenvanan@example.com', '0901234567', 'Java Backend Developer', 3,
     'Java, Spring Boot, MySQL, REST API', 'Đại học Công nghệ thông tin - ĐH Quốc gia TP.HCM',
     '1998-05-15', 'PENDING', CURDATE()),

    ('Trần Thị Bình', 'tranthib@example.com', '0912345678', 'Frontend Developer', 2,
     'ReactJS, TypeScript, HTML, CSS, TailwindCSS', 'Đại học Khoa học Tự nhiên - ĐH Quốc gia TP.HCM',
     '1999-08-22', 'INTERVIEWING', CURDATE()),

    ('Lê Văn Cường', 'levanc@example.com', '0923456789', 'DevOps Engineer', 5,
     'Docker, Kubernetes, AWS, CI/CD, Linux', 'Đại học Bách Khoa TP.HCM',
     '1996-03-10', 'ACCEPTED', DATE_SUB(CURDATE(), INTERVAL 7 DAY)),

    ('Phạm Thị Dung', 'phamthid@example.com', '0934567890', 'Business Analyst', 4,
     'Business Analysis, BPMN, SQL, Agile/Scrum', 'Đại học Kinh tế TP.HCM',
     '1997-11-30', 'REJECTED', DATE_SUB(CURDATE(), INTERVAL 14 DAY)),

    ('Hoàng Văn Em', 'hoangvane@example.com', '0945678901', 'Mobile Developer', 2,
     'Flutter, Dart, Android, iOS, Firebase', 'Cao đẳng FPT Polytechnic',
     '2000-01-05', 'PENDING', CURDATE());
