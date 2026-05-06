package project.dao;

import project.database.DBConnection;
import project.model.Service;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO {

    public Service getServiceById(int id) {
        String query = "SELECT * FROM services WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Service(
                            rs.getInt("id"),
                            rs.getString("service_name"),
                            rs.getString("type"),
                            rs.getDouble("price"),
                            rs.getString("unit"),
                            rs.getInt("capacity"),
                            rs.getString("level")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
   // mới sửa
   public boolean updateServiceQuantity(int serviceId, int newQuantity) {
    String sql = "UPDATE services SET capacity = ? WHERE id = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, newQuantity);
        ps.setInt(2, serviceId);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
    public List<Service> getAllServices() {
        List<Service> services = new ArrayList<>();
        String query = "SELECT * FROM services";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Service service = new Service(
                        rs.getInt("id"),
                    rs.getString("service_name"),
                    rs.getString("type"),
                    rs.getDouble("price"),
                    rs.getString("unit"),
                    rs.getInt("capacity"),
                    rs.getString("level")
                );
                services.add(service);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return services;
    }

    @SuppressWarnings("CallToPrintStackTrace")
    public boolean addService(Service service) {
        String query = "INSERT INTO services (service_name, type, price, unit, capacity, level) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, service.getService_name());
            pstmt.setString(2, service.getType());
            pstmt.setDouble(3, service.getPrice());
            pstmt.setString(4, service.getUnit());
            pstmt.setInt(5, service.getCapacity());
            pstmt.setString(6, service.getLevel());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
   
    public boolean updateService(Service service) {
        String query = "UPDATE services SET service_name = ?, type = ?, price = ?, unit = ?, capacity = ?, level = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, service.getService_name());
            pstmt.setString(2, service.getType());
            pstmt.setDouble(3, service.getPrice());
            pstmt.setString(4, service.getUnit());
            pstmt.setInt(5, service.getCapacity());
            pstmt.setString(6, service.getLevel());
            pstmt.setInt(7, service.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteService(int id) {
        String query = "DELETE FROM services WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}