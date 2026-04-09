package org.university.ui;

import org.university.controller.CourseAssignmentController;
import org.university.dto.CourseDTO;
import org.university.dto.CreateCourseAssignmentDTO;
import org.university.dto.CourseAssignmentDTO;
import org.university.dto.LecturerDTO;
import org.university.entity.Course;
import org.university.entity.CourseAssignment;
import org.university.entity.Lecturer;
import org.university.exception.AppException;
import org.university.mapper.CourseAssignmentMapper;
import org.university.mapper.CourseMapper;
import org.university.mapper.LecturerMapper;
import org.university.service.CourseService;
import org.university.service.LecturerService;
import org.university.util.PaginationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class CourseAssignmentPanel extends JPanel implements CourseAssignmentController.ViewListener<CourseAssignmentDTO> {

    private JComboBox<Lecturer> lecturerBox = new JComboBox<>();
    private JComboBox<Course> courseBox = new JComboBox<>();
    private JTextField lecturerSearchField = new JTextField(15);
    private JTextField courseSearchField = new JTextField(15);
    private JPanel paginationPanel;

    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"#","Lecturer","Course"},0);

    private CourseAssignmentController assignmentController;
    private LecturerService lecturerService = new LecturerService();
    private CourseService courseService = new CourseService();
    
    // Pagination
    private int currentPage = 1;
    private int pageSize = PaginationUtil.DEFAULT_PAGE_SIZE;
    private List<Object[]> allAssignments = new ArrayList<>();

    public CourseAssignmentPanel() {
        this.assignmentController = new CourseAssignmentController();
        setLayout(new BorderLayout());
        

        assignmentController.addViewListener(this);

        JPanel form = new JPanel();
        form.add(new JLabel("Lecturer"));
        form.add(lecturerBox);
        form.add(new JLabel("Course"));
        form.add(courseBox);

        JButton add = new JButton("Assign");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");

        form.add(add);
        form.add(update);
        form.add(delete);
        form.add(clear);

        add(form, BorderLayout.NORTH);

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Lecturer Name:"));
        searchPanel.add(lecturerSearchField);
        searchPanel.add(new JLabel("Course Name:"));
        searchPanel.add(courseSearchField);
        JButton searchBtn = new JButton("Search");
        JButton clearSearchBtn = new JButton("Clear Search");
        searchPanel.add(searchBtn);
        searchPanel.add(clearSearchBtn);

        // Table
        JTable table = new JTable(model);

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

        // Add table selection listener to populate form fields
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int selectedRow = table.getSelectedRow();

                try {
                    // Get current page data to find correct assignment
                    List<Object[]> pageData = PaginationUtil.getPage(allAssignments, currentPage, pageSize);

                    if (selectedRow < pageData.size()) {
                        Object[] selectedAssignmentData = pageData.get(selectedRow);
                        int assignmentId = (int) selectedAssignmentData[0];

                        // Get assignment details from controller
                        List<CourseAssignmentDTO> assignments = assignmentController.getAllAssignments();
                        for (CourseAssignmentDTO dto : assignments) {
                            if (dto.getId() == assignmentId) {
                                // Set lecturer selection
                                for (int i = 0; i < lecturerBox.getItemCount(); i++) {
                                    Lecturer lecturer = lecturerBox.getItemAt(i);
                                    if (lecturer.getId() == dto.getLecturerId()) {
                                        lecturerBox.setSelectedIndex(i);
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
                                break;
                            }
                        }
                    }
                } catch (Exception ex) {
                    // Handle error
                }
            }
        });

        add.addActionListener(e -> {
            try {
                Lecturer selectedLecturer = (Lecturer) lecturerBox.getSelectedItem();
                Course selectedCourse = (Course) courseBox.getSelectedItem();

                if (selectedLecturer == null || selectedLecturer.getId() <= 0) {
                    throw new Exception("Please select a lecturer");
                }
                if (selectedCourse == null || selectedCourse.getId() <= 0) {
                    throw new Exception("Please select a course");
                }

                // Show confirmation dialog
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to create this course assignment?\n\n" +
                                "Lecturer: " + selectedLecturer.getName() + "\n" +
                                "Course: " + selectedCourse.getName(),
                        "Confirm Add Course Assignment", JOptionPane.YES_NO_OPTION);

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                CreateCourseAssignmentDTO dto = new CreateCourseAssignmentDTO();
                dto.setLecturerId(selectedLecturer.getId());
                dto.setCourseId(selectedCourse.getId());

                assignmentController.createAssignment(dto);

            } catch (AppException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error creating assignment: " + ex.getMessage());
            }
        });

        update.addActionListener(e -> {
            try {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    throw new Exception("Please select an assignment to update");
                }

                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to update this assignment?",
                        "Confirm Update", JOptionPane.YES_NO_OPTION);

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                Lecturer l = (Lecturer) lecturerBox.getSelectedItem();
                Course c = (Course) courseBox.getSelectedItem();

                if (l == null || l.getId() <= 0) {
                    throw new Exception("Please select a lecturer");
                }
                if (c == null || c.getId() <= 0) {
                    throw new Exception("Please select a course");
                }

                int assignmentId = (int) model.getValueAt(selectedRow, 0);
                CourseAssignmentDTO dto = new CourseAssignmentDTO();
                dto.setId(assignmentId);
                dto.setLecturerId(l.getId());
                dto.setCourseId(c.getId());

                assignmentController.updateAssignment(dto);

            } catch (AppException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error updating assignment: " + ex.getMessage());
            }
        });

        delete.addActionListener(e -> {
            try {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    throw new Exception("Please select an assignment to delete");
                }

                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete this assignment?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);

                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }

                int assignmentId = (int) model.getValueAt(selectedRow, 0);
                assignmentController.deleteAssignment(assignmentId);

            } catch (AppException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting assignment: " + ex.getMessage());
            }
        });

        clear.addActionListener(e -> {
            lecturerBox.setSelectedIndex(0);
            courseBox.setSelectedIndex(0);
        });

        // Search button action listener
        searchBtn.addActionListener(e -> {
            performSearch();
        });

        // Clear search button action listener
        clearSearchBtn.addActionListener(e -> {
            lecturerSearchField.setText("");
            courseSearchField.setText("");
            performSearch(); // This will load all assignments since search fields are empty
        });

        // Add Enter key support for search fields
        lecturerSearchField.addActionListener(e -> {
            performSearch();
        });
        
        courseSearchField.addActionListener(e -> {
            performSearch();
        });
    }

    private void loadCombo() {
        try {
            for (LecturerDTO dto : lecturerService.getAll()) {
                lecturerBox.addItem(LecturerMapper.toEntity(dto));
            }

            for (CourseDTO dto : courseService.getAll()) {
                courseBox.addItem(CourseMapper.toEntity(dto));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    public void refreshCombo() {
        try {
            // Clear existing items
            lecturerBox.removeAllItems();
            courseBox.removeAllItems();

            // Reload from database
            for (LecturerDTO dto : lecturerService.getAll()) {
                lecturerBox.addItem(LecturerMapper.toEntity(dto));
            }

            for (CourseDTO dto : courseService.getAll()) {
                courseBox.addItem(CourseMapper.toEntity(dto));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error refreshing data: " + e.getMessage());
        }
    }

    private void loadTable() {
        try {
            // Get all assignments through controller
            allAssignments = assignmentController.getAllAssignmentsWithJoin();
            
            // Update pagination
            updatePagination();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    private void performSearch() {
        try {
            String lecturerName = lecturerSearchField.getText().trim();
            String courseName = courseSearchField.getText().trim();
            
            if (lecturerName.isEmpty() && courseName.isEmpty()) {
                allAssignments = assignmentController.getAllAssignmentsWithJoin();
            } else {
                allAssignments = assignmentController.searchAssignmentsByLecturerAndCourse(lecturerName, courseName);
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
    List<Object[]> pageData = PaginationUtil.getPage(allAssignments, currentPage, pageSize);
    
    int sequentialId = (currentPage - 1) * pageSize + 1;
    for (Object[] row : pageData) {
        Object[] tableRow = new Object[]{
            sequentialId++,  
            row[1],  // Lecturer name
            row[2]   // Course name
        };
        model.addRow(tableRow);
    }
    
    // Update pagination controls
    int totalPages = PaginationUtil.getTotalPages(allAssignments.size(), pageSize);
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


public void onDataChanged(List<CourseAssignmentDTO> data) {
    SwingUtilities.invokeLater(() -> {
        // Convert to Object[] format for table
        allAssignments = assignmentController.getAllAssignmentsWithJoin();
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
