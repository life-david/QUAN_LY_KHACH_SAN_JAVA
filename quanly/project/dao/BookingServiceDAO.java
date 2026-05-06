package project.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import project.database.DBConnection;
import project.model.BookingService;

public class BookingServiceDAO {

    // Thêm dịch vụ vào danh sách đặt
    public boolean addBookingService(int userId, int serviceId, int quantity) {
        String sql = "INSERT INTO booking_service (user_id, service_id, quantity) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, serviceId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xóa dịch vụ khỏi danh sách đặt
    public boolean removeBookingService(int userId, int serviceId) {
        String sql = "DELETE FROM booking_service WHERE user_id = ? AND service_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, serviceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeBookingServiceById(int userId, int bookingServiceId) {
        String sql = "DELETE FROM booking_service WHERE user_id = ? AND id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookingServiceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<BookingService> getBookedServicesByUserId(int userId) {
        List<BookingService> bookedServices = new ArrayList<>();
        String sql = "SELECT bs.id AS booking_service_id, bs.service_id, s.service_name, bs.quantity, s.price, bs.create_at " +
                     "FROM booking_service bs " +
                     "JOIN services s ON bs.service_id = s.id " +
                     "WHERE bs.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookingService bs = new BookingService();
                    bs.setBookingServiceId(rs.getInt("booking_service_id"));
                    bs.setServiceId(rs.getInt("service_id"));
                    bs.setServiceName(rs.getString("service_name"));
                    bs.setQuantity(rs.getInt("quantity"));
                    bs.setGia(rs.getDouble("price")); // Lấy giá tiền từ bảng services
                    bs.setCreateAt(rs.getString("create_at")); // Lấy ngày tạo từ bảng booking_service
                    bookedServices.add(bs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookedServices;
    }

    // Lấy tất cả dịch vụ đã đặt (admin)
    public List<BookingService> getAllBookedServices() {
        List<BookingService> bookedServices = new ArrayList<>();
        String sql = "SELECT bs.id AS booking_service_id, bs.service_id, s.service_name, bs.quantity, s.price, bs.create_at " +
                     "FROM booking_service bs " +
                     "JOIN services s ON bs.service_id = s.id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BookingService bs = new BookingService();
                bs.setBookingServiceId(rs.getInt("booking_service_id"));
                bs.setServiceId(rs.getInt("service_id"));
                bs.setServiceName(rs.getString("service_name"));
                bs.setQuantity(rs.getInt("quantity"));
                bs.setGia(rs.getDouble("price"));
                bs.setCreateAt(rs.getString("create_at"));
                bookedServices.add(bs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookedServices;
    }
}