package org.university.ui;

import org.university.controller.EnrollmentController;
import org.university.dto.CourseDTO;
import org.university.dto.CreateEnrollmentDTO;
import org.university.dto.EnrollmentDTO;
import org.university.dto.StudentDTO;
import org.university.entity.Course;
import org.university.entity.Department;
import org.university.entity.Student;
import org.university.exception.AppException;
import org.university.mapper.CourseMapper;
import org.university.mapper.StudentMapper;
import org.university.service.CourseService;
import org.university.service.StudentService;
import org.university.util.PaginationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class EnrollmentPanel extends JPanel implements EnrollmentController.ViewListener<EnrollmentDTO> {

    private JComboBox<Student> studentBox = new JComboBox<>();
    private JComboBox<Course> courseBox = new JComboBox<>();
    private JTextField grade = new JTextField(5);
    private JTextField studentSearchField = new JTextField(15);
    private JTextField courseSearchField = new JTextField(15);
    private JTable table;
    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"#","Student","Course","Grade"},0);
    private JPanel paginationPanel;

    private EnrollmentController enrollmentController;
    private StudentService studentService = new StudentService();
    private CourseService courseService = new CourseService();
    
    // Pagination
    private int currentPage = 1;
    private int pageSize = PaginationUtil.DEFAULT_PAGE_SIZE;
    private List<Object[]> allEnrollments = new ArrayList<>();

    public EnrollmentPanel() {
        this.enrollmentController = new EnrollmentController();
        setLayout(new BorderLayout());
        

        enrollmentController.addViewListener(this);

        JPanel form = new JPanel(new GridLayout(3, 3, 5, 5));
        form.add(new JLabel("Student"));
        form.add(studentBox);
        form.add(new JLabel(""));
        
        form.add(new JLabel("Course"));
        form.add(courseBox);
        form.add(new JLabel(""));
        
        form.add(new JLabel("Grade"));
        form.add(grade);
        

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Enroll");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);
        
        form.add(buttonPanel);

        add(form,BorderLayout.NORTH);

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Student Name:"));
        searchPanel.add(studentSearchField);
        searchPanel.add(new JLabel("Course Name:"));
        searchPanel.add(courseSearchField);
        JButton searchBtn = new JButton("Search");
        JButton clearSearchBtn = new JButton("Clear Search");
        searchPanel.add(searchBtn);
        searchPanel.add(clearSearchBtn);

        table = new JTable(model);

        paginationPanel = new JPanel();
        paginationPanel.setLayout(new BorderLayout());
        
        // Table container with search and pagination
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.add(searchPanel, BorderLayout.NORTH);
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        tableContainer.add(paginationPanel, BorderLayout.SOUTH);
        
        add(tableContainer, BorderLayout.CENTER);

        loadCombo();
        loadTable();


        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int selectedRow = table.getSelectedRow();
                
                try {
                    // Get current page data to find the correct enrollment
                    List<Object[]> pageData = PaginationUtil.getPage(allEnrollments, currentPage, pageSize);
                    
                    if (selectedRow < pageData.size()) {
                        Object[] selectedEnrollmentData = pageData.get(selectedRow);
                        int enrollmentId = (int) selectedEnrollmentData[0]; 
                        
                        // Get enrollment details from controller
                        List<EnrollmentDTO> enrollments = enrollmentController.getAllEnrollments();
                        for (EnrollmentDTO dto : enrollments) {
                            if (dto.getId() == enrollmentId) {
                                // Set student selection
                                for (int i = 0; i < studentBox.getItemCount(); i++) {
                                    Student student = studentBox.getItemAt(i);
                                    if (student.getId() == dto.getStudentId()) {
                                        studentBox.setSelectedIndex(i);
                                        break;
                                    }
                                }
                                
                                // Set course selection
                                for (int i = 0; i < courseBox.getItemCount(); i++) {
                                    Course course = courseBox.getItemAt(i);
                                    if (course.getId() == dto.getCourseId()) {
                                        courseBox.setSelectedIndex(i);
                                        break;
                                    }
                                }
                                
                                grade.setText(dto.getGrade());
                                break;
                            }
                        }
                    }
                } catch (Exception ex) {
                    // Handle error 
                }
            }
        });

        addBtn.addActionListener(e -> {
            try {
                Student selectedStudent = (Student) studentBox.getSelectedItem();
                Course selectedCourse = (Course) courseBox.getSelectedItem();
                String gradeText = grade.getText();
                
                if (selectedStudent == null || selectedStudent.getId() <= 0) {
                    throw new Exception("Please select a student");
                }
                if (selectedCourse == null || selectedCourse.getId() <= 0) {
                    throw new Exception("Please select a course");
                }
                if (gradeText == null || gradeText.trim().isEmpty()) {
                    throw new Exception("Please enter a grade");
                }

                // Show confirmation dialog
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to add this enrollment?\n\n" +
                    "Student: " + selectedStudent.getName() + "\n" +
                    "Course: " + selectedCourse.getName() + "\n" +
                    "Grade: " + gradeText, 
                    "Confirm Add Enrollment", JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                CreateEnrollmentDTO dto = new CreateEnrollmentDTO();
                dto.setStudentId(selectedStudent.getId());
                dto.setCourseId(selectedCourse.getId());
                dto.setGrade(gradeText);

                enrollmentController.createEnrollment(dto);

            } catch (AppException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding enrollment: " + ex.getMessage());
            }
        });

        updateBtn.addActionListener(e -> {
            try {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    throw new Exception("Please select an enrollment to update");
                }

                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to update this enrollment?", 
                    "Confirm Update", JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                Student s = (Student) studentBox.getSelectedItem();
                Course c = (Course) courseBox.getSelectedItem();

                // Get current page data to find the correct enrollment
                List<Object[]> pageData = PaginationUtil.getPage(allEnrollments, currentPage, pageSize);
                
                if (selectedRow < pageData.size()) {
                    Object[] selectedEnrollmentData = pageData.get(selectedRow);
                    int enrollmentId = (int) selectedEnrollmentData[0]; 
                    
                    EnrollmentDTO dto = new EnrollmentDTO();
                    dto.setId(enrollmentId);
                    dto.setStudentId(s.getId());
                    dto.setCourseId(c.getId());
                    dto.setGrade(grade.getText());
                    
                    enrollmentController.updateEnrollment(dto);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            try {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    throw new Exception("Please select an enrollment to delete");
                }

                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete this enrollment?", 
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                // Get current page data to find the correct enrollment
                List<Object[]> pageData = PaginationUtil.getPage(allEnrollments, currentPage, pageSize);
                
                if (selectedRow < pageData.size()) {
                    Object[] selectedEnrollmentData = pageData.get(selectedRow);
                    int enrollmentId = (int) selectedEnrollmentData[0];
                    
                    enrollmentController.deleteEnrollment(enrollmentId);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        clearBtn.addActionListener(e -> {
            studentBox.setSelectedIndex(0);
            courseBox.setSelectedIndex(0);
            grade.setText("");
        });

        // Search button action listener
        searchBtn.addActionListener(e -> {
            performSearch();
        });

        // Clear search button action listener
        clearSearchBtn.addActionListener(e -> {
            studentSearchField.setText("");
            courseSearchField.setText("");
            performSearch(); // This will load all enrollments since search fields are empty
        });

        // Add Enter key support for search fields
        studentSearchField.addActionListener(e -> {
            performSearch();
        });
        
        courseSearchField.addActionListener(e -> {
            performSearch();
        });
    }

    private void loadCombo() {
        try {
            for (StudentDTO dto : studentService.getAll()) {
                studentBox.addItem(StudentMapper.toEntity(dto));
            }

            for (CourseDTO dto : courseService.getAll()) {
                courseBox.addItem(CourseMapper.toEntity(dto));
            }

        } catch (AppException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }
    
    private void loadTable() {
        try {
            // Get all enrollments through controller
            allEnrollments = enrollmentController.getAllEnrollmentsWithJoin();
            
            // Update pagination
            updatePagination();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    private void performSearch() {
        try {
            String studentName = studentSearchField.getText().trim();
            String courseName = courseSearchField.getText().trim();
            
            if (studentName.isEmpty() && courseName.isEmpty()) {
                allEnrollments = enrollmentController.getAllEnrollmentsWithJoin();
            } else {
                allEnrollments = enrollmentController.searchEnrollmentsByStudentAndCourse(studentName, courseName);
            }
            currentPage = 1; // Reset to first page when searching
            updatePagination();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error searching: " + e.getMessage());
        }
    }
    
    private void updatePagination() {
        // Clear table
        model.setRowCount(0);
        
        // Get current page data
        List<Object[]> pageData = PaginationUtil.getPage(allEnrollments, currentPage, pageSize);
        
        
        int sequentialId = (currentPage - 1) * pageSize + 1;
        for (Object[] row : pageData) {
            Object[] tableRow = new Object[]{
                sequentialId++,  
                row[1],  // Student name
                row[2],  // Course name  
                row[3]   // Grade
            };
            model.addRow(tableRow);
        }
        
        // Update pagination controls
        int totalPages = PaginationUtil.getTotalPages(allEnrollments.size(), pageSize);
        JPanel newPaginationPanel = PaginationUtil.createPaginationPanel(
            currentPage, 
            totalPages, 
            newPage -> {
                currentPage = newPage;
                updatePagination();
            }
        );
        
        // Update pagination panel
        paginationPanel.removeAll();
        paginationPanel.add(newPaginationPanel, BorderLayout.CENTER);
        paginationPanel.revalidate();
        paginationPanel.repaint();
    }

    public void refreshCombo() {
        studentBox.removeAllItems();
        courseBox.removeAllItems();
        loadCombo();
    }
    

    public void onDataChanged(List<EnrollmentDTO> data) {
        SwingUtilities.invokeLater(() -> {
            // Convert to Object[] format for table
            allEnrollments = enrollmentController.getAllEnrollmentsWithJoin();
            updatePagination();
        });
    }
    
    public void onError(String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        });
    }
    
    public void onSuccess(String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
        });
    }
}

