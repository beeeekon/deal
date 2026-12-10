package ru.barkalova.deal.model.dto.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.barkalova.deal.model.dto.*;
import ru.barkalova.deal.model.entity.Client;
import ru.barkalova.deal.model.entity.Credit;
import ru.barkalova.deal.model.entity.Passport;

@Mapper(componentModel = "spring")
public interface DealMapper {

    //маппинг из запроса на создание заявки в сущность клиента
    default Client toClient(LoanStatementRequestDto request) {
        Client client = new Client();
        client.setLastName(request.getLastName());
        client.setFirstName(request.getFirstName());
        client.setMiddleName(request.getMiddleName());
        client.setBirthDate(request.getBirthdate());
        client.setEmail(request.getEmail());

        Passport passport = new Passport();
        passport.setSeries(request.getPassportSeries());
        passport.setNumber(request.getPassportNumber());
        client.setPassport(passport);

        return client;
    }

    //маппинг из CreditDto в сущность Credit
    @Mapping(source = "isInsuranceEnabled", target = "insuranceEnabled")
    @Mapping(source = "isSalaryClient", target = "salaryClient")
    Credit toCredit(CreditDto creditDto);

    //маппинг из сущности клиента и выбранного оффера в ScoringDataDto
    default ScoringDataDto toScoringData(Client client, LoanOfferDto offer) {
        ScoringDataDto scoringData = new ScoringDataDto();
        scoringData.setAmount(offer.getRequestedAmount());
        scoringData.setTerm(offer.getTerm());
        scoringData.setFirstName(client.getFirstName());
        scoringData.setLastName(client.getLastName());
        scoringData.setMiddleName(client.getMiddleName());
        scoringData.setBirthdate(client.getBirthDate());
        scoringData.setPassportSeries(client.getPassport().getSeries());
        scoringData.setPassportNumber(client.getPassport().getNumber());
        scoringData.setIsInsuranceEnabled(offer.getIsInsuranceEnabled());
        scoringData.setIsSalaryClient(offer.getIsSalaryClient());
        return scoringData;
    }
}
