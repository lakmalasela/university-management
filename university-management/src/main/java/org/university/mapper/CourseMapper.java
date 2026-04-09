package org.university.mapper;

import org.university.dto.CourseDTO;
import org.university.entity.Course;

public class CourseMapper {

    public static CourseDTO toDTO(Course c) {
        CourseDTO dto = new CourseDTO();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setCredits(c.getCredits());
        dto.setDepartmentId(c.getDepartmentId());
        return dto;
    }

    public static Course toEntity(CourseDTO dto) {
        Course c = new Course();
        c.setId(dto.getId());
        c.setName(dto.getName());
        c.setCredits(dto.getCredits());
        c.setDepartmentId(dto.getDepartmentId());
        return c;
    }

    public static CourseDTO toDTOWithDepartment(Course c, String departmentName) {
        CourseDTO dto = new CourseDTO();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setCredits(c.getCredits());
        dto.setDepartmentId(c.getDepartmentId());
        dto.setDepartmentName(departmentName);
        return dto;
    }
}
