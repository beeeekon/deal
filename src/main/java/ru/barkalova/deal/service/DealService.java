package ru.barkalova.deal.service;

import ru.barkalova.deal.model.dto.LoanOfferDto;
import ru.barkalova.deal.model.dto.LoanStatementRequestDto;

import java.util.List;

public interface DealService {

    List<LoanOfferDto> createStatement(LoanStatementRequestDto request);

    void selectOffer(LoanOfferDto offer);
}
