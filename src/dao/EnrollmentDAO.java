package dao;

import config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import models.Enrollment;

public class EnrollmentDAO {
    
    public List<Enrollment> findAll() {
        List<Enrollment> list = new ArrayList<>();
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            String sql = "SELECT * FROM enrollments";
            Statement stat = conn.createStatement();
            ResultSet rs = stat.executeQuery(sql);
            while (rs.next()) {
                Enrollment e = new Enrollment(
                    rs.getInt("enrollment_id"),
                    rs.getInt("student_id"),
                    rs.getInt("course_id"),
                    rs.getString("enrollment_date")
                );
                list.add(e);
            }
        } catch (SQLException ex) {
        }
        return list;
    }
    
    public boolean isDuplicate(Integer studentId, Integer courseId) {
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            String sql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
        }
        return false;
    }
    
    public boolean insertOne(Enrollment e) {
        if (isDuplicate(e.getStudentId(), e.getCourseId())) {
            return false;
        }
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO enrollments (student_id, course_id, enrollment_date) VALUES (?, ?, ?)"
            );
            ps.setInt(1, e.getStudentId());
            ps.setInt(2, e.getCourseId());
            ps.setString(3, e.getEnrollmentDate());
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
        }
        return false;
    }
    
    public boolean updateOne(Enrollment e) {
        String sql = "UPDATE enrollments SET student_id = ?, course_id = ?, enrollment_date = ? WHERE enrollment_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, e.getStudentId());
            ps.setInt(2, e.getCourseId());
            ps.setString(3, e.getEnrollmentDate());
            ps.setInt(4, e.getEnrollmentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
        }
        return false;
    }
    
    public boolean deleteOne(Enrollment e) {
        String sql = "DELETE FROM enrollments WHERE enrollment_id = ?";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, e.getEnrollmentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
           
        }
        return false;
    }
}