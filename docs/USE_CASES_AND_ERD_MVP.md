# Use Case và ERD — MVP Website học ngoại ngữ

Tài liệu này mô tả các luồng nghiệp vụ MVP. **ERD chuẩn và chi tiết theo từng service nằm trong [ENTITY_DESIGN_ALL_SERVICES.md](ENTITY_DESIGN_ALL_SERVICES.md)**; tài liệu này không lặp lại field/schema để tránh sơ đồ lệch nhau.

## Phạm vi và ranh giới dữ liệu

MVP gồm xác thực, hồ sơ/RBAC, chọn ngôn ngữ/cấp độ, duyệt và đăng ký khóa, học nội dung đã xuất bản, flashcard, quiz, lịch sử và tiến độ. Auth, User, Course Content và Learning sở hữu database riêng. FK chỉ tồn tại trong database của service sở hữu; UUID qua service là tham chiếu logic.

Service owner cho các aggregate:

| Aggregate | Service sở hữu | Ghi chú |
|---|---|---|
| Credentials, refresh token nếu bật | Auth | Không chia sẻ password hash |
| Hồ sơ, role, permission, ngôn ngữ giáo viên/học viên | User | User ID trùng Auth theo UUID logic |
| Ngôn ngữ, cấp độ, khóa, bài học, nội dung, media, enrollment | Course Content | Enrollment biểu diễn đăng ký vào khóa |
| Activity/quiz, attempt/answer, tiến độ, flashcard review, streak | Learning | Course, enrollment, lesson IDs là tham chiếu logic |

Các lựa chọn chưa được chốt (level preference, quy tắc hoàn thành, quiz retake, timezone và account lifecycle) được liệt kê cùng đề xuất mặc định trong mục 10 của tài liệu ERD chuẩn.

## Use Case đăng nhập

| Thuộc tính | Mô tả |
|---|---|
| Tác nhân | Học viên, giáo viên hoặc quản trị viên đã đăng ký |
| Mục tiêu | Nhận access token để truy cập chức năng theo quyền |
| Tiền điều kiện | Tài khoản tồn tại và đang hoạt động; Auth Service/Gateway sẵn sàng |
| Hậu điều kiện thành công | Auth trả JWT; client gửi bearer token cho request cần xác thực |
| Hậu điều kiện thất bại | Không phát token; lỗi không tiết lộ email có tồn tại hay không |

### Luồng chính

1. Người dùng nhập email và mật khẩu.
2. Client gửi `POST /api/auth/login` qua API Gateway.
3. Auth chuẩn hóa email, tìm credential, kiểm tra trạng thái và so sánh mật khẩu với hash.
4. Auth lấy role hiện hành từ nguồn quyền đã chọn.
5. Auth ký JWT có `sub`, `iss`, `iat`, `exp`, `roles` và trả cho client.

### Ngoại lệ và bảo mật

- Thiếu/sai dữ liệu: trả lỗi validation, không phát token.
- Sai credential: trả lỗi chung `401 INVALID_CREDENTIALS`.
- Tài khoản bị khóa/vô hiệu hóa: từ chối đăng nhập.
- Nguồn role không khả dụng: không phát token thiếu quyền.
- Không log mật khẩu, hash mật khẩu hoặc token. Refresh-token rotation/revocation chỉ áp dụng nếu MVP bật refresh token.

**Lưu ý triển khai:** Auth Service hiện là scaffold; đây là luồng mục tiêu, chưa phải API đang hoạt động.

## Use Case học bài

| Thuộc tính | Mô tả |
|---|---|
| Tác nhân | Học viên (`STUDENT`) |
| Mục tiêu | Học revision đã xuất bản thuộc khóa đã đăng ký và ghi nhận tiến độ |
| Tiền điều kiện | Đã đăng nhập, enrollment hợp lệ, course/lesson/content revision được publish |
| Hậu điều kiện | Tiến độ được tạo/cập nhật theo enrollment và vị trí bài trong course revision |

### Luồng chính

1. Học viên chọn khóa đã đăng ký và mở lesson.
2. Course Content xác minh course revision đã publish và trả các lesson/content revision theo thứ tự.
3. Học viên xem nội dung và media đã gắn.
4. Client gửi sự kiện bắt đầu/cập nhật tới Learning Service.
5. Learning xác định học viên từ JWT `sub`, ghi content/lesson progress và trả tiến độ mới.

### Ngoại lệ và quy tắc

- Chưa đăng ký khóa: từ chối với `403 COURSE_ENROLLMENT_REQUIRED`.
- Bài/nội dung chưa publish hoặc bị gỡ: không trả nội dung học viên.
- Mở lại bài hoàn tất: cho phép xem lại, giữ lịch sử hoàn tất.
- Learning tạm lỗi: có thể hiển thị nội dung đã được Course Content xác thực; báo client tiến độ chưa lưu để retry.
- Progress key phải nhận diện course lesson placement/revision, vì cùng lesson có thể được tái sử dụng trong nhiều khóa.

## Use Case làm quiz

| Thuộc tính | Mô tả |
|---|---|
| Tác nhân | Học viên (`STUDENT`) |
| Mục tiêu | Làm quiz đã publish, nhận kết quả và giữ mỗi lượt làm riêng |
| Tiền điều kiện | Đã đăng nhập, enrollment hợp lệ, activity version được publish |
| Hậu điều kiện | Lượt làm và câu trả lời được lưu; lượt đã nộp không sửa/xóa |

### Luồng chính

1. Học viên mở quiz trong bài hoặc khóa.
2. Learning xác minh enrollment và activity version; trả câu hỏi/lựa chọn không gồm đáp án đúng.
3. Học viên nộp câu trả lời.
4. Learning chấm ở server, tạo `quiz_attempt` gắn chính xác activity version, lưu answers và điểm.
5. Learning trả kết quả cùng giải thích/đáp án nếu chính sách quiz cho phép.

### Ngoại lệ và quy tắc

- Quiz/version chưa publish hoặc học viên chưa đăng ký: từ chối truy cập.
- Câu trả lời sai định dạng: trả validation error, không tạo attempt đã nộp.
- Retry request dùng `Idempotency-Key` để tránh tạo attempt trùng ngoài ý muốn.
- Mỗi lần nộp mới tạo attempt độc lập; không ghi đè lượt cũ.
- Chấm điểm bằng đáp án chuẩn trong Learning DB. Attempt pin version để lịch sử không đổi khi quiz được chỉnh sửa.

## Sơ đồ tổng quan Use Case

```mermaid
flowchart LR
  Guest[Khách] --> Auth[Đăng ký / đăng nhập]
  Student[Học viên] --> Profile[Quản lý hồ sơ]
  Student --> Catalog[Duyệt / đăng ký khóa]
  Student --> Study[Học bài / flashcard]
  Student --> Quiz[Làm quiz / xem kết quả]
  Student --> Progress[Xem tiến độ]
  Teacher[Giáo viên] --> Author[Soạn nội dung trong ngôn ngữ được giao]
  Teacher --> Submit[Gửi nội dung chờ duyệt]
  Admin[Quản trị viên] --> Review[Duyệt / từ chối / xuất bản]
  Admin --> RBAC[Quản lý người dùng và quyền]
  Admin --> Stats[Xem thống kê]
```

## Liên kết ERD chuẩn

- [ERD ranh giới service và quy ước](ENTITY_DESIGN_ALL_SERVICES.md#1-nguyên-tắc-thiết-kế)
- [Auth Service](ENTITY_DESIGN_ALL_SERVICES.md#3-auth-service--thông-tin-xác-thực)
- [User Service](ENTITY_DESIGN_ALL_SERVICES.md#4-user-service--hồ-sơ-và-rbac)
- [Course Content Service](ENTITY_DESIGN_ALL_SERVICES.md#5-course-content-service--catalog-khóa-học-và-nội-dung)
- [Learning Service](ENTITY_DESIGN_ALL_SERVICES.md#6-learning-service--quiz-bài-làm-và-tiến-độ)
- [Câu hỏi nghiệp vụ còn mở](ENTITY_DESIGN_ALL_SERVICES.md#10-câu-hỏi-nghiệp-vụ-còn-mở-và-đề-xuất-mặc-định)
