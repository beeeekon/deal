package ru.barkalova.deal.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentScheduleElementDto {

    @NotNull
    @Positive
    private Integer number;

    @NotNull
    private LocalDate date;

    @NotNull
    @Positive
    private BigDecimal totalPayment; //общая сумма платежа

    @NotNull
    @PositiveOrZero
    private BigDecimal interestPayment; // сумма процентов

    @NotNull
    @Positive
    private BigDecimal debtPayment;//сумма погашения

    @NotNull
    @PositiveOrZero
    private BigDecimal remainingDebt;//остаток долга после платежа



}
