package org.university.ui;

import org.university.controller.CourseController;
import org.university.dto.CourseDTO;
import org.university.entity.Course;
import org.university.entity.Department;
import org.university.exception.AppException;
import org.university.mapper.CourseMapper;
import org.university.service.DepartmentService;
import org.university.util.PaginationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class CoursePanel extends JPanel implements CourseController.ViewListener<CourseDTO> {

    private JTextField name = new JTextField(10);
    private JTextField credits = new JTextField(5);
    private JComboBox<Department> departmentCombo;
    private JTextField searchField = new JTextField(20);
    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"#","Name","Credits"},0);
    private JPanel paginationPanel;

    private CourseController courseController;
    private DepartmentService departmentService = new DepartmentService();
    private CourseAssignmentPanel assignmentPanel;
    private EnrollmentPanel enrollmentPanel;
    
    // Pagination
    private int currentPage = 1;
    private int pageSize = PaginationUtil.DEFAULT_PAGE_SIZE;
    private List<CourseDTO> allCourses = new ArrayList<>();

    public CoursePanel() {
        this.courseController = new CourseController();
        setLayout(new BorderLayout());
        

        courseController.addViewListener(this);

        JPanel form = new JPanel();
        form.add(new JLabel("Name"));
        form.add(name);
        form.add(new JLabel("Credits"));
        form.add(credits);
        form.add(new JLabel("Department"));
        
        departmentCombo = new JComboBox<>();
        loadDepartments();
        form.add(departmentCombo);


        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add");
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
        searchPanel.add(new JLabel("Search by Name:"));
        searchPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        JButton clearSearchBtn = new JButton("Clear Search");
        searchPanel.add(searchBtn);
        searchPanel.add(clearSearchBtn);

        JTable table = new JTable(model);

        // Create pagination panel
        paginationPanel = new JPanel();
        paginationPanel.setLayout(new BorderLayout());
        
        // Table container with search and pagination
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.add(searchPanel, BorderLayout.NORTH);
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        tableContainer.add(paginationPanel, BorderLayout.SOUTH);
        
        add(tableContainer, BorderLayout.CENTER);

        load();

        // Add table selection listener to populate form fields
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int selectedRow = table.getSelectedRow();
                
                try {
                    // Get current page data to find the correct course
                    List<CourseDTO> pageData = PaginationUtil.getPage(allCourses, currentPage, pageSize);
                    
                    if (selectedRow < pageData.size()) {
                        CourseDTO selectedCourse = pageData.get(selectedRow);
                        
                        name.setText(selectedCourse.getName());
                        credits.setText(String.valueOf(selectedCourse.getCredits()));
                        
                        // Set department selection
                        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
                            Department dept = departmentCombo.getItemAt(i);
                            if (dept.getId() == selectedCourse.getDepartmentId()) {
                                departmentCombo.setSelectedIndex(i);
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
                String courseName = name.getText();
                String creditsText = credits.getText();
                Department selectedDept = (Department) departmentCombo.getSelectedItem();
                
                if (courseName == null || courseName.trim().isEmpty()) {
                    throw new Exception("Please enter course name");
                }
                if (creditsText == null || creditsText.trim().isEmpty()) {
                    throw new Exception("Please enter course credits");
                }
                if (selectedDept == null || selectedDept.getId() <= 0) {
                    throw new Exception("Please select a department");
                }

                // Parse credits with validation
                int credits;
                try {
                    credits = Integer.parseInt(creditsText);
                    if (credits <= 0) {
                        throw new Exception("Credits must be greater than 0");
                    }
                } catch (NumberFormatException ex) {
                    throw new Exception("Please enter a valid number for credits");
                }

                // Show confirmation dialog
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to add this course?\n\n" +
                    "Name: " + courseName + "\n" +
                    "Credits: " + credits + "\n" +
                    "Department: " + selectedDept.getName(), 
                    "Confirm Add Course", JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                CourseDTO dto = new CourseDTO();
                dto.setName(courseName);
                dto.setCredits(credits);
                dto.setDepartmentId(selectedDept.getId());

                courseController.createCourse(dto);
                
                // Refresh other panels
                if (enrollmentPanel != null) {
                    enrollmentPanel.refreshCombo();
                }
                if (assignmentPanel != null) {
                    assignmentPanel.refreshCombo();
                }

            } catch (AppException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding course: " + ex.getMessage());
            }
        });

        updateBtn.addActionListener(e -> {
            try {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    throw new Exception("Please select a course to update");
                }

                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to update this course?", 
                    "Confirm Update", JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                // Get current page data to find the correct course
                List<CourseDTO> pageData = PaginationUtil.getPage(allCourses, currentPage, pageSize);
                
                if (selectedRow < pageData.size()) {
                    CourseDTO selectedCourse = pageData.get(selectedRow);
                    
                    CourseDTO dto = new CourseDTO();
                    dto.setId(selectedCourse.getId());  // Use actual course ID
                    dto.setName(name.getText());
                    dto.setCredits(Integer.parseInt(credits.getText()));
                    
                    Department selectedDept = (Department) departmentCombo.getSelectedItem();
                    if (selectedDept == null || selectedDept.getId() <= 0) {
                        throw new Exception("Please select a department");
                    }
                    dto.setDepartmentId(selectedDept.getId());
                    
                    courseController.updateCourse(dto);
                }

            } catch (AppException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error updating course: " + ex.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            try {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    throw new Exception("Please select a course to delete");
                }

                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete this course?", 
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                // Get current page data to find the correct course
                List<CourseDTO> pageData = PaginationUtil.getPage(allCourses, currentPage, pageSize);
                
                if (selectedRow < pageData.size()) {
                    CourseDTO selectedCourse = pageData.get(selectedRow);
                    int courseId = selectedCourse.getId();  // Use actual course ID
                    
                    courseController.deleteCourse(courseId);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        clearBtn.addActionListener(e -> {
            name.setText("");
            credits.setText("");
            departmentCombo.setSelectedIndex(0);
        });

        // Search button action listener
        searchBtn.addActionListener(e -> {
            performSearch();
        });

        // Clear search button action listener
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            performSearch(); // This will load all courses since search field is empty
        });

        // Add Enter key support for search field
        searchField.addActionListener(e -> {
            performSearch();
        });
    }

    private void load() {
        try {
            // Get all courses through controller
            allCourses = courseController.getAllCourses();
            
            // Update pagination
            updatePagination();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    private void performSearch() {
        try {
            String searchTerm = searchField.getText().trim();
            if (searchTerm.isEmpty()) {
                allCourses = courseController.getAllCourses();
            } else {
                allCourses = courseController.searchCoursesByName(searchTerm);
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
        List<CourseDTO> pageData = PaginationUtil.getPage(allCourses, currentPage, pageSize);
        
    
        int sequentialId = (currentPage - 1) * pageSize + 1;
        for (CourseDTO dto : pageData) {
            model.addRow(new Object[]{
                sequentialId++, 
                dto.getName(),
                dto.getCredits()
            });
        }
        
        // Update pagination controls
        int totalPages = PaginationUtil.getTotalPages(allCourses.size(), pageSize);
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
    
    private void loadDepartments() {
        try {
            departmentCombo.removeAllItems();
            departmentCombo.addItem(new Department(0, "Select Department"));
            
            List<Department> departments = departmentService.getAll();
            for (Department dept : departments) {
                departmentCombo.addItem(dept);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading departments: " + e.getMessage());
            // Add fallback departments
            departmentCombo.addItem(new Department(1, "Computer Science"));
            departmentCombo.addItem(new Department(2, "Electrical Engineering"));
            departmentCombo.addItem(new Department(3, "Mechanical Engineering"));
        }
    }

    public void setAssignmentPanel(CourseAssignmentPanel assignmentPanel) {
        this.assignmentPanel = assignmentPanel;
    }

    public void setEnrollmentPanel(EnrollmentPanel enrollmentPanel) {
        this.enrollmentPanel = enrollmentPanel;
    }
    
    // Implement ViewListener interface
    public void onDataChanged(List<CourseDTO> data) {
        SwingUtilities.invokeLater(() -> {
            allCourses = data;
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
