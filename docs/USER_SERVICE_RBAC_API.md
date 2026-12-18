# User Service — Dynamic RBAC API

Các endpoint phân quyền nằm dưới `/api`, chỉ role `ADMIN` được thao tác. Gửi `Authorization: Bearer <access-token>` cho mọi endpoint ngoại trừ health và OpenAPI.

| Method | Endpoint | Ý nghĩa |
|---|---|---|
| GET | `/api/roles` | Liệt kê role |
| POST | `/api/roles` | Tạo role; body `{ "code": "CONTENT_EDITOR", "name": "Biên tập nội dung" }` |
| GET | `/api/roles/{roleId}` | Chi tiết role |
| PATCH | `/api/roles/{roleId}` | Đổi tên role |
| DELETE | `/api/roles/{roleId}` | Vô hiệu hóa role (soft delete) |
| GET | `/api/permissions` | Liệt kê quyền |
| POST | `/api/permissions` | Tạo quyền; body gồm `resource`, `action`, `description` |
| PUT/DELETE | `/api/roles/{roleId}/permissions/{permissionId}` | Gán/thu hồi permission cho role |
| PUT/DELETE | `/api/users/{userId}/roles/{roleId}` | Gán/thu hồi role cho user |
| PUT/DELETE | `/api/teachers/{teacherId}/languages/{languageCode}` | Gán/thu hồi phạm vi ngôn ngữ cho teacher |
| GET | `/api/users/{userId}/permissions` | Xem quyền hiệu lực của user (Admin) |
| GET | `/api/users/me/permissions` | Xem quyền của caller hiện tại (Admin trong bản đầu) |

Permission gồm hai trường độc lập: `resource` và `action`, unique theo cặp; action là bắt buộc. Chuẩn hóa action uppercase. Danh mục action dùng chung: `READ`, `CREATE`, `UPDATE`, `DELETE`, `APPROVE`, `PUBLISH`, `ASSIGN`, `REVOKE`, `MANAGE`. Ví dụ permission: `course:READ`, `content:CREATE`, `content:APPROVE`, `teacher-language:ASSIGN`. Có thể bổ sung action mới qua catalog khi có chức năng mới. Thao tác thay đổi dữ liệu được bảo vệ bởi `@PreAuthorize(hasRole('ADMIN'))`; quyền nghiệp vụ trong từng domain sẽ được service tương ứng kiểm tra. User Service lưu user ID dạng UUID logic, không có FK sang Auth DB.

## Cấu hình JWT
User Service xác thực HS256 JWT với issuer từ `JWT_ISSUER`, secret Base64 từ `JWT_SECRET_BASE64` (ít nhất 256 bit). Auth Service phải ký JWT cùng issuer/secret và phát claim `sub` là UUID user cùng `roles` dạng mảng, ví dụ `roles: ["ADMIN"]`. Secret mặc định trong YAML chỉ dành cho local development; thay bằng secret riêng qua môi trường trước khi triển khai.

## Ghi chú trạng thái
Các API CRUD role/permission, assignments và migration đã có trong code. User profile CRUD và tra cứu vai trò/phân quyền liên service chưa triển khai; endpoint hiện cần role ADMIN trong JWT. Kiểm tra quyền hiệu lực hiện truy vấn repository theo lượt và cần tối ưu khi tăng tải.

