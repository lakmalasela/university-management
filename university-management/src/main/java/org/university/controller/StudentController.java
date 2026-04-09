package org.university.controller;

import org.university.dto.CreateStudentDTO;
import org.university.dto.StudentDTO;
import org.university.service.StudentService;
import org.university.exception.AppException;

import java.util.List;


public class StudentController extends AbstractController<StudentDTO> {
    
    private final StudentService studentService;
    
    public StudentController() {
        this.studentService = new StudentService();
    }
    

     // Create a new student

    public void createStudent(CreateStudentDTO dto) {
        try {
            validateCreateDTO(dto);
            studentService.create(dto);
            notifySuccess("Student created successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error creating student: " + e.getMessage());
        }
    }
    

    //Update an existing student

    public void updateStudent(StudentDTO dto) {
        try {
            validateUpdateDTO(dto);
            studentService.update(dto);
            notifySuccess("Student updated successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error updating student: " + e.getMessage());
        }
    }
    

    // Delete a student (soft delete)

    public void deleteStudent(int studentId) {
        try {
            if (studentId <= 0) {
                throw new AppException("VALIDATION", "Invalid student ID");
            }
            studentService.delete(studentId);
            notifySuccess("Student deleted successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error deleting student: " + e.getMessage());
        }
    }
    

     //Get all students

    public List<StudentDTO> getAllStudents() {
        try {
            return studentService.getAll();
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error fetching students: " + e.getMessage());
            return List.of();
        }
    }
    

    // Get student by ID

    public StudentDTO getStudentById(int id) {
        try {
            List<StudentDTO> students = getAllStudents();
            return students.stream()
                    .filter(s -> s.getId() == id)
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            notifyError("Error finding student: " + e.getMessage());
            return null;
        }
    }
    
    // Search students by name
    public List<StudentDTO> searchStudentsByName(String name) {
        try {
            if (name == null || name.trim().isEmpty()) {
                return getAllStudents();
            }
            return studentService.searchByName(name.trim());
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error searching students: " + e.getMessage());
            return List.of();
        }
    }
    
    @Override
    protected List<StudentDTO> getAllData() {
        return getAllStudents();
    }
    
    private void validateCreateDTO(CreateStudentDTO dto) throws AppException {
        if (dto == null) {
            throw new AppException("VALIDATION", "Student data cannot be null");
        }
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new AppException("VALIDATION", "Student name is required");
        }
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            throw new AppException("VALIDATION", "Student email is required");
        }
        if (dto.getDepartmentId() <= 0) {
            throw new AppException("VALIDATION", "Valid department is required");
        }
    }
    
    private void validateUpdateDTO(StudentDTO dto) throws AppException {
        if (dto == null) {
            throw new AppException("VALIDATION", "Student data cannot be null");
        }
        if (dto.getId() <= 0) {
            throw new AppException("VALIDATION", "Invalid student ID");
        }
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new AppException("VALIDATION", "Student name is required");
        }
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            throw new AppException("VALIDATION", "Student email is required");
        }
        if (dto.getDepartmentId() <= 0) {
            throw new AppException("VALIDATION", "Valid department is required");
        }
    }
}
