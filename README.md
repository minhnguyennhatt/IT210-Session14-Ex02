Phần 1 - Phân tích: Tại sao lỗi xảy ra và thiệt hại là gì?
Tại sao đơn hàng vẫn bị hủy dù hoàn kho lỗi?
Trong JDBC/Hibernate, nếu bạn không chủ động mở một Transaction (Giao dịch), hệ thống thường sẽ chạy ở chế độ auto-commit (tự động commit mỗi câu lệnh) hoặc tự động đẩy (flush) dữ liệu xuống database trước khi Session đóng lại.

Nếu đoạn mã đang chạy đến bước 2 và gặp lỗi (ví dụ order.getProductId() trả về null gây ra lỗi NullPointerException), chương trình sẽ ngay lập tức "nhảy" vào khối catch. Lúc này:

Lệnh order.setStatus("CANCELLED") ở bước 1 đã được thực thi và lưu vào bộ nhớ đệm (hoặc đã flush xuống DB).

Lệnh cập nhật kho product.setStock(...) bị bỏ qua.

Khối finally gọi session.close(), Hibernate sẽ đẩy các thay đổi (chỉ có bước 1) xuống cơ sở dữ liệu. Không có lệnh rollback() nào được gọi để thu hồi lệnh ở bước 1.

Thiệt hại đối với kho hàng (Business Impact):

Mất cân bằng dữ liệu: Trạng thái đơn hàng là "Đã hủy", nhưng số lượng hàng hóa trong kho không được cộng lại.

Thất thoát tài sản ảo: Hệ thống ghi nhận kho đã hết hàng (do khách đặt trước đó) nhưng thực tế hàng vẫn còn trên kệ.

Mất doanh thu: Khi người dùng khác muốn mua sản phẩm này, hệ thống sẽ báo "Hết hàng" (Out of stock) do số lượng kho ảo không được hoàn trả, dẫn đến việc công ty mất cơ hội bán hàng.