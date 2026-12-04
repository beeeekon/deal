package ru.barkalova.deal.model.enums;

public enum ApplicationStatus {
    PREAPPROVAL,       //заявка создана и ожидает предварительного одобрения
    APPROVED,          //клиент выбрал кредитное предложение
    CC_APPROVED,       //кредит рассчитан, создана сущность Credit
    DOCUMENT_CREATED   //кредитный договор сформирован и отправлен клиенту
}
