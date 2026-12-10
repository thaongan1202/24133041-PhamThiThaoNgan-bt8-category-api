# Mục 2 và 4 — REST API, Swagger 3 và AJAX

Mục 2 gồm Category CRUD và Swagger 3. Mục 4 bổ sung CRUD Product và các trang quản lý Category, Product gọi REST bằng AJAX.

## Chạy

Mặc định project dùng tài khoản root và mật khẩu rỗng. Nếu MySQL trong DBeaver có mật khẩu, đặt biến môi trường rồi chạy từ thư mục này:

~~~~bash
SPRING_DATASOURCE_PASSWORD='mat-khau-MySQL-cua-ban' mvn spring-boot:run
~~~~

Swagger UI: http://localhost:8082/swagger-ui/index.html

## API chính

- GET /api/category?keyword=food&page=0&size=8
- GET /api/category/{id}
- POST /api/category — multipart/form-data: categoryName, icon (tùy chọn)
- PUT /api/category/{id} — multipart/form-data: categoryName, icon (tùy chọn)
- DELETE /api/category/{id}

Các đường dẫn addCategory, getCategory, updateCategory và deleteCategory trong tài liệu học cũng được giữ lại.


## Mục 4 — REST/AJAX

- Quản lý Category: http://localhost:8082/manage/categories
- Quản lý Product: http://localhost:8082/manage/products
- Product REST: GET /api/product, GET /api/product/{id}, POST /api/product, PUT /api/product/{id}, DELETE /api/product/{id}.

Thêm Category trước rồi tạo Product. Thử sửa, tìm kiếm, chuyển trang và xóa từ hai trang quản lý. Trong Developer Tools → Network, kiểm tra các thao tác gửi request đến /api/category và /api/product. Khi category còn sản phẩm, hãy chuyển hoặc xóa sản phẩm trước.
