package org.university.mapper;

import org.university.dto.StudentDTO;
import org.university.entity.Student;

public class StudentMapper {

    public static StudentDTO toDTO(Student s) {
        StudentDTO dto = new StudentDTO();
        dto.setId(s.getId());
        dto.setName(s.getName());
        dto.setEmail(s.getEmail());
        dto.setDepartmentId(s.getDepartmentId());
        return dto;
    }

    public static Student toEntity(StudentDTO dto) {
        Student s = new Student();
        s.setId(dto.getId());
        s.setName(dto.getName());
        s.setEmail(dto.getEmail());
        s.setDepartmentId(dto.getDepartmentId());
        return s;
    }

    public static StudentDTO toDTOWithDepartment(Student s, String departmentName) {
        StudentDTO dto = new StudentDTO();
        dto.setId(s.getId());
        dto.setName(s.getName());
        dto.setEmail(s.getEmail());
        dto.setDepartmentName(departmentName);
        return dto;
    }
}
