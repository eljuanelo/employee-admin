package com.invex.employee_admin.dto;

import com.invex.employee_admin.entity.Sex;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class EmployeeUpdateRequest {

    @Size(min = 1, max = 50)
    private String firstName;

    @Size(max = 50)
    private String middleName;

    @Size(min = 1, max = 50)
    private String lastName;

    @Size(max = 50)
    private String secondLastName;

    @Min(0)
    private Integer age;

    private Sex sex;

    @Past
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate birthDate;

    @Size(min = 1, max = 100)
    private String position;

    private Boolean active;
}