package com.session14ex02.service;

import com.session14ex02.entity.Order;
import com.session14ex02.entity.Wallet;
import com.session14ex02.util.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class PaymentService {

    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction transaction = null; // Khởi tạo biến transaction

        try {
            // 1. Bắt đầu một giao dịch
            transaction = session.beginTransaction();

            // 2. Cập nhật trạng thái đơn hàng
            Order order = session.find(Order.class, orderId);
            if (order == null) {
                throw new RuntimeException("Không tìm thấy đơn hàng!");
            }
            order.setStatus("PAID");
            session.merge(order);

            // Giả lập lỗi hệ thống bất ngờ (Mất kết nối đến Service Ví)
            // if (true) throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");

            // 3. Trừ tiền trong ví khách hàng
            Wallet wallet = session.find(Wallet.class, walletId);
            if (wallet == null) {
                throw new RuntimeException("Không tìm thấy ví khách hàng!");
            }

            // Bổ sung rule: Kiểm tra số dư trước khi trừ
            if (wallet.getBalance() < totalAmount) {
                throw new RuntimeException("Số dư trong ví không đủ để thanh toán!");
            }

            wallet.setBalance(wallet.getBalance() - totalAmount);
            session.merge(wallet);

            // 4. Nếu mọi thứ thành công từ trên xuống dưới, lưu toàn bộ thay đổi vào DB
            transaction.commit();
            System.out.println("Thanh toán thành công!");

        } catch (Exception e) {
            // 5. Nếu có BẤT KỲ lỗi gì xảy ra, thực hiện Rollback
            if (transaction != null) {
                transaction.rollback();
                System.out.println("Đã Rollback giao dịch do lỗi: " + e.getMessage());
            }
        } finally {
            // 6. Luôn luôn đóng session để giải phóng tài nguyên
            session.close();
        }
    }

    public void cancelOrder(Long orderId) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        // 1. Khai báo biến transaction
        Transaction transaction = null;

        try {
            // 2. Bắt đầu Transaction
            transaction = session.beginTransaction();

            Order order = session.find(Order.class, orderId);
            if (order == null) {
                throw new RuntimeException("Đơn hàng không tồn tại!");
            }

            // Bước 1: Hủy đơn hàng
            order.setStatus("CANCELLED");
            session.merge(order);

            // 3. Xác nhận hoàn tất tất cả các bước, lưu vào DB
            transaction.commit();
            System.out.println("Hủy đơn hàng thành công!");

        } catch (Exception e) {
            // 4. Khôi phục dữ liệu (Rollback) nếu có BẤT KỲ lỗi gì xảy ra
            if (transaction != null) {
                transaction.rollback();
                System.err.println("Giao dịch thất bại. Đã rollback dữ liệu. Lỗi: " + e.getMessage());
            }
        } finally {
            // Luôn đóng session để tránh tràn bộ nhớ
            session.close();
        }
    }
}
