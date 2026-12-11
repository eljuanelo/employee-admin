package com.invex.employee_admin.service;

import com.invex.employee_admin.mapper.EmployeeMapper;
import com.invex.employee_admin.repository.EmployeeRepository;
import com.invex.employee_admin.service.impl.EmployeeServiceImpl;
import com.invex.employee_admin.entity.Employee;
import com.invex.employee_admin.dto.EmployeeResponse;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.invex.employee_admin.dto.EmployeeCreateRequest;
import com.invex.employee_admin.dto.EmployeeUpdateRequest;
import com.invex.employee_admin.exception.EmployeeNotFoundException;
import com.invex.employee_admin.exception.InvalidEmployeeDataException;

import java.time.LocalDate;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Test
    void findByIdShouldReturnEmployee() {

        // Arrange
        Long id = 1L;

        Employee employee = new Employee();
        employee.setId(id);
        employee.setFirstName("Juan");

        EmployeeResponse response = new EmployeeResponse();
        response.setId(id);
        response.setFirstName("Juan");

        when(employeeRepository.findById(id))
                .thenReturn(Optional.of(employee));

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        // Act
        EmployeeResponse result = employeeService.findById(id);

        // Assert
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("Juan", result.getFirstName());

        verify(employeeRepository).findById(id);
        verify(employeeMapper).toResponse(employee);
    }

    @Test
    void findAllShouldReturnEmployees() {

        Employee employee = new Employee();
        employee.setId(1L);

        EmployeeResponse response = new EmployeeResponse();
        response.setId(1L);

        when(employeeRepository.findAll())
                .thenReturn(List.of(employee));

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        List<EmployeeResponse> result = employeeService.findAll();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());

        verify(employeeRepository).findAll();
        verify(employeeMapper).toResponse(employee);
    }

    @Test
    void findByIdShouldThrowExceptionWhenEmployeeDoesNotExist() {

        Long id = 999L;

        when(employeeRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> {
            employeeService.findById(id);
        });

        verify(employeeRepository).findById(id);
        verifyNoInteractions(employeeMapper);
    }

    @Test
    void createShouldReturnCreatedEmployees() {

        EmployeeCreateRequest request = new EmployeeCreateRequest();
        request.setFirstName("Juan");
        request.setAge(30);
        request.setBirthDate(LocalDate.now().minusYears(30));

        Employee employee = new Employee();
        employee.setId(1L);

        EmployeeResponse response = new EmployeeResponse();
        response.setId(1L);

        when(employeeMapper.toEntity(request))
                .thenReturn(employee);

        when(employeeRepository.saveAll(List.of(employee)))
                .thenReturn(List.of(employee));

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        List<EmployeeResponse> result = employeeService.create(List.of(request));

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());

        verify(employeeRepository).saveAll(List.of(employee));
    }

    @Test
    void createShouldThrowExceptionWhenAgeIsInvalid() {

        EmployeeCreateRequest request = new EmployeeCreateRequest();
        request.setAge(20);
        request.setBirthDate(LocalDate.now().minusYears(30));

        assertThrows(InvalidEmployeeDataException.class, () -> {
            employeeService.create(List.of(request));
        });

        verifyNoInteractions(employeeRepository);
        verifyNoInteractions(employeeMapper);
    }

    @Test
    void updateShouldReturnUpdatedEmployee() {

        Long id = 1L;

        Employee employee = new Employee();
        employee.setId(id);
        employee.setFirstName("Juan");
        employee.setLastName("Garcia");
        employee.setPosition("Developer");
        employee.setAge(30);
        employee.setBirthDate(LocalDate.now().minusYears(30));

        EmployeeUpdateRequest request = new EmployeeUpdateRequest();
        request.setPosition("Senior Developer");

        EmployeeResponse response = new EmployeeResponse();
        response.setId(id);
        response.setPosition("Senior Developer");

        when(employeeRepository.findById(id))
                .thenReturn(Optional.of(employee));

        doAnswer(invocation -> {
            employee.setPosition(request.getPosition());
            return null;
        }).when(employeeMapper).updateEntity(request, employee);

        when(employeeRepository.save(employee))
                .thenReturn(employee);

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        EmployeeResponse result = employeeService.update(id, request);

        assertEquals("Senior Developer", result.getPosition());

        verify(employeeMapper).updateEntity(request, employee);
        verify(employeeRepository).save(employee);
    }

    @Test
    void deleteShouldRemoveEmployee() {

        Long id = 1L;

        Employee employee = new Employee();
        employee.setId(id);

        when(employeeRepository.findById(id))
                .thenReturn(Optional.of(employee));

        employeeService.delete(id);

        verify(employeeRepository).findById(id);
        verify(employeeRepository).delete(employee);
    }

    @Test
    void searchByNameShouldReturnMatchingEmployees() {

        String name = "Juan";

        Employee employee = new Employee();
        employee.setFirstName(name);

        EmployeeResponse response = new EmployeeResponse();
        response.setFirstName(name);

        when(employeeRepository.searchByName(name))
                .thenReturn(List.of(employee));

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        List<EmployeeResponse> result = employeeService.searchByName(name);

        assertEquals(1, result.size());
        assertEquals(name, result.get(0).getFirstName());

        verify(employeeRepository).searchByName(name);
    }

    @Test
    void searchByNameShouldThrowExceptionWhenNameIsBlank() {

        assertThrows(InvalidEmployeeDataException.class, () -> {
            employeeService.searchByName(" ");
        });

        verifyNoInteractions(employeeRepository);
        verifyNoInteractions(employeeMapper);
    }

    @Test
    void updateShouldThrowExceptionWhenEmployeeDoesNotExist() {

        Long id = 999L;

        EmployeeUpdateRequest request = new EmployeeUpdateRequest();
        request.setPosition("Developer");

        when(employeeRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> {
            employeeService.update(id, request);
        });

        verify(employeeRepository, never()).save(any());
        verifyNoInteractions(employeeMapper);
    }

    @Test
    void updateShouldThrowExceptionWhenAgeIsInvalid() {

        Long id = 1L;

        Employee employee = new Employee();
        employee.setId(id);
        employee.setAge(30);
        employee.setBirthDate(LocalDate.now().minusYears(30));

        EmployeeUpdateRequest request = new EmployeeUpdateRequest();
        request.setAge(20);

        when(employeeRepository.findById(id))
                .thenReturn(Optional.of(employee));

        doAnswer(invocation -> {
            employee.setAge(request.getAge());
            return null;
        }).when(employeeMapper).updateEntity(request, employee);

        assertThrows(InvalidEmployeeDataException.class, () -> {
            employeeService.update(id, request);
        });

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void updateShouldThrowExceptionWhenRequiredFieldIsBlank() {

        Long id = 1L;

        Employee employee = new Employee();
        employee.setId(id);
        employee.setFirstName("Juan");
        employee.setLastName("Garcia");
        employee.setPosition("Developer");
        employee.setAge(30);
        employee.setBirthDate(LocalDate.now().minusYears(30));

        EmployeeUpdateRequest request = new EmployeeUpdateRequest();
        request.setFirstName(" ");

        when(employeeRepository.findById(id))
                .thenReturn(Optional.of(employee));

        doAnswer(invocation -> {
            employee.setFirstName(request.getFirstName());
            return null;
        }).when(employeeMapper).updateEntity(request, employee);

        assertThrows(InvalidEmployeeDataException.class, () -> {
            employeeService.update(id, request);
        });

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void deleteShouldThrowExceptionWhenEmployeeDoesNotExist() {

        Long id = 999L;

        when(employeeRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> {
            employeeService.delete(id);
        });

        verify(employeeRepository, never()).delete(any());
    }
}
