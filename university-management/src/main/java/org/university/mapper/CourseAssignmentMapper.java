package org.university.mapper;

import org.university.dto.CreateCourseAssignmentDTO;
import org.university.dto.CourseAssignmentDTO;
import org.university.entity.CourseAssignment;

public class CourseAssignmentMapper {

    public static CourseAssignmentDTO toDTO(CourseAssignment entity) {
        if (entity == null) {
            return null;
        }

        CourseAssignmentDTO dto = new CourseAssignmentDTO();
        dto.setId(entity.getId());
        dto.setLecturerId(entity.getLecturerId());
        dto.setCourseId(entity.getCourseId());
        return dto;
    }

    public static CourseAssignment toEntity(CourseAssignmentDTO dto) {
        if (dto == null) {
            return null;
        }

        CourseAssignment entity = new CourseAssignment();
        entity.setId(dto.getId());
        entity.setLecturerId(dto.getLecturerId());
        entity.setCourseId(dto.getCourseId());
        return entity;
    }

    public static CourseAssignment toEntity(CreateCourseAssignmentDTO dto) {
        if (dto == null) {
            return null;
        }

        CourseAssignment entity = new CourseAssignment();
        entity.setLecturerId(dto.getLecturerId());
        entity.setCourseId(dto.getCourseId());
        entity.setAction("ACTIVE");
        return entity;
    }
}
