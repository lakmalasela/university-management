package org.university.mapper;

import org.university.dto.CreateEnrollmentDTO;
import org.university.dto.EnrollmentDTO;
import org.university.entity.Enrollment;

public class EnrollmentMapper {

    public static EnrollmentDTO toDTO(Enrollment entity) {
        if (entity == null) {
            return null;
        }

        EnrollmentDTO dto = new EnrollmentDTO();
        dto.setId(entity.getId());
        dto.setStudentId(entity.getStudentId());
        dto.setCourseId(entity.getCourseId());
        dto.setGrade(entity.getGrade());
        return dto;
    }

    public static Enrollment toEntity(EnrollmentDTO dto) {
        if (dto == null) {
            return null;
        }

        Enrollment entity = new Enrollment();
        entity.setId(dto.getId());
        entity.setStudentId(dto.getStudentId());
        entity.setCourseId(dto.getCourseId());
        entity.setGrade(dto.getGrade());
        return entity;
    }

    public static Enrollment toEntity(CreateEnrollmentDTO dto) {
        if (dto == null) {
            return null;
        }

        Enrollment entity = new Enrollment();
        entity.setStudentId(dto.getStudentId());
        entity.setCourseId(dto.getCourseId());
        entity.setGrade(dto.getGrade());
        entity.setAction("ACTIVE");
        return entity;
    }
}
