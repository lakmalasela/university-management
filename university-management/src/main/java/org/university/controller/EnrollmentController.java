package org.university.controller;

import org.university.dto.CreateEnrollmentDTO;
import org.university.dto.EnrollmentDTO;
import org.university.service.EnrollmentService;
import org.university.exception.AppException;

import java.util.List;


public class EnrollmentController extends AbstractController<EnrollmentDTO> {
    
    private final EnrollmentService enrollmentService;
    
    public EnrollmentController() {
        this.enrollmentService = new EnrollmentService();
    }
    

     // Create a new enrollment

    public void createEnrollment(CreateEnrollmentDTO dto) {
        try {
            validateCreateDTO(dto);
            enrollmentService.create(dto);
            notifySuccess("Enrollment created successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error creating enrollment: " + e.getMessage());
        }
    }
    

     // Update an existing enrollment

    public void updateEnrollment(EnrollmentDTO dto) {
        try {
            validateUpdateDTO(dto);
            enrollmentService.update(dto);
            notifySuccess("Enrollment updated successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error updating enrollment: " + e.getMessage());
        }
    }
    

     // Delete an enrollment (soft delete)

    public void deleteEnrollment(int enrollmentId) {
        try {
            if (enrollmentId <= 0) {
                throw new AppException("VALIDATION", "Invalid enrollment ID");
            }
            enrollmentService.delete(enrollmentId);
            notifySuccess("Enrollment deleted successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error deleting enrollment: " + e.getMessage());
        }
    }
    

    //Get all enrollments

    public List<EnrollmentDTO> getAllEnrollments() {
        try {
            return enrollmentService.getAll();
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error fetching enrollments: " + e.getMessage());
            return List.of();
        }
    }
    

    // Get enrollments with joined data (student names, course names)

    public List<Object[]> getAllEnrollmentsWithJoin() {
        try {
            return enrollmentService.getAllWithJoin();
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error fetching enrollment data: " + e.getMessage());
            return List.of();
        }
    }
    

     // Get enrollment by ID

    public EnrollmentDTO getEnrollmentById(int id) {
        try {
            List<EnrollmentDTO> enrollments = getAllEnrollments();
            return enrollments.stream()
                    .filter(e -> e.getId() == id)
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            notifyError("Error finding enrollment: " + e.getMessage());
            return null;
        }
    }
    
    // Search enrollments by student name and/or course name
    public List<Object[]> searchEnrollmentsByStudentAndCourse(String studentName, String courseName) {
        try {
            if ((studentName == null || studentName.trim().isEmpty()) && 
                (courseName == null || courseName.trim().isEmpty())) {
                return getAllEnrollmentsWithJoin();
            }
            return enrollmentService.searchByStudentAndCourse(studentName, courseName);
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error searching enrollments: " + e.getMessage());
            return List.of();
        }
    }
    
    @Override
    protected List<EnrollmentDTO> getAllData() {
        return getAllEnrollments();
    }
    
    private void validateCreateDTO(CreateEnrollmentDTO dto) throws AppException {
        if (dto == null) {
            throw new AppException("VALIDATION", "Enrollment data cannot be null");
        }
        if (dto.getStudentId() <= 0) {
            throw new AppException("VALIDATION", "Valid student is required");
        }
        if (dto.getCourseId() <= 0) {
            throw new AppException("VALIDATION", "Valid course is required");
        }
    }
    
    private void validateUpdateDTO(EnrollmentDTO dto) throws AppException {
        if (dto == null) {
            throw new AppException("VALIDATION", "Enrollment data cannot be null");
        }
        if (dto.getId() <= 0) {
            throw new AppException("VALIDATION", "Invalid enrollment ID");
        }
        if (dto.getStudentId() <= 0) {
            throw new AppException("VALIDATION", "Valid student is required");
        }
        if (dto.getCourseId() <= 0) {
            throw new AppException("VALIDATION", "Valid course is required");
        }
    }
}
