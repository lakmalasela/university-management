package org.university.mapper;

import org.university.dto.CreateLecturerDTO;
import org.university.dto.LecturerDTO;
import org.university.entity.Lecturer;

public class LecturerMapper {

    public static LecturerDTO toDTO(Lecturer entity) {
        if (entity == null) {
            return null;
        }

        LecturerDTO dto = new LecturerDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setEmail(entity.getEmail());
        dto.setDepartmentId(entity.getDepartmentId());
        return dto;
    }

    public static Lecturer toEntity(LecturerDTO dto) {
        if (dto == null) {
            return null;
        }

        Lecturer entity = new Lecturer();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setEmail(dto.getEmail());
        entity.setDepartmentId(dto.getDepartmentId());
        return entity;
    }

    public static Lecturer toEntity(CreateLecturerDTO dto) {
        if (dto == null) {
            return null;
        }

        Lecturer entity = new Lecturer();
        entity.setName(dto.getName());
        entity.setEmail(dto.getEmail());
        entity.setDepartmentId(dto.getDepartmentId());
        entity.setAction("ACTIVE");
        return entity;
    }
}
