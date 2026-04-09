package org.university.dao;

import org.university.config.DBConnection;
import org.university.entity.Lecturer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LecturerDAO {

    public int save(Lecturer lecturer) throws Exception {
        String sql = "INSERT INTO Lecturers(name,email,department_id,action) VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, lecturer.getName());
            ps.setString(2, lecturer.getEmail());
            ps.setInt(3, lecturer.getDepartmentId());
            ps.setString(4, lecturer.getAction());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new Exception("Failed to retrieve generated ID");
    }

    public List<Lecturer> findAll() throws Exception {
        List<Lecturer> list = new ArrayList<>();

        String sql = "SELECT * FROM Lecturers WHERE action='ACTIVE' ORDER BY name";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Lecturer l = new Lecturer();
                l.setId(rs.getInt("id"));
                l.setName(rs.getString("name"));
                l.setEmail(rs.getString("email"));
                l.setDepartmentId(rs.getInt("department_id"));
                l.setAction(rs.getString("action"));
                list.add(l);
            }
        }
        return list;
    }

    public Lecturer findById(int id) throws Exception {
        String sql = "SELECT * FROM Lecturers WHERE id=?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Lecturer lecturer = new Lecturer();
                    lecturer.setId(rs.getInt("id"));
                    lecturer.setName(rs.getString("name"));
                    lecturer.setEmail(rs.getString("email"));
                    lecturer.setDepartmentId(rs.getInt("department_id"));
                    lecturer.setAction(rs.getString("action"));
                    return lecturer;
                }
            }
        }
        return null;
    }

    public void update(Lecturer lecturer) throws Exception {
        String sql = "UPDATE Lecturers SET name=?, email=?, department_id=?, action=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, lecturer.getName());
            ps.setString(2, lecturer.getEmail());
            ps.setInt(3, lecturer.getDepartmentId());
            ps.setString(4, lecturer.getAction());
            ps.setInt(5, lecturer.getId());
            ps.executeUpdate();
        }
    }

    public boolean existsByEmail(String email) throws Exception {
        String sql = "SELECT COUNT(*) FROM Lecturers WHERE email=? AND action='ACTIVE'";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, email);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean existsByName(String name) throws Exception {
        String sql = "SELECT COUNT(*) FROM Lecturers WHERE name=? AND action='ACTIVE'";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, name);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<Lecturer> searchByName(String name) throws Exception {
        List<Lecturer> list = new ArrayList<>();
        String sql = "SELECT * FROM Lecturers WHERE action='ACTIVE' AND name LIKE ? ORDER BY name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Lecturer l = new Lecturer();
                    l.setId(rs.getInt("id"));
                    l.setName(rs.getString("name"));
                    l.setEmail(rs.getString("email"));
                    l.setDepartmentId(rs.getInt("department_id"));
                    l.setAction(rs.getString("action"));
                    list.add(l);
                }
            }
        }
        return list;
    }

    public void delete(int id) throws Exception {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Lecturers WHERE id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
