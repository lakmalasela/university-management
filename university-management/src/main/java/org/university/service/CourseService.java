package org.university.service;

import org.university.dao.CourseDAO;
import org.university.dto.CourseDTO;
import org.university.entity.Course;
import org.university.exception.AppException;
import org.university.mapper.CourseMapper;

import java.util.List;
import java.util.ArrayList;

public class CourseService {
    private final CourseDAO dao = new CourseDAO();

    public int create(CourseDTO dto) throws AppException {
        try {
            if (dto == null) {
                throw new AppException("VALIDATION", "Course cannot be null");
            }
            
            if (dto.getName() == null || dto.getName().trim().isEmpty()) {
                throw new AppException("VALIDATION", "Course name required");
            }
            
            if (dto.getCredits() <= 0) {
                throw new AppException("VALIDATION", "Credits must be greater than 0");
            }
            
            // Check if course name already exists
            if (dao.existsByName(dto.getName().trim())) {
                throw new AppException("VALIDATION", "Course with this name already exists");
            }
            
            Course course = CourseMapper.toEntity(dto);
            course.setAction("ACTIVE");
            
            return dao.save(course);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error saving course", e);
        }
    }

    public List<CourseDTO> getAll() throws AppException {
        try {
            List<Course> courses = dao.findAll();
            
            List<CourseDTO> courseDTOs = new ArrayList<>();
            
            for (Course course : courses) {
              
                courseDTOs.add(CourseMapper.toDTO(course));
            }
            
    
            return courseDTOs;
        } catch (Exception e) {
          
            e.printStackTrace();
            throw new AppException("DATABASE", "Error fetching courses", e);
        }
    }

    public void update(CourseDTO dto) throws AppException {
        try {
            if (dto.getId() <= 0) {
                throw new AppException("VALIDATION", "Invalid course ID");
            }

            if (dto.getName() == null || dto.getName().trim().isEmpty()) {
                throw new AppException("VALIDATION", "Course name is required");
            }

            if (dto.getCredits() <= 0) {
                throw new AppException("VALIDATION", "Credits must be greater than 0");
            }


            Course course = CourseMapper.toEntity(dto);

            // Get existing course to preserve action
            Course existing = dao.findById(course.getId());
            if (existing != null) {
                course.setAction(existing.getAction() != null ? existing.getAction() : "ACTIVE");
            } else {
                course.setAction("ACTIVE");
            }

            dao.update(course);

        } catch (Exception e) {
            throw new AppException("DATABASE", "Error updating course", e);
        }
    }

    public List<CourseDTO> searchByName(String name) throws AppException {
        try {
            List<Course> courses = dao.searchByName(name);
            List<CourseDTO> courseDTOs = new ArrayList<>();
            
            for (Course course : courses) {
                courseDTOs.add(CourseMapper.toDTO(course));
            }
            
            return courseDTOs;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error searching courses", e);
        }
    }

    public void delete(int id) throws AppException {
        try {
            if (id <= 0) {
                throw new AppException("VALIDATION", "Invalid course ID");
            }

            Course course = dao.findById(id);
            if (course != null) {
                course.setAction("DELETE");
                dao.update(course);
            }

        } catch (Exception e) {
            throw new AppException("DATABASE", "Error deleting course", e);
        }
    }
}
