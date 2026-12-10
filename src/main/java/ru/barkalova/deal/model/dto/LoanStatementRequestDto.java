package ru.barkalova.deal.model.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanStatementRequestDto {

    @NotNull
    @Positive
    private BigDecimal amount;

    @NotNull
    @Positive
    private Integer term;

    @NotNull
    private String firstName;

    @NotNull
    private String lastName;

    private String middleName;

    @NotNull
    @Email
    private String email;

    @NotNull
    @Past
    private LocalDate birthdate;

    @NotNull
    @Size(min = 4, max = 4, message = "Серия паспорта должна быть ровно 4 символа")
    private String passportSeries;

    @NotNull
    @Size(min = 6, max = 6, message = "Номер паспорта должен быть ровно 6 символов")
    private String passportNumber;
}
