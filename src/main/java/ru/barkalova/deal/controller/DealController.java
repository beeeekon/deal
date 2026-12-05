package ru.barkalova.deal.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.barkalova.deal.model.dto.LoanOfferDto;
import ru.barkalova.deal.model.dto.LoanStatementRequestDto;
import ru.barkalova.deal.service.DealService;

import java.util.List;

@RestController
@RequestMapping("/deal")
@RequiredArgsConstructor
public class DealController {

    private final DealService dealService;

    //создание заявки и получение офферов
    @PostMapping("/statement")
    @ResponseStatus(HttpStatus.OK)
    public List<LoanOfferDto> createStatement(@RequestBody LoanStatementRequestDto request) {
        return dealService.createStatement(request);
    }

    // выбор оффера и полный расчет
    @PostMapping("/offer/select")
    @ResponseStatus(HttpStatus.OK)
    public void selectOffer(@RequestBody LoanOfferDto offer) {
        dealService.selectOffer(offer);
    }
}