package org.university.dao;

import org.university.config.DBConnection;
import org.university.entity.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {
    public int save(Course c) throws Exception {
        String sql = "INSERT INTO Courses(name,credits,department_id,action) VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getName());
            ps.setInt(2, c.getCredits());
            ps.setInt(3, c.getDepartmentId());
            ps.setString(4, c.getAction());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new Exception("Failed to retrieve generated ID");
    }

    public List<Course> findAll() throws Exception {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM Courses WHERE action='ACTIVE'";
       

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Course c = new Course();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setCredits(rs.getInt("credits"));
                c.setDepartmentId(rs.getInt("department_id"));
                c.setAction(rs.getString("action"));
                list.add(c);
               
            }
        }
      
        return list;
    }

    public Course findById(int id) throws Exception {
        String sql = "SELECT * FROM Courses WHERE id=?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Course course = new Course();
                    course.setId(rs.getInt("id"));
                    course.setName(rs.getString("name"));
                    course.setCredits(rs.getInt("credits"));
                    course.setDepartmentId(rs.getInt("department_id"));
                    course.setAction(rs.getString("action"));
                    return course;
                }
            }
        }
        return null;
    }

    public void update(Course course) throws Exception {
        String sql = "UPDATE Courses SET name=?, credits=?, department_id=?, action=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, course.getName());
            ps.setInt(2, course.getCredits());
            ps.setInt(3, course.getDepartmentId());
            ps.setString(4, course.getAction());
            ps.setInt(5, course.getId());
            
            ps.executeUpdate();
        }
    }

    public boolean existsByName(String name) throws Exception {
        String sql = "SELECT COUNT(*) FROM Courses WHERE name=? AND action='ACTIVE'";
        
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

    public List<Course> searchByName(String name) throws Exception {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM Courses WHERE action='ACTIVE' AND name LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Course c = new Course();
                    c.setId(rs.getInt("id"));
                    c.setName(rs.getString("name"));
                    c.setCredits(rs.getInt("credits"));
                    c.setDepartmentId(rs.getInt("department_id"));
                    c.setAction(rs.getString("action"));
                    list.add(c);
                }
            }
        }
        return list;
    }

    public void delete(int id) throws Exception {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Courses WHERE id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
