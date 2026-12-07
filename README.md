# Mục 2 — Category CRUD API + Swagger 3

Project độc lập dành cho mục 2 của bài tập. API có thêm/sửa/xóa/xem Category, tìm kiếm và phân trang, upload icon tùy chọn. Swagger UI dùng springdoc-openapi.

## Chạy

Mặc định project dùng tài khoản root và mật khẩu rỗng. Nếu MySQL trong DBeaver có mật khẩu, đặt biến môi trường rồi chạy từ thư mục này:

~~~~bash
SPRING_DATASOURCE_PASSWORD='mat-khau-MySQL-cua-ban' ./mvnw spring-boot:run
~~~~

Swagger UI: http://localhost:8082/swagger-ui/index.html

## API chính

- GET /api/category?keyword=food&page=0&size=8
- GET /api/category/{id}
- POST /api/category — multipart/form-data: categoryName, icon (tùy chọn)
- PUT /api/category/{id} — multipart/form-data: categoryName, icon (tùy chọn)
- DELETE /api/category/{id}

Các đường dẫn addCategory, getCategory, updateCategory và deleteCategory trong tài liệu học cũng được giữ lại.
