package org.university.dao;

import org.university.config.DBConnection;
import org.university.entity.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public int saveStudent(Student student) throws Exception {
        String sql = "INSERT INTO Students(name,email,department_id,action) VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setInt(3, student.getDepartmentId());
            ps.setString(4, student.getAction());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new Exception("Failed to retrieve generated ID");
    }

    public List<Student> findAll() throws Exception {
        List<Student> list = new ArrayList<>();

        String sql = "SELECT * FROM Students WHERE (action='ACTIVE' OR action IS NULL) AND action<>'DELETE'";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setEmail(rs.getString("email"));
                s.setDepartmentId(rs.getInt("department_id"));
                s.setAction(rs.getString("action"));
                list.add(s);
            }
        }
        return list;
    }

    public void updateStudent(Student student) throws Exception {
        String sql = "UPDATE Students SET name=?, email=?, department_id=?, action=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setInt(3, student.getDepartmentId());
            ps.setString(4, student.getAction());
            ps.setInt(5, student.getId());
            
            ps.executeUpdate();
        }
    }

    public Student findById(int id) throws Exception {
        String sql = "SELECT * FROM Students WHERE id=?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Student student = new Student();
                    student.setId(rs.getInt("id"));
                    student.setName(rs.getString("name"));
                    student.setEmail(rs.getString("email"));
                    student.setDepartmentId(rs.getInt("department_id"));
                    student.setAction(rs.getString("action"));
                    return student;
                }
            }
        }
        return null;
    }

    public boolean existsByEmail(String email) throws Exception {
        String sql = "SELECT COUNT(*) FROM Students WHERE email=? AND action='ACTIVE'";
        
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
        String sql = "SELECT COUNT(*) FROM Students WHERE name=? AND action='ACTIVE'";
        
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

    public List<Student> searchByName(String name) throws Exception {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM Students WHERE (action='ACTIVE' OR action IS NULL) AND action<>'DELETE' AND name LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("id"));
                    s.setName(rs.getString("name"));
                    s.setEmail(rs.getString("email"));
                    s.setDepartmentId(rs.getInt("department_id"));
                    s.setAction(rs.getString("action"));
                    list.add(s);
                }
            }
        }
        return list;
    }

    public void deleteStudent(int id) throws Exception {
        String sql = "DELETE FROM Students WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
