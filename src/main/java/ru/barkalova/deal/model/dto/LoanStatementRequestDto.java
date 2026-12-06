package ru.barkalova.deal.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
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
    private String passportSeries;

    @NotNull
    private String passportNumber;
}
