package org.university.controller;

import org.university.dto.CourseDTO;
import org.university.service.CourseService;
import org.university.exception.AppException;

import java.util.List;


public class CourseController extends AbstractController<CourseDTO> {
    
    private final CourseService courseService;
    
    public CourseController() {
        this.courseService = new CourseService();
    }
    

      // Create a new course

    public void createCourse(CourseDTO dto) {
        try {
            validateCourseDTO(dto);
            courseService.create(dto);
            notifySuccess("Course created successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error creating course: " + e.getMessage());
        }
    }
    

     // Update an existing course

    public void updateCourse(CourseDTO dto) {
        try {
            validateCourseDTO(dto);
            if (dto.getId() <= 0) {
                throw new AppException("VALIDATION", "Invalid course ID");
            }
            courseService.update(dto);
            notifySuccess("Course updated successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error updating course: " + e.getMessage());
        }
    }
    

      // Delete a course (soft delete)

    public void deleteCourse(int courseId) {
        try {
            if (courseId <= 0) {
                throw new AppException("VALIDATION", "Invalid course ID");
            }
            courseService.delete(courseId);
            notifySuccess("Course deleted successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error deleting course: " + e.getMessage());
        }
    }
    

    // Get all courses

    public List<CourseDTO> getAllCourses() {
        try {
            return courseService.getAll();
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error fetching courses: " + e.getMessage());
            return List.of();
        }
    }
    

    // Get course by ID

    public CourseDTO getCourseById(int id) {
        try {
            List<CourseDTO> courses = getAllCourses();
            return courses.stream()
                    .filter(c -> c.getId() == id)
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            notifyError("Error finding course: " + e.getMessage());
            return null;
        }
    }
    
    // Search courses by name
    public List<CourseDTO> searchCoursesByName(String name) {
        try {
            if (name == null || name.trim().isEmpty()) {
                return getAllCourses();
            }
            return courseService.searchByName(name.trim());
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error searching courses: " + e.getMessage());
            return List.of();
        }
    }
    
    @Override
    protected List<CourseDTO> getAllData() {
        return getAllCourses();
    }
    
    private void validateCourseDTO(CourseDTO dto) throws AppException {
        if (dto == null) {
            throw new AppException("VALIDATION", "Course data cannot be null");
        }
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new AppException("VALIDATION", "Course name is required");
        }
        if (dto.getCredits() <= 0) {
            throw new AppException("VALIDATION", "Credits must be greater than 0");
        }
        if (dto.getDepartmentId() <= 0) {
            throw new AppException("VALIDATION", "Valid department is required");
        }
    }
}
