package com.invex.employee_admin.controller;

import com.invex.employee_admin.dto.EmployeeResponse;
import com.invex.employee_admin.service.EmployeeService;
import com.invex.employee_admin.dto.EmployeeUpdateRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.invex.employee_admin.dto.EmployeeCreateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import java.util.List;

@Validated
@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> findAll() {
        return ResponseEntity.ok(employeeService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> findById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(employeeService.findById(id));
    }
    @PostMapping
    public ResponseEntity<List<EmployeeResponse>> create(
            @RequestBody @NotEmpty List<@NotNull @Valid EmployeeCreateRequest> requests) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeService.create(requests));
    }
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody EmployeeUpdateRequest request) {

        return ResponseEntity.ok(employeeService.update(id, request));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id) {

        employeeService.delete(id);

        return ResponseEntity.noContent().build();
    }
    @GetMapping("/search")
    public ResponseEntity<List<EmployeeResponse>> searchByName(
            @RequestParam("name") String name) {

        return ResponseEntity.ok(employeeService.searchByName(name));
    }
}