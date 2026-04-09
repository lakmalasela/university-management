package org.university.controller;

import org.university.dto.CreateLecturerDTO;
import org.university.dto.LecturerDTO;
import org.university.service.LecturerService;
import org.university.exception.AppException;

import java.util.List;


public class LecturerController extends AbstractController<LecturerDTO> {
    
    private final LecturerService lecturerService;
    
    public LecturerController() {
        this.lecturerService = new LecturerService();
    }
    

    // Create a new lecturer

    public void createLecturer(CreateLecturerDTO dto) {
        try {
            validateCreateDTO(dto);
            lecturerService.create(dto);
            notifySuccess("Lecturer created successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error creating lecturer: " + e.getMessage());
        }
    }
    

     // Update an existing lecturer

    public void updateLecturer(LecturerDTO dto) {
        try {
            validateUpdateDTO(dto);
            lecturerService.update(dto);
            notifySuccess("Lecturer updated successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error updating lecturer: " + e.getMessage());
        }
    }
    

     // Delete a lecturer (soft delete)

    public void deleteLecturer(int lecturerId) {
        try {
            if (lecturerId <= 0) {
                throw new AppException("VALIDATION", "Invalid lecturer ID");
            }
            lecturerService.delete(lecturerId);
            notifySuccess("Lecturer deleted successfully!");
            notifyViews();
        } catch (AppException e) {
            notifyError(e.getMessage());
        } catch (Exception e) {
            notifyError("Error deleting lecturer: " + e.getMessage());
        }
    }
    

     //Get all lecturers

    public List<LecturerDTO> getAllLecturers() {
        try {
            return lecturerService.getAll();
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error fetching lecturers: " + e.getMessage());
            return List.of();
        }
    }
    

    // Get lecturer by ID

    public LecturerDTO getLecturerById(int id) {
        try {
            List<LecturerDTO> lecturers = getAllLecturers();
            return lecturers.stream()
                    .filter(l -> l.getId() == id)
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            notifyError("Error finding lecturer: " + e.getMessage());
            return null;
        }
    }
    
    // Search lecturers by name
    public List<LecturerDTO> searchLecturersByName(String name) {
        try {
            if (name == null || name.trim().isEmpty()) {
                return getAllLecturers();
            }
            return lecturerService.searchByName(name.trim());
        } catch (AppException e) {
            notifyError(e.getMessage());
            return List.of();
        } catch (Exception e) {
            notifyError("Error searching lecturers: " + e.getMessage());
            return List.of();
        }
    }
    
    @Override
    protected List<LecturerDTO> getAllData() {
        return getAllLecturers();
    }
    
    private void validateCreateDTO(CreateLecturerDTO dto) throws AppException {
        if (dto == null) {
            throw new AppException("VALIDATION", "Lecturer data cannot be null");
        }
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new AppException("VALIDATION", "Lecturer name is required");
        }
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            throw new AppException("VALIDATION", "Lecturer email is required");
        }
        if (dto.getDepartmentId() <= 0) {
            throw new AppException("VALIDATION", "Valid department is required");
        }
    }
    
    private void validateUpdateDTO(LecturerDTO dto) throws AppException {
        if (dto == null) {
            throw new AppException("VALIDATION", "Lecturer data cannot be null");
        }
        if (dto.getId() <= 0) {
            throw new AppException("VALIDATION", "Invalid lecturer ID");
        }
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new AppException("VALIDATION", "Lecturer name is required");
        }
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
            throw new AppException("VALIDATION", "Lecturer email is required");
        }
        if (dto.getDepartmentId() <= 0) {
            throw new AppException("VALIDATION", "Valid department is required");
        }
    }
}
