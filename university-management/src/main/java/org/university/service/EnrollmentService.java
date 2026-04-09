package org.university.service;

import org.university.dao.EnrollmentDAO;
import org.university.dto.CreateEnrollmentDTO;
import org.university.dto.EnrollmentDTO;
import org.university.entity.Enrollment;
import org.university.exception.AppException;
import org.university.mapper.EnrollmentMapper;

import java.util.ArrayList;
import java.util.List;

public class EnrollmentService {
    private final EnrollmentDAO dao = new EnrollmentDAO();

    public int create(CreateEnrollmentDTO dto) throws AppException {
        try {
            if (dto == null) {
                throw new AppException("VALIDATION", "Enrollment cannot be null");
            }
            
            if (dto.getStudentId() <= 0) {
                throw new AppException("VALIDATION", "Invalid student ID");
            }
            
            if (dto.getCourseId() <= 0) {
                throw new AppException("VALIDATION", "Invalid course ID");
            }
            
            if (dto.getGrade() == null || dto.getGrade().trim().isEmpty()) {
                throw new AppException("VALIDATION", "Grade cannot be null or empty");
            }
            
            // Check if student is already enrolled in this course
            if (dao.existsByStudentAndCourse(dto.getStudentId(), dto.getCourseId())) {
                throw new AppException("VALIDATION", "Student is already enrolled in this course");
            }
            
            Enrollment enrollment = EnrollmentMapper.toEntity(dto);
            return dao.save(enrollment);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error creating enrollment", e);
        }
    }

    public List<EnrollmentDTO> getAll() throws AppException {
        try {
            List<Enrollment> enrollments = dao.findAll();
            List<EnrollmentDTO> enrollmentDTOs = new ArrayList<>();
            
            for (Enrollment enrollment : enrollments) {
                EnrollmentDTO dto = EnrollmentMapper.toDTO(enrollment);
                enrollmentDTOs.add(dto);
            }
            
            return enrollmentDTOs;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error fetching enrollments", e);
        }
    }

    public List<Object[]> getAllWithJoin() throws AppException {
        try {
            return dao.getAllWithJoin();
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error fetching enrollments", e);
        }
    }

    public void update(EnrollmentDTO dto) throws AppException {
        try {
            if (dto.getId() <= 0) {
                throw new AppException("VALIDATION", "Invalid enrollment ID");
            }

            if (dto.getStudentId() <= 0) {
                throw new AppException("VALIDATION", "Invalid student ID");
            }

            if (dto.getCourseId() <= 0) {
                throw new AppException("VALIDATION", "Invalid course ID");
            }

            if (dto.getGrade() == null || dto.getGrade().trim().isEmpty()) {
                throw new AppException("VALIDATION", "Grade is required");
            }


            Enrollment enrollment = EnrollmentMapper.toEntity(dto);

            // Get existing enrollment to preserve action
            Enrollment existing = dao.findById(enrollment.getId());
            if (existing != null) {
                enrollment.setAction(existing.getAction() != null ? existing.getAction() : "ACTIVE");
            } else {
                enrollment.setAction("ACTIVE");
            }

            dao.update(enrollment);

        } catch (Exception e) {
            throw new AppException("DATABASE", "Error updating enrollment", e);
        }
    }

    public List<Object[]> searchByStudentAndCourse(String studentName, String courseName) throws AppException {
        try {
            return dao.searchByStudentAndCourse(studentName, courseName);
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error searching enrollments", e);
        }
    }

    public void delete(int id) throws AppException {
        try {
            if (id <= 0) {
                throw new AppException("VALIDATION", "Invalid enrollment ID");
            }

            Enrollment enrollment = dao.findById(id);
            if (enrollment != null) {
                enrollment.setAction("DELETE");
                dao.update(enrollment);
            }

        } catch (Exception e) {
            throw new AppException("DATABASE", "Error deleting enrollment", e);
        }
    }
}
