package com.session14ex02;

import com.session14ex02.entity.Order;
import com.session14ex02.entity.Wallet;
import com.session14ex02.service.PaymentService;
import com.session14ex02.util.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class PaymentMain {

    public static void main(String[] args) {
        // 1. Tạo dữ liệu mẫu (seed data)
        seedData();

        // 2. Chạy payment service
        PaymentService paymentService = new PaymentService();

        System.out.println("=== Xử lý thanh toán ===");
        paymentService.processPayment(1L, 1L, 200.0);

        // 3. Đóng SessionFactory
        HibernateUtils.shutdown();
    }

    private static void seedData() {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            // Tạo đơn hàng mẫu
            Order order = new Order("PENDING", 200.0);
            session.persist(order);

            // Tạo ví khách hàng với số dư 1000
            Wallet wallet = new Wallet("Nguyễn Nhật Minh", 1000.0);
            session.persist(wallet);

            transaction.commit();
            System.out.println("Đã tạo dữ liệu mẫu thành công!");
            System.out.println("  Order: " + order);
            System.out.println("  Wallet: " + wallet);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Lỗi khi tạo dữ liệu mẫu: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
