package org.university.dao;

import org.university.config.DBConnection;
import org.university.entity.CourseAssignment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CourseAssignmentDAO {

    public int save(CourseAssignment assignment) throws Exception {
        String sql = "INSERT INTO CourseAssignments(lecturer_id,course_id,action) VALUES(?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, assignment.getLecturerId());
            ps.setInt(2, assignment.getCourseId());
            ps.setString(3, assignment.getAction());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new Exception("Failed to retrieve generated ID");
    }

    public List<CourseAssignment> findAll() throws Exception {
        List<CourseAssignment> list = new ArrayList<>();
        String sql = "SELECT * FROM CourseAssignments WHERE action='ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                CourseAssignment assignment = new CourseAssignment();
                assignment.setId(rs.getInt("id"));
                assignment.setLecturerId(rs.getInt("lecturer_id"));
                assignment.setCourseId(rs.getInt("course_id"));
                assignment.setAction(rs.getString("action"));
                list.add(assignment);
            }
        }
        return list;
    }

    public List<Object[]> findAllWithJoin() throws Exception {
        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT ca.id, l.name AS lecturer, c.name AS course " +
                   "FROM CourseAssignments ca " +
                   "JOIN Lecturers l ON ca.lecturer_id = l.id " +
                   "JOIN Courses c ON ca.course_id = c.id " +
                   "WHERE ca.action = 'ACTIVE' " +
                   "ORDER BY l.name, c.name";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("lecturer"),
                        rs.getString("course")
                });
            }
        }
        return list;
    }

    public CourseAssignment findById(int id) throws Exception {
        String sql = "SELECT * FROM CourseAssignments WHERE id=?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    CourseAssignment assignment = new CourseAssignment();
                    assignment.setId(rs.getInt("id"));
                    assignment.setLecturerId(rs.getInt("lecturer_id"));
                    assignment.setCourseId(rs.getInt("course_id"));
                    assignment.setAction(rs.getString("action"));
                    return assignment;
                }
            }
        }
        return null;
    }

    public void update(CourseAssignment assignment) throws Exception {
        String sql = "UPDATE CourseAssignments SET lecturer_id=?, course_id=?, action=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, assignment.getLecturerId());
            ps.setInt(2, assignment.getCourseId());
            ps.setString(3, assignment.getAction());
            ps.setInt(4, assignment.getId());
            ps.executeUpdate();
        }
    }

    public boolean existsByLecturerAndCourse(int lecturerId, int courseId) throws Exception {
        String sql = "SELECT COUNT(*) FROM CourseAssignments WHERE lecturer_id=? AND course_id=? AND action='ACTIVE'";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, lecturerId);
            ps.setInt(2, courseId);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<Object[]> searchByLecturerAndCourse(String lecturerName, String courseName) throws Exception {
        List<Object[]> list = new ArrayList<>();
        
        StringBuilder sql = new StringBuilder(
            "SELECT ca.id, l.name AS lecturer, c.name AS course " +
            "FROM CourseAssignments ca " +
            "JOIN Lecturers l ON ca.lecturer_id = l.id " +
            "JOIN Courses c ON ca.course_id = c.id " +
            "WHERE ca.action = 'ACTIVE'"
        );
        
        List<String> conditions = new ArrayList<>();
        
        if (lecturerName != null && !lecturerName.trim().isEmpty()) {
            conditions.add("l.name LIKE ?");
        }
        
        if (courseName != null && !courseName.trim().isEmpty()) {
            conditions.add("c.name LIKE ?");
        }
        
        if (!conditions.isEmpty()) {
            sql.append(" AND ").append(String.join(" AND ", conditions));
        }
        
        sql.append(" ORDER BY l.name, c.name");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            
            if (lecturerName != null && !lecturerName.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + lecturerName.trim() + "%");
            }
            
            if (courseName != null && !courseName.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + courseName.trim() + "%");
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                            rs.getInt("id"),
                            rs.getString("lecturer"),
                            rs.getString("course")
                    });
                }
            }
        }
        return list;
    }

    public void delete(int id) throws Exception {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM CourseAssignments WHERE id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
