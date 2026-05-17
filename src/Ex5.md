# BÀI TẬP 5: SÁNG TẠO - XÂY DỰNG WEB SERVICE 'THẦN ĐÈN'

## Quy trình và Kịch bản kiểm thử (Test Cases) trên Postman

### 1. Test 1: Thao tác POST (Ước tạo báu vật đầu tiên)
- **Method:** `POST`
- **URL:** `http://localhost:8080/api/genie/wishes/treasures`
- **Headers:** `Content-Type: application/json`
- **Body (JSON):**
  ```json
  {
    "name": "Đèn thần Aladin",
    "power": "Chứa thực thể quyền năng ban điều ước"
  }
  ```
- **Kết quả kỳ vọng:** Trả về mã trạng thái 201 Created kèm thông tin báu vật đã được gán id: 1. Hệ thống tính là đã dùng 1 điều ước.

### 2. Test 2: Thao tác GET (Ước xin một lời khuyên thông thái ngẫu nhiên)
- **Method:** `GET`
- **URL:** `http://localhost:8080/api/genie/wishes/wisdom`
- **Kết quả kỳ vọng:** Trả về mã trạng thái 200 OK chứa một câu trích dẫn thông thái ngẫu nhiên. Hệ thống tính là đã dùng 2 điều ước.

### 3. Test 3: Thao tác PUT (Ước thay đổi sức mạnh báu vật số 1)
- **Method:** `PUT`
- **URL:** `http://localhost:8080/api/genie/wishes/treasures/1`
- **Headers:** `Content-Type: application/json`
- **Body (JSON):**
  ```json
  {
    "name": "Đèn thần siêu cấp",
    "power": "Ban vô hạn điều ước"
  }
  ```
- **Kết quả kỳ vọng:** Trả về mã trạng thái 200 OK chứa dữ liệu báu vật 1 đã cập nhật. Hệ thống tính là đã dùng 3 điều ước (Đạt mức tối đa).

### 4. Test 4: Kiểm tra xử lý mã lỗi 403 Forbidden (Vượt giới hạn điều ước)
- **Method:** `GET` hoặc `POST` bất kỳ đến endpoint ước
- **URL:** `http://localhost:8080/api/genie/wishes/wisdom`
- **Kết quả kỳ vọng:** Thần đèn từ chối thực hiện. Hệ thống phản hồi đúng mã lỗi 403 Forbidden kèm thông báo JSON lỗi nghiệp vụ rõ ràng:
  ```json
  {
    "error": "Lời cảnh báo từ Thần Đèn",
    "message": "Thần đèn đã kiệt năng lượng! Bạn đã dùng hết tối đa 3 điều ước."
  }
  ```

### 5. Test 5: Xem lịch sử (Không mất lượt ước)
- **Method:** `GET`
- **URL:** `http://localhost:8080/api/genie/history`
- **Kết quả kỳ vọng:** Trả về mã 200 OK hiển thị tổng số lượt ước kèm mảng danh sách chi tiết lịch sử các request trước đó (bao gồm cả request thành công và request bị từ chối REJECTED).

## Phần 1 - Phân tích logic thiết kế hệ thống

### 1. Thiết kế các API Endpoints và HTTP Methods
Để hiện thực hóa câu chuyện "Thần đèn thực hiện 3 điều ước", hệ thống được thiết kế xoay quanh 3 loại hành động ước (ứng với 3 HTTP Methods khác nhau) và 1 endpoint để tra cứu lịch sử công khai:

- **Điều ước 1 (Ước có một báu vật mới):** Sử dụng phương thức `POST` (`/api/genie/wishes/treasures`) vì client muốn tạo mới một tài nguyên (báu vật) vào kho lưu trữ của Thần đèn.
- **Điều ước 2 (Ước thay đổi vận mệnh của báu vật):** Sử dụng phương thức `PUT` (`/api/genie/wishes/treasures/{id}`) vì client muốn cập nhật toàn bộ thông tin hoặc trạng thái của một báu vật cụ thể đã tồn tại dựa theo ID trên URL.
- **Điều ước 3 (Ước được ban một lời khuyên thông thái ngẫu nhiên):** Sử dụng phương thức `GET` (`/api/genie/wishes/wisdom`) vì client chỉ muốn đọc một thông tin có sẵn mang tính chất ngẫu nhiên từ hệ thống mà không làm thay đổi hay tạo mới tài nguyên nào trên Server.
- **Tra cứu (Xem lại lịch sử ước):** Endpoint phụ trợ dùng phương thức `GET` (`/api/genie/history`) giúp xem lại toàn bộ nhật ký mà không làm tiêu tốn lượt ước.

### 2. Lựa chọn HTTP Status Codes cho các kịch bản nghiệp vụ
- **Điều ước thành công:** Trả về mã 201 Created đối với điều ước tạo báu vật (POST) để biểu thị tài nguyên đã được sinh ra, và 200 OK đối với điều ước cập nhật (PUT) hoặc lấy lời khuyên (GET).
- **Hết lượt ước (Ước từ điều thứ 4 trở đi):** Trả về mã 403 Forbidden vì đây là lỗi vi phạm quy tắc nghiệp vụ nghiêm trọng. Quyền truy cập bị từ chối do Thần đèn đã khóa năng lượng, Client không thể thực hiện thêm hành động.
- **Dữ liệu không hợp lệ (Ước chung chung, thiếu thông tin body):** Trả về mã 400 Bad Request để báo hiệu dữ liệu Client gửi lên sai cấu trúc hoặc thiếu các trường bắt buộc mà Thần đèn yêu cầu.

### 3. Phương án lưu trữ và truy xuất lịch sử
Vì hệ thống hoạt động độc lập ở tầng Web Service, lịch sử điều ước (gồm: thời gian, loại điều ước, trạng thái thành công/thất bại, thông điệp phản hồi) và danh sách báu vật sẽ được lưu trữ tạm thời trong bộ nhớ Ram (In-memory storage) thông qua cấu trúc dữ liệu `List<WishLog>` và `List<Treasure>` nhằm đảm bảo tốc độ truy xuất nhanh và quản lý trạng thái lượt ước một cách liên tục trong suốt phiên chạy của ứng dụng.