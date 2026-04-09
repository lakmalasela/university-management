package org.university.ui;

import org.university.controller.StudentController;
import org.university.dto.CreateStudentDTO;
import org.university.dto.StudentDTO;
import org.university.entity.Department;
import org.university.exception.AppException;
import org.university.service.DepartmentService;
import org.university.util.PaginationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class StudentPanel extends JPanel implements StudentController.ViewListener<StudentDTO> {
    private JTextField nameField = new JTextField(15);
    private JTextField emailField = new JTextField(15);
    private JComboBox<Department> departmentCombo;
    private JTextField searchField = new JTextField(20);
    private JTable table;
    private DefaultTableModel model;
    private JPanel paginationPanel;

    private StudentController studentController;
    private DepartmentService departmentService = new DepartmentService();
    private CourseAssignmentPanel assignmentPanel;
    private EnrollmentPanel enrollmentPanel;

    // Pagination
    private int currentPage = 1;
    private int pageSize = PaginationUtil.DEFAULT_PAGE_SIZE;
    private List<StudentDTO> allStudents = new ArrayList<>();

    public StudentPanel() {
        this.studentController = new StudentController();
        setLayout(new BorderLayout());
        

        studentController.addViewListener(this);


        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Email"));
        form.add(emailField);
        form.add(new JLabel("Department"));

        // Load departments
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

        form.add(new JLabel("Actions:"));
        form.add(buttonPanel);

        add(form, BorderLayout.NORTH);

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search by Name:"));
        searchPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        JButton clearSearchBtn = new JButton("Clear Search");
        searchPanel.add(searchBtn);
        searchPanel.add(clearSearchBtn);
        
        // Table container with search and pagination
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.add(searchPanel, BorderLayout.NORTH);
        
        // Table
        model = new DefaultTableModel(new String[]{"#", "Name", "Email"}, 0);
        table = new JTable(model);

        // Create pagination panel
        paginationPanel = new JPanel();
        paginationPanel.setLayout(new BorderLayout());

        // Add table and pagination to container
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        tableContainer.add(paginationPanel, BorderLayout.SOUTH);

        add(tableContainer, BorderLayout.CENTER);

        // Load Data
        loadTable();

        // Add table selection listener to populate form fields
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int selectedRow = table.getSelectedRow();
                
                try {
                    // Get current page data to find the correct student
                    List<StudentDTO> pageData = PaginationUtil.getPage(allStudents, currentPage, pageSize);
                    
                    if (selectedRow < pageData.size()) {
                        StudentDTO selectedStudent = pageData.get(selectedRow);
                        
                        nameField.setText(selectedStudent.getName());
                        emailField.setText(selectedStudent.getEmail());

                        // Set department selection
                        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
                            Department dept = departmentCombo.getItemAt(i);
                            if (dept.getId() == selectedStudent.getDepartmentId()) {
                                departmentCombo.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                } catch (Exception ex) {
                    // Handle error  or show message
                }
            }
        });

        // Add Action
        addBtn.addActionListener(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            Department selectedDept = (Department) departmentCombo.getSelectedItem();

            // Show confirmation dialog
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to add this student?\n\n" +
                            "Name: " + name + "\n" +
                            "Email: " + email + "\n" +
                            "Department: " + (selectedDept != null ? selectedDept.getName() : "None"),
                    "Confirm Add Student", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                CreateStudentDTO dto = new CreateStudentDTO();
                dto.setName(name);
                dto.setEmail(email);
                if (selectedDept != null) {
                    dto.setDepartmentId(selectedDept.getId());
                }

                studentController.createStudent(dto);
                
                // Refresh other panels
                if (enrollmentPanel != null) {
                    enrollmentPanel.refreshCombo();
                }
                if (assignmentPanel != null) {
                    assignmentPanel.refreshCombo();
                }
            }
        });

        updateBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a student to update");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to update this student?",
                    "Confirm Update", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // Get current page data to find the correct student
                List<StudentDTO> pageData = PaginationUtil.getPage(allStudents, currentPage, pageSize);
                
                if (selectedRow < pageData.size()) {
                    StudentDTO selectedStudent = pageData.get(selectedRow);
                    
                    StudentDTO dto = new StudentDTO();
                    dto.setId(selectedStudent.getId());
                    dto.setName(nameField.getText());
                    dto.setEmail(emailField.getText());

                    Department selectedDept = (Department) departmentCombo.getSelectedItem();
                    if (selectedDept != null && selectedDept.getId() > 0) {
                        dto.setDepartmentId(selectedDept.getId());
                    }

                    studentController.updateStudent(dto);
                }
            }
        });

        deleteBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a student to delete");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this student?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                // Get current page data to find the correct student
                List<StudentDTO> pageData = PaginationUtil.getPage(allStudents, currentPage, pageSize);
                
                if (selectedRow < pageData.size()) {
                    StudentDTO selectedStudent = pageData.get(selectedRow);
                    studentController.deleteStudent(selectedStudent.getId());
                }
            }
        });

        clearBtn.addActionListener(e -> {
            nameField.setText("");
            emailField.setText("");
            departmentCombo.setSelectedIndex(0);
        });

        // Search button action listener
        searchBtn.addActionListener(e -> {
            performSearch();
        });

        // Clear search button action listener
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            performSearch(); // This will load all students since search field is empty
        });

        // Add Enter key support for search field
        searchField.addActionListener(e -> {
            performSearch();
        });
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
            e.printStackTrace();
            // Add fallback departments
            departmentCombo.addItem(new Department(1, "Computer Science"));
            departmentCombo.addItem(new Department(2, "Electrical Engineering"));
            departmentCombo.addItem(new Department(3, "Mechanical Engineering"));
        }
    }

    private void loadTable() {
        try {

            allStudents = studentController.getAllStudents();
            // Update pagination
            updatePagination();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    private void performSearch() {
        try {
            String searchTerm = searchField.getText().trim();
            if (searchTerm.isEmpty()) {
                allStudents = studentController.getAllStudents();
            } else {
                allStudents = studentController.searchStudentsByName(searchTerm);
            }
            currentPage = 1; // Reset to first page when searching
            updatePagination();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching: " + e.getMessage());
        }
    }
    
    private void updatePagination() {
        // Clear table
        model.setRowCount(0);
        // Get current page data
        List<StudentDTO> pageData = PaginationUtil.getPage(allStudents, currentPage, pageSize);
        

        int sequentialId = (currentPage - 1) * pageSize + 1;
        for (StudentDTO dto : pageData) {
            model.addRow(new Object[]{
                    sequentialId++, 
                    dto.getName(),
                    dto.getEmail()
            });
        }
        
        // Update pagination controls
        int totalPages = PaginationUtil.getTotalPages(allStudents.size(), pageSize);
        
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
        paginationPanel.setVisible(true); // Ensure visibility
        paginationPanel.revalidate();
        paginationPanel.repaint();
        
        // Force panel to show
        paginationPanel.setPreferredSize(new Dimension(paginationPanel.getPreferredSize().width, 50));
    }

    public void setAssignmentPanel(CourseAssignmentPanel assignmentPanel) {
        this.assignmentPanel = assignmentPanel;
    }

    public void setEnrollmentPanel(EnrollmentPanel enrollmentPanel) {
        this.enrollmentPanel = enrollmentPanel;
    }
    
    // Implement ViewListener interface
    public void onDataChanged(List<StudentDTO> data) {
        SwingUtilities.invokeLater(() -> {
            allStudents = data;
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
