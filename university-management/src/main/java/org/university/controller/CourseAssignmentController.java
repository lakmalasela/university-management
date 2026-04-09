package org.university.controller;

import org.university.dto.CreateCourseAssignmentDTO;
import org.university.dto.CourseAssignmentDTO;
import org.university.service.CourseAssignmentService;
import org.university.exception.AppException;

import java.util.List;


public class CourseAssignmentController extends AbstractController<CourseAssignmentDTO> {
    
    private final CourseAssignmentService assignmentService;
    
    public CourseAssignmentController() {
        this.assignmentService = new CourseAssignmentService();
    }
    

    // Create a new course assignment

    public void createAssignment(CreateCourseAssignmentDTO dto) {
        try {
            validateCreateDTO(dto);
            assignmentService.create(dto);
            notifySuccess("Course assignment created successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error creating course assignment: " + e.getMessage());
        }
    }
    

     //Update an existing course assignment

    public void updateAssignment(CourseAssignmentDTO dto) {
        try {
            validateUpdateDTO(dto);
            assignmentService.update(dto);
            notifySuccess("Course assignment updated successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error updating course assignment: " + e.getMessage());
        }
    }
    

      //Delete a course assignment (soft delete)

    public void deleteAssignment(int assignmentId) {
        try {
            if (assignmentId <= 0) {
                throw new AppException("VALIDATION", "Invalid assignment ID");
            }
            assignmentService.delete(assignmentId);
            notifySuccess("Course assignment deleted successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error deleting course assignment: " + e.getMessage());
        }
    }
    

      //Get all course assignments

    public List<CourseAssignmentDTO> getAllAssignments() {
        try {
            return assignmentService.getAll();
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error fetching course assignments: " + e.getMessage());
            return List.of();
        }
    }
    

     // Get assignments with joined data (lecturer names, course names)

    public List<Object[]> getAllAssignmentsWithJoin() {
        try {
            return assignmentService.getAllWithJoin();
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error fetching assignment data: " + e.getMessage());
            return List.of();
        }
    }
    

   // Get assignment by ID

    public CourseAssignmentDTO getAssignmentById(int id) {
        try {
            List<CourseAssignmentDTO> assignments = getAllAssignments();
            return assignments.stream()
                    .filter(a -> a.getId() == id)
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            notifyError("Error finding assignment: " + e.getMessage());
            return null;
        }
    }
    
    // Search assignments by lecturer name and/or course name
    public List<Object[]> searchAssignmentsByLecturerAndCourse(String lecturerName, String courseName) {
        try {
            if ((lecturerName == null || lecturerName.trim().isEmpty()) && 
                (courseName == null || courseName.trim().isEmpty())) {
                return getAllAssignmentsWithJoin();
            }
            return assignmentService.searchByLecturerAndCourse(lecturerName, courseName);
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error searching course assignments: " + e.getMessage());
            return List.of();
        }
    }
    
    @Override
    protected List<CourseAssignmentDTO> getAllData() {
        return getAllAssignments();
    }
    
    private void validateCreateDTO(CreateCourseAssignmentDTO dto) throws AppException {
        if (dto == null) {
            throw new AppException("VALIDATION", "Assignment data cannot be null");
        }
        if (dto.getLecturerId() <= 0) {
            throw new AppException("VALIDATION", "Valid lecturer is required");
        }
        if (dto.getCourseId() <= 0) {
            throw new AppException("VALIDATION", "Valid course is required");
        }
    }
    
    private void validateUpdateDTO(CourseAssignmentDTO dto) throws AppException {
        if (dto == null) {
            throw new AppException("VALIDATION", "Assignment data cannot be null");
        }
        if (dto.getId() <= 0) {
            throw new AppException("VALIDATION", "Invalid assignment ID");
        }
        if (dto.getLecturerId() <= 0) {
            throw new AppException("VALIDATION", "Valid lecturer is required");
        }
        if (dto.getCourseId() <= 0) {
            throw new AppException("VALIDATION", "Valid course is required");
        }
    }
}
