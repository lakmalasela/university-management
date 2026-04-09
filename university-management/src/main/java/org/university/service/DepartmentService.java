package org.university.service;

import org.university.dao.DepartmentDAO;
import org.university.entity.Department;
import org.university.exception.AppException;

import java.util.List;

public class DepartmentService {

    private final DepartmentDAO dao = new DepartmentDAO();

    public List<Department> getAll() throws AppException {
        try {
            return dao.findAll();
        } catch (Exception e) {
            throw new AppException("DATABASE", "Error fetching departments", e);
        }
    }
}
