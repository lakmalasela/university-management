package org.university.ui;

import org.university.controller.LecturerController;
import org.university.dto.CreateLecturerDTO;
import org.university.dto.LecturerDTO;
import org.university.entity.Department;
import org.university.entity.Lecturer;
import org.university.exception.AppException;
import org.university.mapper.LecturerMapper;
import org.university.service.DepartmentService;
import org.university.util.PaginationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class LecturerPanel extends JPanel implements LecturerController.ViewListener<LecturerDTO> {

    private JTextField nameField = new JTextField(15);
    private JTextField emailField = new JTextField(15);
    private JComboBox<Department> departmentCombo;
    private JTextField searchField = new JTextField(20);
    private JTable table;
    private DefaultTableModel model;
    private JPanel paginationPanel;

    private LecturerController lecturerController;
    private DepartmentService departmentService = new DepartmentService();
    private CourseAssignmentPanel assignmentPanel;
    
    // Pagination
    private int currentPage = 1;
    private int pageSize = PaginationUtil.DEFAULT_PAGE_SIZE;
    private List<LecturerDTO> allLecturers = new ArrayList<>();

    public LecturerPanel() {
        this.lecturerController = new LecturerController();
        setLayout(new BorderLayout());
        

        lecturerController.addViewListener(this);


        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Email"));
        form.add(emailField);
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

        // Table
        model = new DefaultTableModel(new String[]{"#", "Name", "Email"}, 0);
        table = new JTable(model);

        paginationPanel = new JPanel();
        paginationPanel.setLayout(new BorderLayout());
        
        // Table container with search and pagination
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.add(searchPanel, BorderLayout.NORTH);
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        tableContainer.add(paginationPanel, BorderLayout.SOUTH);
        
        add(tableContainer, BorderLayout.CENTER);

        // Load Data
        loadTable();


        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int selectedRow = table.getSelectedRow();
                
                // Get the actual lecturer data from the current page
                List<LecturerDTO> pageData = PaginationUtil.getPage(allLecturers, currentPage, pageSize);
                if (selectedRow >= 0 && selectedRow < pageData.size()) {
                    LecturerDTO dto = pageData.get(selectedRow);
                    
                    nameField.setText(dto.getName());
                    emailField.setText(dto.getEmail());
                    
                    // Set department selection
                    SwingUtilities.invokeLater(() -> {
                        boolean departmentFound = false;
                        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
                            Department dept = departmentCombo.getItemAt(i);
                            if (dept.getId() == dto.getDepartmentId()) {
                                departmentCombo.setSelectedItem(dept);
                                departmentFound = true;
                                departmentCombo.repaint();
                                break;
                            }
                        }
                        if (!departmentFound) {
                            System.out.println("Department not found for ID: " + dto.getDepartmentId());
                        }
                    });
                }
            }
        });

        // Add Action
        addBtn.addActionListener(e -> {
            try {
                String name = nameField.getText();
                String email = emailField.getText();
                Department selectedDept = (Department) departmentCombo.getSelectedItem();
                
                if (name == null || name.trim().isEmpty()) {
                    throw new Exception("Please enter lecturer name");
                }
                if (email == null || email.trim().isEmpty()) {
                    throw new Exception("Please enter lecturer email");
                }
                if (selectedDept == null || selectedDept.getId() <= 0) {
                    throw new Exception("Please select a department");
                }

                // Show confirmation dialog
                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to add this lecturer?\n\n" +
                    "Name: " + name + "\n" +
                    "Email: " + email + "\n" +
                    "Department: " + selectedDept.getName(), 
                    "Confirm Add Lecturer", JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                CreateLecturerDTO dto = new CreateLecturerDTO();
                dto.setName(name);
                dto.setEmail(email);
                dto.setDepartmentId(selectedDept.getId());

                lecturerController.createLecturer(dto);
                
                // Refresh assignment panel dropdown
                if (assignmentPanel != null) {
                    assignmentPanel.refreshCombo();
                }

                // Clear form
                nameField.setText("");
                emailField.setText("");
                departmentCombo.setSelectedIndex(0);

            } catch (AppException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding lecturer: " + ex.getMessage());
            }
        });

        updateBtn.addActionListener(e -> {
            try {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    throw new Exception("Please select a lecturer to update");
                }

                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to update this lecturer?", 
                    "Confirm Update", JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                // Get the actual lecturer data from the current page
                List<LecturerDTO> pageData = PaginationUtil.getPage(allLecturers, currentPage, pageSize);
                if (selectedRow >= 0 && selectedRow < pageData.size()) {
                    LecturerDTO existingDto = pageData.get(selectedRow);
                    
                    LecturerDTO dto = new LecturerDTO();
                    dto.setId(existingDto.getId());
                    dto.setName(nameField.getText());
                    dto.setEmail(emailField.getText());
                    
                    Department selectedDept = (Department) departmentCombo.getSelectedItem();
                    if (selectedDept == null || selectedDept.getId() <= 0) {
                        throw new Exception("Please select a department");
                    }
                    dto.setDepartmentId(selectedDept.getId());
                    
                    lecturerController.updateLecturer(dto);

                    // Refresh assignment panel dropdown
                    if (assignmentPanel != null) {
                        assignmentPanel.refreshCombo();
                    }
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            try {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    throw new Exception("Please select a lecturer to delete");
                }

                int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete this lecturer?", 
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                // Get the actual lecturer data from the current page
                List<LecturerDTO> pageData = PaginationUtil.getPage(allLecturers, currentPage, pageSize);
                if (selectedRow >= 0 && selectedRow < pageData.size()) {
                    LecturerDTO dto = pageData.get(selectedRow);
                    lecturerController.deleteLecturer(dto.getId());

                    // Refresh assignment panel dropdown
                    if (assignmentPanel != null) {
                        assignmentPanel.refreshCombo();
                    }
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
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
            performSearch(); 
        });

        // Add Enter key support for search field
        searchField.addActionListener(e -> {
            performSearch();
        });
    }

    public void setAssignmentPanel(CourseAssignmentPanel assignmentPanel) {
        this.assignmentPanel = assignmentPanel;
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
            // Add fallback department
            departmentCombo.addItem(new Department(1, "Computer Science"));
            departmentCombo.addItem(new Department(2, "Electrical Engineering"));
            departmentCombo.addItem(new Department(3, "Mechanical Engineering"));
        }
    }

    private void loadTable() {
        try {
            // Get all lecturers through controller
            allLecturers = lecturerController.getAllLecturers();
            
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
                allLecturers = lecturerController.getAllLecturers();
            } else {
                allLecturers = lecturerController.searchLecturersByName(searchTerm);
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
        List<LecturerDTO> pageData = PaginationUtil.getPage(allLecturers, currentPage, pageSize);
        
        int sequentialId = (currentPage - 1) * pageSize + 1;
        for (LecturerDTO dto : pageData) {
            model.addRow(new Object[]{
                    sequentialId++,  
                    dto.getName(),
                    dto.getEmail()
            });
        }
        
        // Update pagination controls
        int totalPages = PaginationUtil.getTotalPages(allLecturers.size(), pageSize);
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
    
    // Implement ViewListener interface
    public void onDataChanged(List<LecturerDTO> data) {
        SwingUtilities.invokeLater(() -> {
            allLecturers = data;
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
