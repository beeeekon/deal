package ru.barkalova.deal.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.barkalova.deal.model.enums.ApplicationStatus;
import ru.barkalova.deal.model.enums.ChangeType;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatementStatusHistoryDto {

    @NotNull
    private ApplicationStatus status;

    @NotNull
    private LocalDateTime time;

    @NotNull
    private ChangeType changeType;
}
