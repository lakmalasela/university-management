package org.university;

import org.university.ui.*;

import javax.swing.*;

public class UniversityApp {
    public static void main(String[] args) {
        JFrame frame = new JFrame("University Management System");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Create panels with references to each other
        CourseAssignmentPanel assignmentPanel = new CourseAssignmentPanel();
        EnrollmentPanel enrollmentPanel = new EnrollmentPanel();
        
        StudentPanel studentPanel = new StudentPanel();
        studentPanel.setAssignmentPanel(assignmentPanel);
        studentPanel.setEnrollmentPanel(enrollmentPanel);
        
        CoursePanel coursePanel = new CoursePanel();
        coursePanel.setAssignmentPanel(assignmentPanel);
        coursePanel.setEnrollmentPanel(enrollmentPanel);
        
        LecturerPanel lecturerPanel = new LecturerPanel();
        lecturerPanel.setAssignmentPanel(assignmentPanel);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Students", studentPanel);
        tabs.add("Courses", coursePanel);
        tabs.add("Enrollments", enrollmentPanel);
        tabs.add("Lecturers", lecturerPanel);
        tabs.add("Course Assignments", assignmentPanel);

        frame.add(tabs);
        frame.setVisible(true);
    }
}
