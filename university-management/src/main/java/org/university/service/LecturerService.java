package org.university.service;

import org.university.dao.LecturerDAO;
import org.university.dto.CreateLecturerDTO;
import org.university.dto.LecturerDTO;
import org.university.entity.Lecturer;
import org.university.exception.AppException;
import org.university.mapper.LecturerMapper;

import java.util.ArrayList;
import java.util.List;

public class LecturerService {

    private final LecturerDAO dao = new LecturerDAO();

    public int create(CreateLecturerDTO dto) throws AppException {
        try {
            if (dto == null) {
                throw new AppException("VALIDATION", "Lecturer cannot be null");
            }
            
            if (dto.getName() == null || dto.getName().trim().isEmpty()) {
                throw new AppException("VALIDATION", "Lecturer name is required");
            }
            
            if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
                throw new AppException("VALIDATION", "Lecturer email is required");
            }
            
            if (dto.getDepartmentId() <= 0) {
                throw new AppException("VALIDATION", "Valid department ID is required");
            }
            
            // Check if lecturer email already exists
            if (dao.existsByEmail(dto.getEmail().trim())) {
                throw new AppException("VALIDATION", "Lecturer with this email already exists");
            }
            
            // Check if lecturer name already exists
            if (dao.existsByName(dto.getName().trim())) {
                throw new AppException("VALIDATION", "Lecturer with this name already exists");
            }
            
            Lecturer lecturer = LecturerMapper.toEntity(dto);
            return dao.save(lecturer);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error saving lecturer", e);
        }
    }

    public List<LecturerDTO> getAll() throws AppException {
        try {
            List<Lecturer> lecturers = dao.findAll();
            List<LecturerDTO> lecturerDTOs = new ArrayList<>();
            
            for (Lecturer lecturer : lecturers) {
                lecturerDTOs.add(LecturerMapper.toDTO(lecturer));
            }
            
            return lecturerDTOs;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error fetching lecturers", e);
        }
    }

    public void update(LecturerDTO dto) throws AppException {
        try {
            if (dto == null) {
                throw new AppException("VALIDATION", "Lecturer cannot be null");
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
                throw new AppException("VALIDATION", "Valid department ID is required");
            }


            Lecturer lecturer = LecturerMapper.toEntity(dto);

            // Get existing lecturer to preserve action
            Lecturer existing = dao.findById(lecturer.getId());
            if (existing != null) {
                lecturer.setAction(existing.getAction() != null ? existing.getAction() : "ACTIVE");
            } else {
                lecturer.setAction("ACTIVE");
            }

            dao.update(lecturer);

        } catch (Exception e) {
            throw new AppException("DATABASE", "Error updating lecturer", e);
        }
    }

    public List<LecturerDTO> searchByName(String name) throws AppException {
        try {
            List<Lecturer> lecturers = dao.searchByName(name);
            List<LecturerDTO> lecturerDTOs = new ArrayList<>();
            
            for (Lecturer lecturer : lecturers) {
                lecturerDTOs.add(LecturerMapper.toDTO(lecturer));
            }
            
            return lecturerDTOs;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error searching lecturers", e);
        }
    }

    public void delete(int id) throws AppException {
        try {
            if (id <= 0) {
                throw new AppException("VALIDATION", "Invalid lecturer ID");
            }

            Lecturer lecturer = dao.findById(id);
            if (lecturer != null) {
                lecturer.setAction("DELETE");
                dao.update(lecturer);
            }

        } catch (Exception e) {
            throw new AppException("DATABASE", "Error deleting lecturer", e);
        }
    }
}
