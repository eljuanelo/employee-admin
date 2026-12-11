package com.invex.employee_admin.service.impl;

import com.invex.employee_admin.service.EmployeeService;
import com.invex.employee_admin.repository.EmployeeRepository;
import com.invex.employee_admin.dto.EmployeeResponse;
import com.invex.employee_admin.mapper.EmployeeMapper;
import com.invex.employee_admin.entity.Employee;
import com.invex.employee_admin.exception.EmployeeNotFoundException;
import java.time.LocalDate;
import java.time.Period;
import com.invex.employee_admin.exception.InvalidEmployeeDataException;
import com.invex.employee_admin.dto.EmployeeCreateRequest;
import com.invex.employee_admin.dto.EmployeeUpdateRequest;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            EmployeeMapper employeeMapper) {

        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        log.debug("Retrieving all employees");
        return employeeRepository.findAll()
                .stream()
                .map(employee -> employeeMapper.toResponse(employee))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        log.debug("Retrieving employee with id: {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        return employeeMapper.toResponse(employee);
    }

    private void validateAge(Integer age, LocalDate birthDate) {

        int calculatedAge = Period.between(
                birthDate, LocalDate.now()).getYears();

        if (age != calculatedAge) {
            throw new InvalidEmployeeDataException(
                    "Age does not match birth date");
        }
    }

    @Override
    @Transactional
    public List<EmployeeResponse> create(
            List<EmployeeCreateRequest> requests) {
                log.info("Creating {} employees", requests.size());
        List<Employee> employees = requests.stream()
                .map(request -> {
                    validateAge(request.getAge(), request.getBirthDate());
                    return employeeMapper.toEntity(request);
                })
                .collect(Collectors.toList());

        return employeeRepository.saveAll(employees)
                .stream()
                .map(employee -> employeeMapper.toResponse(employee))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        log.info("Updating employee with id: {}", id);  
        employeeMapper.updateEntity(request, employee);

        validateAge(employee.getAge(), employee.getBirthDate());

        if (employee.getFirstName().isBlank()
                || employee.getLastName().isBlank()
                || employee.getPosition().isBlank()) {

            throw new InvalidEmployeeDataException(
                    "Required fields cannot be blank");
        }

        Employee updatedEmployee = employeeRepository.save(employee);

        return employeeMapper.toResponse(updatedEmployee);
    }
    @Override
    @Transactional
    public void delete(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        log.info("Deleting employee with id: {}", id);
        employeeRepository.delete(employee);
    }
    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchByName(String name) {

        if (name == null || name.isBlank()) {
            throw new InvalidEmployeeDataException(
                    "Search name cannot be blank");
        }

        return employeeRepository.searchByName(name.trim())
                .stream()
                .map(employee -> employeeMapper.toResponse(employee))
                .collect(Collectors.toList());
    }
}
