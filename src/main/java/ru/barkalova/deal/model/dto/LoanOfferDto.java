package ru.barkalova.deal.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanOfferDto {

    @NotNull()
    private UUID statementId;

    @NotNull()
    @Positive()
    private BigDecimal requestedAmount; //запрошенная сумма

    @NotNull()
    @Positive()
    private BigDecimal totalAmount;//итоговая сумма с учетом страховки и тп

    @NotNull()
    @Positive()
    private Integer term; //срок в месяцах

    @NotNull()
    @Positive()
    private BigDecimal monthlyPayment;//ежемес платеж

    @NotNull()
    @PositiveOrZero()
    private BigDecimal rate;//процентная ставка

    @NotNull()
    private Boolean isInsuranceEnabled;//есть ли страховка

    @NotNull()
    private Boolean isSalaryClient;//является ли зарплатным клиентом
}
