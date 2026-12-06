package ru.barkalova.deal.model.entity;


import io.swagger.v3.core.util.Json;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import ru.barkalova.deal.model.dto.PaymentScheduleElementDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@Table(name = "credit")
@NoArgsConstructor
@AllArgsConstructor
public class Credit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "credit_id")
    private UUID creditId;

    @NotNull
    @Positive
    @Column(name = "amount", nullable = false)
    private BigDecimal amount; //сумма кредита

    @NotNull
    @Positive
    @Column(name = "term", nullable = false)
    private Integer term;//срок кредита в месяцах

    @NotNull
    @Positive
    @Column(name = "monthly_payment", nullable = false)
    private BigDecimal monthlyPayment;//ежемесячный платеж

    @NotNull
    @Positive
    @Column(name = "rate", nullable = false)
    private BigDecimal rate;//процентная ставка

    @NotNull
    @Positive
    @Column(name = "psk", nullable = false)
    private BigDecimal psk;//полная стоимость кредита пск

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payment_schedule", columnDefinition = "jsonb")
    private List<PaymentScheduleElementDto> paymentSchedule; //график платежей, приходит из loan_calculator

    @NotNull
    @Column(name = "insurance_enabled", nullable = false)
    private Boolean insuranceEnabled;//включена ли страховка

    @NotNull
    @Column(name = "salary_client", nullable = false)
    private Boolean salaryClient;//является ли зарплатным клиентом

}
