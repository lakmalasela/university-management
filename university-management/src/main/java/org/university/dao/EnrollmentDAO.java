package org.university.dao;

import org.university.config.DBConnection;
import org.university.entity.Enrollment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    public int save(Enrollment enrollment) throws Exception {
        String sql = "INSERT INTO Enrollments(student_id,course_id,grade,action) VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, enrollment.getStudentId());
            ps.setInt(2, enrollment.getCourseId());
            ps.setString(3, enrollment.getGrade());
            ps.setString(4, enrollment.getAction());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new Exception("Failed to retrieve generated ID");
    }

    public List<Enrollment> findAll() throws Exception {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT * FROM Enrollments WHERE action='ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Enrollment enrollment = new Enrollment();
                enrollment.setId(rs.getInt("id"));
                enrollment.setStudentId(rs.getInt("student_id"));
                enrollment.setCourseId(rs.getInt("course_id"));
                enrollment.setGrade(rs.getString("grade"));
                enrollment.setAction(rs.getString("action"));
                list.add(enrollment);
            }
        }
        return list;
    }

    public List<Object[]> getAllWithJoin() throws Exception {
        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT e.id, s.name AS student, c.name AS course, e.grade " +
                   "FROM Enrollments e " +
                   "JOIN Students s ON e.student_id = s.id " +
                   "JOIN Courses c ON e.course_id = c.id " +
                   "WHERE e.action = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("student"),
                        rs.getString("course"),
                        rs.getString("grade")
                });
            }
        }
        return list;
    }

    public Enrollment findById(int id) throws Exception {
        String sql = "SELECT * FROM Enrollments WHERE id=?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Enrollment enrollment = new Enrollment();
                    enrollment.setId(rs.getInt("id"));
                    enrollment.setStudentId(rs.getInt("student_id"));
                    enrollment.setCourseId(rs.getInt("course_id"));
                    enrollment.setGrade(rs.getString("grade"));
                    enrollment.setAction(rs.getString("action"));
                    return enrollment;
                }
            }
        }
        return null;
    }

    public void update(Enrollment enrollment) throws Exception {
        String sql = "UPDATE Enrollments SET student_id=?, course_id=?, grade=?, action=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, enrollment.getStudentId());
            ps.setInt(2, enrollment.getCourseId());
            ps.setString(3, enrollment.getGrade());
            ps.setString(4, enrollment.getAction());
            ps.setInt(5, enrollment.getId());
            
            ps.executeUpdate();
        }
    }

    public boolean existsByStudentAndCourse(int studentId, int courseId) throws Exception {
        String sql = "SELECT COUNT(*) FROM Enrollments WHERE student_id=? AND course_id=? AND action='ACTIVE'";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public List<Object[]> searchByStudentAndCourse(String studentName, String courseName) throws Exception {
        List<Object[]> list = new ArrayList<>();
        
        StringBuilder sql = new StringBuilder(
            "SELECT e.id, s.name AS student, c.name AS course, e.grade " +
            "FROM Enrollments e " +
            "JOIN Students s ON e.student_id = s.id " +
            "JOIN Courses c ON e.course_id = c.id " +
            "WHERE e.action = 'ACTIVE'"
        );
        
        List<String> conditions = new ArrayList<>();
        
        if (studentName != null && !studentName.trim().isEmpty()) {
            conditions.add("s.name LIKE ?");
        }
        
        if (courseName != null && !courseName.trim().isEmpty()) {
            conditions.add("c.name LIKE ?");
        }
        
        if (!conditions.isEmpty()) {
            sql.append(" AND ").append(String.join(" AND ", conditions));
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            
            if (studentName != null && !studentName.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + studentName.trim() + "%");
            }
            
            if (courseName != null && !courseName.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + courseName.trim() + "%");
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                            rs.getInt("id"),
                            rs.getString("student"),
                            rs.getString("course"),
                            rs.getString("grade")
                    });
                }
            }
        }
        return list;
    }

    public void delete(int id) throws Exception {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Enrollments WHERE id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
