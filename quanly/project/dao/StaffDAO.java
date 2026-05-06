package project.dao;

import project.model.Staff;
import project.database.DBConnection;

import java.sql.*;
import java.util.*;

public class StaffDAO {
    
    // CREATE
    public void addStaff(Staff staff) {
        String sql = "INSERT INTO staff(name, year, phone, email, position) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, staff.name);
            ps.setInt(2, staff.year);
            ps.setString(3, staff.phone);
            ps.setString(4, staff.email);
            ps.setString(5, staff.position);
            ps.executeUpdate();
            System.out.println("| Thêm thành công! |");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // READ
    public List<Staff> getAll() {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT * FROM staff";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Staff(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("year"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("position")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // UPDATE
    public void updateStaff(Staff staff) {
        String sql = "UPDATE staff SET name=?, year=?, phone=?, email=?, position=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, staff.name);
            ps.setInt(2, staff.year);
            ps.setString(3, staff.phone);
            ps.setString(4, staff.email);
            ps.setString(5, staff.position);
            ps.setInt(6, staff.id);

            ps.executeUpdate();
            System.out.println("Update thành công!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public void deleteStaff(int id) {
        String sql = "DELETE FROM staff WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("Xóa thành công!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}