package project.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import project.database.DBConnection;
import project.model.Invoice;

public class InvoiceDAO {

    public boolean createInvoice(int userId, int bookingRoomId, double totalRoomPrice,
                                 double totalServicePrice, double totalPrice, String status) {
        String sql = "INSERT INTO invoices (user_id, booking_room_id, total_room_price, total_service_price, total_price, status, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, bookingRoomId);
            ps.setDouble(3, totalRoomPrice);
            ps.setDouble(4, totalServicePrice);
            ps.setDouble(5, totalPrice);
            ps.setString(6, status);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("createInvoice failed: " + e.getMessage());
            return false;
        }
    }

    public Invoice getInvoiceById(int id) {
        String sql = "SELECT * FROM invoices WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Invoice(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("booking_room_id"),
                        rs.getDouble("total_room_price"),
                        rs.getDouble("total_service_price"),
                        rs.getDouble("total_price"),
                        rs.getString("status"),
                        rs.getString("created_at")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("getInvoiceById failed: " + e.getMessage());
        }
        return null;
    }

    public List<Invoice> getInvoicesByUserId(int userId) {
        List<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT * FROM invoices WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    invoices.add(new Invoice(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("booking_room_id"),
                        rs.getDouble("total_room_price"),
                        rs.getDouble("total_service_price"),
                        rs.getDouble("total_price"),
                        rs.getString("status"),
                        rs.getString("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("getInvoicesByUserId failed: " + e.getMessage());
        }
        return invoices;
    }

    public List<Invoice> getAllInvoices() {
        List<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT * FROM invoices ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                invoices.add(new Invoice(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getInt("booking_room_id"),
                    rs.getDouble("total_room_price"),
                    rs.getDouble("total_service_price"),
                    rs.getDouble("total_price"),
                    rs.getString("status"),
                    rs.getString("created_at")
                ));
            }
        } catch (SQLException e) {
            System.err.println("getAllInvoices failed: " + e.getMessage());
        }
        return invoices;
    }

    public boolean updateInvoiceStatus(int invoiceId, String newStatus) {
        String sql = "UPDATE invoices SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, invoiceId);
            boolean updated = ps.executeUpdate() > 0;
            if (updated) {
                syncRevenueReportByInvoiceId(invoiceId);
            }
            return updated;
        } catch (SQLException e) {
            System.err.println("updateInvoiceStatus failed: " + e.getMessage());
            return false;
        }
    }

    public boolean updateInvoice(int invoiceId, double totalRoomPrice, double totalServicePrice, double totalPrice) {
        String sql = "UPDATE invoices SET total_room_price = ?, total_service_price = ?, total_price = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, totalRoomPrice);
            ps.setDouble(2, totalServicePrice);
            ps.setDouble(3, totalPrice);
            ps.setInt(4, invoiceId);
            boolean updated = ps.executeUpdate() > 0;
            if (updated) {
                syncRevenueReportByInvoiceId(invoiceId);
            }
            return updated;
        } catch (SQLException e) {
            System.err.println("updateInvoice failed: " + e.getMessage());
            return false;
        }
    }

    private void syncRevenueReportByInvoiceId(int invoiceId) {
        String updateSql = "UPDATE revenue_reports rr " +
            "JOIN invoices i ON rr.invoice_id = i.id " +
            "SET rr.user_id = i.user_id, " +
            "rr.booking_room_id = i.booking_room_id, " +
            "rr.report_date = DATE(i.created_at), " +
            "rr.room_revenue = i.total_room_price, " +
            "rr.service_revenue = i.total_service_price, " +
            "rr.total_revenue = i.total_price, " +
            "rr.payment_status = i.status " +
            "WHERE i.id = ?";

        String insertSql = "INSERT INTO revenue_reports (" +
            "invoice_id, user_id, booking_room_id, report_date, room_revenue, service_revenue, total_revenue, payment_status) " +
            "SELECT id, user_id, booking_room_id, DATE(created_at), total_room_price, total_service_price, total_price, status " +
            "FROM invoices WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement updatePs = conn.prepareStatement(updateSql);
             PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
            updatePs.setInt(1, invoiceId);
            int updatedRows = updatePs.executeUpdate();

            if (updatedRows == 0) {
            insertPs.setInt(1, invoiceId);
            insertPs.executeUpdate();
            }
        } catch (SQLException e) {
            // Keep invoice flow working even if revenue_reports has not been created yet.
            System.err.println("syncRevenueReportByInvoiceId warning: " + e.getMessage());
        }
    }

    public boolean deleteInvoice(int invoiceId) {
        String sql = "DELETE FROM invoices WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("deleteInvoice failed: " + e.getMessage());
            return false;
        }
    }
}
