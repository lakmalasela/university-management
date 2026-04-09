package org.university.service;

import org.university.dao.StudentDAO;
import org.university.dto.CreateStudentDTO;
import org.university.dto.StudentDTO;
import org.university.entity.Student;
import org.university.exception.AppException;
import org.university.mapper.StudentMapper;

import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class StudentService {

    private final StudentDAO dao = new StudentDAO();

    public int create(CreateStudentDTO dto) throws AppException {
        try {
            if (dto == null) {
                throw new AppException("VALIDATION", "Student cannot be null");
            }

            if (dto.getName() == null || dto.getName().trim().isEmpty()) {
                throw new AppException("VALIDATION", "Name is required");
            }

            if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
                throw new AppException("VALIDATION", "Email is required");
            }

            // Check if student email already exists
            if (dao.existsByEmail(dto.getEmail().trim())) {
                throw new AppException("VALIDATION", "Student with this email already exists");
            }

            // Check if student name already exists
            if (dao.existsByName(dto.getName().trim())) {
                throw new AppException("VALIDATION", "Student with this name already exists");
            }

            Student student = new Student();
            student.setName(dto.getName());
            student.setEmail(dto.getEmail());
            student.setDepartmentId(dto.getDepartmentId());
            student.setAction("ACTIVE");

            return dao.saveStudent(student);

        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error saving student", e);
        }
    }


    public List<StudentDTO> getAll() throws AppException {
        try {
            List<Student> students = dao.findAll();
            List<StudentDTO> studentDTOs = new ArrayList<>();
            
            for (Student student : students) {
                studentDTOs.add(StudentMapper.toDTO(student));
            }
            
            return studentDTOs;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error fetching students", e);
        }
    }

    public void update(StudentDTO dto) throws AppException {
        try {
            if (dto.getId() <= 0) {
                throw new AppException("VALIDATION", "Invalid student ID");
            }

            if (dto.getName() == null || dto.getName().trim().isEmpty()) {
                throw new AppException("VALIDATION", "Name is required");
            }

            if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()) {
                throw new AppException("VALIDATION", "Email is required");
            }


            Student student = StudentMapper.toEntity(dto);

            // Get existing student to preserve action
            Student existing = dao.findById(student.getId());
            if (existing != null) {
                student.setAction(existing.getAction() != null ? existing.getAction() : "ACTIVE");
                
                // student.setDepartmentId(existing.getDepartmentId());
            } else {
                student.setAction("ACTIVE");
            }

            dao.updateStudent(student);

        } catch (Exception e) {
            throw new AppException("DATABASE", "Error updating student", e);
        }
    }

    public List<StudentDTO> searchByName(String name) throws AppException {
        try {
            List<Student> students = dao.searchByName(name);
            List<StudentDTO> studentDTOs = new ArrayList<>();
            
            for (Student student : students) {
                studentDTOs.add(StudentMapper.toDTO(student));
            }
            
            return studentDTOs;
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error searching students", e);
        }
    }

    public void delete(int id) throws AppException {
        try {
            if (id <= 0) {
                throw new AppException("VALIDATION", "Invalid student ID");
            }

            Student student = dao.findById(id);
            if (student != null) {
                student.setAction("DELETE");
                dao.updateStudent(student);
            }

        } catch (Exception e) {
            throw new AppException("DATABASE", "Error deleting student", e);
        }
    }
}
