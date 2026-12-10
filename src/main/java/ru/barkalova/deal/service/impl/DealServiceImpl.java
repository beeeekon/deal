package ru.barkalova.deal.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import ru.barkalova.deal.model.dto.*;
import ru.barkalova.deal.model.dto.mapper.DealMapper;
import ru.barkalova.deal.model.entity.Client;
import ru.barkalova.deal.model.entity.Credit;
import ru.barkalova.deal.model.entity.Statement;
import ru.barkalova.deal.model.enums.ApplicationStatus;
import ru.barkalova.deal.model.enums.ChangeType;
import ru.barkalova.deal.repository.ClientRepository;
import ru.barkalova.deal.repository.CreditRepository;
import ru.barkalova.deal.repository.StatementRepository;
import ru.barkalova.deal.service.DealService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DealServiceImpl implements DealService {

    private final ClientRepository clientRepository;
    private final StatementRepository statementRepository;
    private final CreditRepository creditRepository;
    private final DealMapper dealMapper;
    private final RestClient calculatorRestClient;

    @Override
    @Transactional
    public List<LoanOfferDto> createStatement(LoanStatementRequestDto request) {
        log.info("Начало создания заявки для клиента: {}", request.getEmail());

        //создаем клиента
        Client client = dealMapper.toClient(request);
        clientRepository.save(client);

        //и заявку
        Statement statement = new Statement();
        statement.setClient(client);
        statement.setStatus(ApplicationStatus.PREAPPROVAL);
        statement.setCreationDate(LocalDateTime.now());

        List<StatementStatusHistoryDto> history = new ArrayList<>();
        history.add(new StatementStatusHistoryDto(ApplicationStatus.PREAPPROVAL,
                LocalDateTime.now(), ChangeType.AUTOMATIC));
        statement.setStatusHistory(history);

        statement = statementRepository.save(statement);


        log.info("Отправка запроса на /calculator/calc для заявки: {}", statement.getStatementId());
        List<LoanOfferDto> offers = calculatorRestClient.post()
                .uri("/calculator/offers")
                .body(request)
                .retrieve()
                .body(new ParameterizedTypeReference<List<LoanOfferDto>>() {});

        //присваиваем ID заявки каждому предложению
        for (LoanOfferDto offer : offers) {
            offer.setStatementId(statement.getStatementId());
        }

        log.info("Заявка {} создана. Получено {} офферов", statement.getStatementId(), offers.size());

        return offers;
    }

    @Override
    @Transactional
    public void selectOffer(LoanOfferDto offer) {
        log.info("Выбор предложения для заявки: {}", offer.getStatementId());

        //находим заявку по ID
        Statement statement = statementRepository.findById(offer.getStatementId()).orElse(null);
        if (statement == null) {
            log.error("Заявка {} не найдена", offer.getStatementId());
            throw new RuntimeException("Заявка не найдена");
        }

        //обновляем статус заявки на APPROVED
        statement.setStatus(ApplicationStatus.APPROVED);
        statement.setAppliedOffer(offer);
        statement.getStatusHistory().add(new StatementStatusHistoryDto(ApplicationStatus.APPROVED,
                LocalDateTime.now(), ChangeType.MANUAL));
        statement = statementRepository.save(statement);

        ScoringDataDto scoringData = dealMapper.toScoringData(statement.getClient(), offer);


        log.info("Отправка запроса на /calculator/calc для заявки: {}", statement.getStatementId());
        CreditDto creditDto = calculatorRestClient.post()
                .uri("/calculator/calc")
                .body(scoringData)
                .retrieve()
                .body(CreditDto.class);


        Credit credit = dealMapper.toCredit(creditDto);
        creditRepository.save(credit);

        //привязываем Credit к заявке и меняем статус
        statement.setCredit(credit);
        statement.setStatus(ApplicationStatus.CC_APPROVED);
        statement.getStatusHistory().add(new StatementStatusHistoryDto(ApplicationStatus.CC_APPROVED,
                LocalDateTime.now(), ChangeType.AUTOMATIC));
        statement = statementRepository.save(statement);

        log.info("Кредит успешно оформлен для заявки: {}", statement.getStatementId());
    }
}