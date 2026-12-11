package com.invex.employee_admin.service;

import com.invex.employee_admin.dto.EmployeeCreateRequest;
import com.invex.employee_admin.dto.EmployeeUpdateRequest;
import com.invex.employee_admin.dto.EmployeeResponse;

import java.util.List;

public interface EmployeeService {

    List<EmployeeResponse> findAll();

    EmployeeResponse findById(Long id);

    List<EmployeeResponse> create(List<EmployeeCreateRequest> requests);

    EmployeeResponse update(Long id, EmployeeUpdateRequest request);

    void delete(Long id);

    List<EmployeeResponse> searchByName(String name);
}
