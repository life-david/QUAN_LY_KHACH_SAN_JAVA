package project.dao;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import project.database.DBConnection;
import project.model.BookingRoom;

public class BookingRoomDAO {

    // Tạo đặt phòng mới
    public boolean createBookingRoom(int userId, int roomtypeId, String checkInDate, String checkOutDate) {
        String sql = "INSERT INTO booking_room (user_id, roomtype_id, check_in_date, check_out_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, roomtypeId);
            ps.setDate(3, java.sql.Date.valueOf(LocalDate.parse(checkInDate)));
            ps.setDate(4, java.sql.Date.valueOf(LocalDate.parse(checkOutDate)));
            return ps.executeUpdate() > 0;
        } catch (DateTimeParseException e) {
            System.out.println("Định dạng ngày không hợp lệ. Vui lòng nhập theo dạng YYYY-MM-DD.");
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Lấy danh sách đặt phòng của khách hàng
    public List<BookingRoom> getBookingsByUserId(int userId) {
        List<BookingRoom> bookings = new ArrayList<>();
        String sql = "SELECT * FROM booking_room WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookingRoom booking = new BookingRoom(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("roomtype_id"),
                        rs.getString("check_in_date"),
                        rs.getString("check_out_date"),
                        rs.getTimestamp("create_at").toLocalDateTime()
                    );
                    bookings.add(booking);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    // Lấy tất cả đặt phòng (admin)
    public List<BookingRoom> getAllBookings() {
        List<BookingRoom> bookings = new ArrayList<>();
        String sql = "SELECT * FROM booking_room";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BookingRoom booking = new BookingRoom(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getInt("roomtype_id"),
                    rs.getString("check_in_date"),
                    rs.getString("check_out_date"),
                    rs.getTimestamp("create_at").toLocalDateTime()
                );
                bookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    // Cập nhật đặt phòng
    public boolean updateBookingRoom(int bookingId, String checkInDate, String checkOutDate) {
        String sql = "UPDATE booking_room SET check_in_date = ?, check_out_date = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(LocalDate.parse(checkInDate)));
            ps.setDate(2, java.sql.Date.valueOf(LocalDate.parse(checkOutDate)));
            ps.setInt(3, bookingId);
            return ps.executeUpdate() > 0;
        } catch (DateTimeParseException e) {
            System.out.println("Định dạng ngày không hợp lệ. Vui lòng nhập theo dạng YYYY-MM-DD.");
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xóa đặt phòng
    public boolean deleteBookingRoom(int bookingId) {
        String sql = "DELETE FROM booking_room WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
}
