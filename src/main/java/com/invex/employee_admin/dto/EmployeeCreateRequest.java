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
public class EmployeeCreateRequest {

    @NotBlank
    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String middleName;

    @NotBlank
    @Size(max = 50)
    private String lastName;

    @Size(max = 50)
    private String secondLastName;

    @NotNull
    @Min(0)
    private Integer age;

    @NotNull
    private Sex sex;

    @NotNull
    @Past
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate birthDate;

    @NotBlank
    @Size(max = 100)
    private String position;

    private Boolean active;
}
