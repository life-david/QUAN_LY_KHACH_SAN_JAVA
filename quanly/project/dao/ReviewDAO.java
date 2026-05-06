package project.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import project.database.DBConnection;
import project.model.Review;

public class ReviewDAO {

    public boolean addReview(int userId, int bookingRoomId, int rating, String comment) {
        String sql = "INSERT INTO reviews (user_id, booking_room_id, rating, comment, created_at) VALUES (?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookingRoomId);
            ps.setInt(3, rating);
            ps.setString(4, comment);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("addReview failed: " + e.getMessage());
            return false;
        }
    }

    public Review getReviewById(int id) {
        String sql = "SELECT * FROM reviews WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Review(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("booking_room_id"),
                        rs.getInt("rating"),
                        rs.getString("comment"),
                        rs.getString("created_at")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("getReviewById failed: " + e.getMessage());
        }
        return null;
    }

    public List<Review> getReviewsByUserId(int userId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new Review(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("booking_room_id"),
                        rs.getInt("rating"),
                        rs.getString("comment"),
                        rs.getString("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("getReviewsByUserId failed: " + e.getMessage());
        }
        return reviews;
    }

    public List<Review> getAllReviews() {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reviews.add(new Review(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getInt("booking_room_id"),
                    rs.getInt("rating"),
                    rs.getString("comment"),
                    rs.getString("created_at")
                ));
            }
        } catch (SQLException e) {
            System.err.println("getAllReviews failed: " + e.getMessage());
        }
        return reviews;
    }

    public List<Review> getReviewsByBookingRoomId(int bookingRoomId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE booking_room_id = ? ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingRoomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new Review(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("booking_room_id"),
                        rs.getInt("rating"),
                        rs.getString("comment"),
                        rs.getString("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("getReviewsByBookingRoomId failed: " + e.getMessage());
        }
        return reviews;
    }

    public boolean updateReview(int reviewId, int rating, String comment) {
        String sql = "UPDATE reviews SET rating = ?, comment = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rating);
            ps.setString(2, comment);
            ps.setInt(3, reviewId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("updateReview failed: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteReview(int reviewId) {
        String sql = "DELETE FROM reviews WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("deleteReview failed: " + e.getMessage());
            return false;
        }
    }

    public double getAverageRatingByBookingRoomId(int bookingRoomId) {
        String sql = "SELECT AVG(rating) as avg_rating FROM reviews WHERE booking_room_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingRoomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("avg_rating");
                }
            }
        } catch (SQLException e) {
            System.err.println("getAverageRatingByBookingRoomId failed: " + e.getMessage());
        }
        return 0.0;
    }
}
