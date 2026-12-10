package ru.barkalova.deal.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "client",
        //связка серия+номер должны быть уникальны
        //нужен ли тогда clientId? как будто индекс выполнит ту же задачу еще быстрее
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_passport_series_number",
                        columnNames = {"passport_series", "passport_number"}
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "client_id")
    private UUID clientId;

    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Size(max = 50)
    @Column(name = "middle_name")
    private String middleName;

    @NotNull
    @Past(message = "Дата рождения должна быть в прошлом")
    @Column(name = "birth_date", nullable = false, updatable = false)
    private LocalDate birthDate;

    @NotNull
    @Email(message = "Некорректный формат email")
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @NotNull
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "passport", columnDefinition = "jsonb", nullable = false)
    private Passport passport;


}
