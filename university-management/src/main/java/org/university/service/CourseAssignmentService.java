package org.university.service;

import org.university.dao.CourseAssignmentDAO;
import org.university.dto.CreateCourseAssignmentDTO;
import org.university.dto.CourseAssignmentDTO;
import org.university.entity.CourseAssignment;
import org.university.exception.AppException;
import org.university.mapper.CourseAssignmentMapper;

import java.util.ArrayList;
import java.util.List;

public class CourseAssignmentService {

    private final CourseAssignmentDAO dao = new CourseAssignmentDAO();

    public int create(CreateCourseAssignmentDTO dto) throws AppException {
        try {
            if (dto == null) {
                throw new AppException("VALIDATION", "Course assignment cannot be null");
            }
            
            if (dto.getLecturerId() <= 0) {
                throw new AppException("VALIDATION", "Valid lecturer ID is required");
            }
            
            if (dto.getCourseId() <= 0) {
                throw new AppException("VALIDATION", "Valid course ID is required");
            }
            
            // Check if course is already assigned to this lecturer
            if (dao.existsByLecturerAndCourse(dto.getLecturerId(), dto.getCourseId())) {
                throw new AppException("VALIDATION", "This course is already assigned to this lecturer");
            }
            
            CourseAssignment assignment = CourseAssignmentMapper.toEntity(dto);
            return dao.save(assignment);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error creating course assignment", e);
        }
    }

    public List<CourseAssignmentDTO> getAll() throws AppException {
        try {
            List<CourseAssignment> assignments = dao.findAll();
            List<CourseAssignmentDTO> assignmentDTOs = new ArrayList<>();
            
            for (CourseAssignment assignment : assignments) {
                assignmentDTOs.add(CourseAssignmentMapper.toDTO(assignment));
            }
            
            return assignmentDTOs;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error fetching course assignments", e);
        }
    }

    public List<Object[]> getAllWithJoin() throws AppException {
        try {
            return dao.findAllWithJoin();
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error fetching course assignments", e);
        }
    }

    public void update(CourseAssignmentDTO dto) throws AppException {
        try {
            if (dto == null) {
                throw new AppException("VALIDATION", "Course assignment cannot be null");
            }
            
            if (dto.getId() <= 0) {
                throw new AppException("VALIDATION", "Invalid course assignment ID");
            }
            
            if (dto.getLecturerId() <= 0) {
                throw new AppException("VALIDATION", "Valid lecturer ID is required");
            }
            
            if (dto.getCourseId() <= 0) {
                throw new AppException("VALIDATION", "Valid course ID is required");
            }


            CourseAssignment assignment = CourseAssignmentMapper.toEntity(dto);

            // Get existing assignment to preserve action
            CourseAssignment existing = dao.findById(assignment.getId());
            if (existing != null) {
                assignment.setAction(existing.getAction() != null ? existing.getAction() : "ACTIVE");
            } else {
                assignment.setAction("ACTIVE");
            }

            dao.update(assignment);

        } catch (Exception e) {
            throw new AppException("DATABASE", "Error updating course assignment", e);
        }
    }

    public List<Object[]> searchByLecturerAndCourse(String lecturerName, String courseName) throws AppException {
        try {
            return dao.searchByLecturerAndCourse(lecturerName, courseName);
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error searching course assignments", e);
        }
    }

    public void delete(int id) throws AppException {
        try {
            if (id <= 0) {
                throw new AppException("VALIDATION", "Invalid course assignment ID");
            }

            CourseAssignment assignment = dao.findById(id);
            if (assignment != null) {
                assignment.setAction("DELETE");
                dao.update(assignment);
            }

        } catch (Exception e) {
            throw new AppException("DATABASE", "Error deleting course assignment", e);
        }
    }
}
