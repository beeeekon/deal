package ru.barkalova.deal.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Passport {

    @NotNull
    @Size(min = 4, max = 4)
    private String series;

    @NotNull
    @Size(min = 6, max = 6)
    private String number;

}
