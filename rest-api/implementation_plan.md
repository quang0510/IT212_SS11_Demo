# Candidate Management REST API – Implementation Plan

## Mô tả dự án

Dự án xây dựng một **REST API** bằng **Spring Boot 3.3.5 + Java 17** để quản lý thông tin ứng viên tuyển dụng (Candidate Management System). API hỗ trợ các thao tác CRUD đầy đủ, tích hợp validation, xử lý ngoại lệ tập trung, và kết nối cơ sở dữ liệu MySQL.

---

## Kiến trúc hiện tại

```
rest-api/
├── src/main/java/com/example/restapi/
│   ├── RestApiApplication.java          ← Entry point
│   ├── controller/
│   │   └── CandidateController.java     ← REST endpoints
│   ├── service/
│   │   ├── CandidateService.java        ← Interface
│   │   └── impl/
│   │       └── CandidateServiceImpl.java ← Business logic
│   ├── repository/
│   │   └── CandidateRepository.java     ← Data access layer
│   ├── entity/
│   │   └── Candidate.java              ← JPA entity
│   ├── dto/
│   │   └── CandidateDTO.java           ← Request & Response DTOs
│   └── exception/
│       ├── ResourceNotFoundException.java
│       ├── DuplicateResourceException.java
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   └── application.yml                 ← MySQL config
└── src/test/resources/
    └── application-test.yml            ← H2 in-memory test config
```

---

## Tech Stack

| Thành phần | Công nghệ |
|---|---|
| Framework | Spring Boot 3.3.5 |
| Ngôn ngữ | Java 17 |
| Build tool | Gradle |
| ORM | Spring Data JPA / Hibernate |
| Database (prod) | MySQL 8 |
| Database (test) | H2 In-memory |
| Validation | Jakarta Validation (Bean Validation) |
| Boilerplate | Lombok |

---

## API Endpoints hiện có

| Method | Endpoint | Mô tả | HTTP Status trả về |
|---|---|---|---|
| `GET` | `/api/v1/candidates` | Lấy tất cả ứng viên | `200 OK` |
| `GET` | `/api/v1/candidates/{id}` | Lấy ứng viên theo ID | `200 OK` / `404 Not Found` |
| `POST` | `/api/v1/candidates` | Tạo ứng viên mới | `201 Created` / `409 Conflict` |
| `PUT` | `/api/v1/candidates/{id}` | Cập nhật ứng viên | `200 OK` / `404 Not Found` / `409 Conflict` |
| `DELETE` | `/api/v1/candidates/{id}` | Xóa ứng viên | `204 No Content` / `404 Not Found` |

---

## Entity: Candidate

| Trường | Kiểu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | `Long` | PK, Auto-generate | Khóa chính |
| `fullName` | `String` | NOT NULL, max 100 | Họ tên |
| `email` | `String` | NOT NULL, UNIQUE, max 150 | Email (duy nhất) |
| `phone` | `String` | max 20, regex | Số điện thoại |
| `position` | `String` | NOT NULL, max 100 | Vị trí ứng tuyển |
| `experienceYears` | `Integer` | 0–50 | Số năm kinh nghiệm |
| `skills` | `String` | TEXT | Kỹ năng |
| `education` | `String` | max 200 | Học vấn |
| `dateOfBirth` | `LocalDate` | — | Ngày sinh |
| `status` | `CandidateStatus` | NOT NULL | Trạng thái ứng viên |
| `applyDate` | `LocalDate` | Auto-set | Ngày nộp hồ sơ |
| `createdAt` | `LocalDateTime` | Auto-set, not updatable | Thời gian tạo |
| `updatedAt` | `LocalDateTime` | Auto-set | Thời gian cập nhật |

### Enum CandidateStatus

```
PENDING → INTERVIEWING → ACCEPTED
                       ↘ REJECTED
```

---

## Luồng xử lý (Request Flow)

```
Client Request
     │
     ▼
CandidateController  ← Validation (@Valid)
     │
     ▼
CandidateService (interface)
     │
     ▼
CandidateServiceImpl ← Business logic, duplicate check
     │
     ▼
CandidateRepository  ← JPA / MySQL
     │
     ▼
Response DTO → Client

       (nếu lỗi)
          │
          ▼
GlobalExceptionHandler → ErrorResponse JSON
```

---

## Xử lý lỗi (Error Handling)

| Exception | HTTP Status | Khi nào xảy ra |
|---|---|---|
| `ResourceNotFoundException` | `404 Not Found` | Không tìm thấy ứng viên theo ID |
| `DuplicateResourceException` | `409 Conflict` | Email đã tồn tại |
| `MethodArgumentNotValidException` | `400 Bad Request` | Dữ liệu request không hợp lệ |
| `Exception` (generic) | `500 Internal Server Error` | Lỗi hệ thống không xác định |

### Cấu trúc ErrorResponse

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Ứng viên không tìm thấy với id: 99",
  "path": "/api/v1/candidates/99",
  "timestamp": "2026-07-01T16:11:40"
}
```

---

## Cấu hình Database

### Production (`application.yml`)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/candidate_db
    username: root
    password: 123456
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
server:
  port: 8080
```

### Test (`application-test.yml`)

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
    database-platform: org.hibernate.dialect.H2Dialect
```

---

## Các tính năng nâng cao cần bổ sung (Gợi ý)

> Phần dưới đây là các tính năng **chưa được implement** nhưng được gợi ý để hoàn thiện hệ thống.

### 1. Phân trang & Sắp xếp (Pagination & Sorting)
- Thêm `Pageable` vào `getAllCandidates()`
- Endpoint: `GET /api/v1/candidates?page=0&size=10&sort=createdAt,desc`

### 2. Tìm kiếm & Lọc (Search & Filter)
- Tìm theo tên: `GET /api/v1/candidates/search?name=Nguyen`
- Lọc theo status: `GET /api/v1/candidates?status=PENDING`
- Lọc theo vị trí: `GET /api/v1/candidates?position=Backend`

### 3. Unit & Integration Tests
- **Unit test** `CandidateServiceImpl` với Mockito
- **Integration test** `CandidateController` với MockMvc + H2

### 4. API Documentation (Swagger / OpenAPI)
- Thêm dependency `springdoc-openapi-starter-webmvc-ui`
- Truy cập: `http://localhost:8080/swagger-ui.html`

### 5. Bảo mật (Spring Security)
- JWT Authentication
- Role-based access control (ADMIN / HR)

### 6. Soft Delete
- Thêm trường `deletedAt` thay vì xóa vật lý

---

## Kế hoạch triển khai theo giai đoạn

### Giai đoạn 1 – Nền tảng ✅ (Đã hoàn thành)
- [x] Thiết kế entity `Candidate` với đầy đủ trường
- [x] Tạo Repository với custom queries
- [x] Implement Service layer (CRUD + validation logic)
- [x] Tạo Controller với các REST endpoints
- [x] Xử lý ngoại lệ tập trung với `GlobalExceptionHandler`
- [x] Cấu hình database (MySQL prod, H2 test)

### Giai đoạn 2 – Mở rộng 🚧 (Tiếp theo)
- [ ] Thêm Pagination & Sorting
- [ ] Thêm Search & Filter endpoints
- [ ] Thêm `PATCH /api/v1/candidates/{id}/status` để cập nhật trạng thái
- [ ] Viết Unit Tests cho Service layer
- [ ] Viết Integration Tests cho Controller layer

### Giai đoạn 3 – Hoàn thiện 📋 (Tương lai)
- [ ] Tích hợp Swagger/OpenAPI documentation
- [ ] Thêm Spring Security + JWT
- [ ] Implement Soft Delete
- [ ] Thêm Audit logging
- [ ] Cấu hình Docker + docker-compose

---

## Verification Plan

### Build & Run

```bash
# Build
./gradlew build

# Run
./gradlew bootRun

# Test
./gradlew test
```

### Manual Testing với curl

```bash
# Tạo ứng viên mới
curl -X POST http://localhost:8080/api/v1/candidates \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Nguyễn Văn A",
    "email": "nguyenvana@example.com",
    "phone": "0901234567",
    "position": "Backend Developer",
    "experienceYears": 3,
    "skills": "Java, Spring Boot, MySQL"
  }'

# Lấy danh sách ứng viên
curl http://localhost:8080/api/v1/candidates

# Lấy ứng viên theo ID
curl http://localhost:8080/api/v1/candidates/1

# Cập nhật ứng viên
curl -X PUT http://localhost:8080/api/v1/candidates/1 \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Nguyễn Văn B","email":"nguyenvanb@example.com","position":"Senior Developer","experienceYears":5}'

# Xóa ứng viên
curl -X DELETE http://localhost:8080/api/v1/candidates/1
```

---

## Open Questions

> Các câu hỏi cần xác nhận trước khi triển khai giai đoạn 2:

1. **Phân trang**: Có cần thêm pagination cho danh sách ứng viên không? Số item mặc định mỗi trang là bao nhiêu?
2. **Search**: Cần tìm kiếm theo những tiêu chí nào (tên, email, vị trí, status)?
3. **Security**: Có cần xác thực (authentication) cho API không?
4. **Export**: Có cần tính năng xuất dữ liệu (Excel/CSV) không?
5. **Notifications**: Có cần gửi email thông báo khi thay đổi status ứng viên không?
