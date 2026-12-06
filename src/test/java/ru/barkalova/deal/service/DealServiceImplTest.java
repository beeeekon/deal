package ru.barkalova.deal.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;
import ru.barkalova.deal.model.dto.*;
import ru.barkalova.deal.model.dto.mapper.DealMapper;
import ru.barkalova.deal.model.entity.Client;
import ru.barkalova.deal.model.entity.Credit;
import ru.barkalova.deal.model.entity.Passport;
import ru.barkalova.deal.model.entity.Statement;
import ru.barkalova.deal.model.enums.ApplicationStatus;
import ru.barkalova.deal.model.enums.ChangeType;
import ru.barkalova.deal.repository.ClientRepository;
import ru.barkalova.deal.repository.CreditRepository;
import ru.barkalova.deal.repository.StatementRepository;
import ru.barkalova.deal.service.impl.DealServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;



//главные функции Mockito
//when(...).thenReturn(...) — «Когда вызовут этот метод, верни вот это». (Настройка фейка).
//
//verify(...) — «Проверь, что этот метод был вызван ровно N раз». (Проверка действий).
//
//any() — «Мне все равно, какой объект передадут, прими любой». (Заглушка для аргументов).

@ExtendWith(MockitoExtension.class)
class DealServiceImplTest {


    //Mock - создаем пустышку
    //InjectMock - создаем реальный объект и засовываем в нео все пустышки
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private StatementRepository statementRepository;
    @Mock
    private CreditRepository creditRepository;
    @Mock
    private DealMapper dealMapper;
    @Mock
    private RestClient calculatorRestClient;

    @InjectMocks
    private DealServiceImpl dealService;

    // !!!!!!!!!!!!!!!!!!!!!!!!!тесты для createStatement !!!!!!!!!!

    @Test
    void createStatement_ShouldReturnOffersAndSaveData() {

        LoanStatementRequestDto request = createValidRequest();
        Client client = createValidClient();
        Statement statement = createValidStatement();
        List<LoanOfferDto> mockOffers = List.of(new LoanOfferDto(), new LoanOfferDto());



        mockCalculatorOffersResponse(mockOffers); // RestClient
        when(dealMapper.toClient(request)).thenReturn(client);
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(statementRepository.save(any(Statement.class))).thenReturn(statement);

        // запускаем метод
        List<LoanOfferDto> result = dealService.createStatement(request);

        //!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!проверки!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!1
        assertNotNull(result);
        assertEquals(2, result.size());//потому что мы выше 2 создали а не 4

        //каждому офферу был присвоен id созданной заявки
        for (LoanOfferDto offer : result) {
            assertEquals(statement.getStatementId(), offer.getStatementId());
        }

        //репозитории были вызваны ровно по 1 разу
        verify(clientRepository, times(1)).save(any(Client.class));
        verify(statementRepository, times(1)).save(any(Statement.class));
    }

    // !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!тесты для selectOffer 1!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!

    @Test
    void selectOffer_ShouldUpdateStatusAndCreateCredit() {//успешный выбор офффера
        //та же буйда все создаем
        UUID statementId = UUID.randomUUID();
        LoanOfferDto offer = createValidOffer(statementId);

        Client client = createValidClient();
        Statement statement = createValidStatement();
        statement.setStatementId(statementId);
        statement.setClient(client);

        Credit credit = createValidCredit();
        CreditDto creditDto = new CreditDto();
        ScoringDataDto scoringData = new ScoringDataDto();

        mockCalculatorCalcResponse(creditDto); //RestClient
        when(statementRepository.findById(statementId)).thenReturn(Optional.of(statement));
        when(dealMapper.toScoringData(client, offer)).thenReturn(scoringData);
        when(dealMapper.toCredit(creditDto)).thenReturn(credit);
        when(creditRepository.save(any(Credit.class))).thenReturn(credit);
        when(statementRepository.save(any(Statement.class))).thenReturn(statement);


        dealService.selectOffer(offer);

        //!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!проверки!!!!!!!!!!!!!!!!!!!!!!!!!!!
        assertEquals(ApplicationStatus.CC_APPROVED, statement.getStatus());
        assertNotNull(statement.getCredit());
        assertEquals(credit, statement.getCredit());//кредит привязан к заявке

        assertEquals(2, statement.getStatusHistory().size());//в истории только 2 записи
        assertEquals(ApplicationStatus.APPROVED, statement.getStatusHistory().get(0).getStatus());
        assertEquals(ChangeType.MANUAL, statement.getStatusHistory().get(0).getChangeType());
        assertEquals(ApplicationStatus.CC_APPROVED, statement.getStatusHistory().get(1).getStatus());
        assertEquals(ChangeType.AUTOMATIC, statement.getStatusHistory().get(1).getChangeType());

        verify(statementRepository, times(2)).save(any(Statement.class));//заявку сохраняли 2 раза
        verify(creditRepository, times(1)).save(any(Credit.class));
    }

    @Test
    void selectOffer_ShouldThrowException_WhenStatementNotFound() {//заявка не найдена

        UUID statementId = UUID.randomUUID();
        LoanOfferDto offer = new LoanOfferDto();
        offer.setStatementId(statementId);

        //когда репозиторий ищет заявку вернуть пустой Optional
        when(statementRepository.findById(statementId)).thenReturn(Optional.empty());

        //должен выбросить это исключение с этой ошибой
        RuntimeException exception = assertThrows(RuntimeException.class, () -> dealService.selectOffer(offer));
        assertEquals("Заявка не найдена", exception.getMessage());

        //после ошибки мы кредит не создали
        verify(creditRepository, never()).save(any());
    }

    @Test
    void createStatement_ShouldCallCalculatorOffersEndpoint() {//вызывается ли правильный url python

        LoanStatementRequestDto request = createValidRequest();
        Client client = createValidClient();
        Statement statement = createValidStatement();
        List<LoanOfferDto> mockOffers = List.of(new LoanOfferDto());

        when(dealMapper.toClient(request)).thenReturn(client);
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        when(statementRepository.save(any(Statement.class))).thenReturn(statement);

        RestClient.RequestBodyUriSpec uriSpec = mockCalculatorOffersResponse(mockOffers);

        dealService.createStatement(request);

        //проверяем что был вызов именно /calculator/offers так он в питоне записан
        verify(uriSpec).uri("/calculator/offers");
    }

    // !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!вспомогательные методы !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!

    private LoanStatementRequestDto createValidRequest() {// создаем тестовые данные которые типа пришли от клиента
        LoanStatementRequestDto request = new LoanStatementRequestDto();
        request.setAmount(BigDecimal.valueOf(100000));
        request.setTerm(12);
        request.setFirstName("Иван");
        request.setLastName("Иванов");
        request.setMiddleName("Иванович");
        request.setEmail("ivan@example.com");
        request.setBirthdate(LocalDate.of(1990, 1, 1));
        request.setPassportSeries("1234");
        request.setPassportNumber("567890");
        return request;
    }

    private LoanOfferDto createValidOffer(UUID statementId) {//список офферов которые нам якобы вернул питон
        LoanOfferDto offer = new LoanOfferDto();
        offer.setStatementId(statementId);
        offer.setRequestedAmount(BigDecimal.valueOf(100000));
        offer.setTerm(12);
        offer.setIsInsuranceEnabled(false);
        offer.setIsSalaryClient(false);
        return offer;
    }

    private Client createValidClient() {//создаем самого типа клиента
        Client client = new Client();
        client.setFirstName("Иван");
        client.setLastName("Иванов");
        client.setMiddleName("Иванович");
        client.setBirthDate(LocalDate.of(1990, 1, 1));
        client.setEmail("ivan@example.com");
        client.setPassport(new Passport("1234", "567890"));
        return client;
    }


    private Statement createValidStatement() {//создам заявку которую типа сохранил репозиторий
        Statement statement = new Statement();
        statement.setStatementId(UUID.randomUUID());
        statement.setStatus(ApplicationStatus.PREAPPROVAL);
        statement.setStatusHistory(new ArrayList<>());
        return statement;
    }

    private Credit createValidCredit() {
        Credit credit = new Credit();
        credit.setCreditId(UUID.randomUUID());
        credit.setAmount(BigDecimal.valueOf(100000));
        credit.setTerm(12);
        return credit;
    }

    private RestClient.RequestBodyUriSpec mockCalculatorOffersResponse(List<LoanOfferDto> mockOffers) {
        /*
        * CreditDto creditDto = calculatorRestClient.post()
                .uri("/calculator/calc")
                .body(scoringData)
                .retrieve()
                .body(CreditDto.class);
        * */
        RestClient.RequestBodyUriSpec uriSpec = mock(RestClient.RequestBodyUriSpec.class);
        RestClient.RequestBodySpec bodySpec = mock(RestClient.RequestBodySpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        when(calculatorRestClient.post()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(bodySpec);
        when(bodySpec.body(any(LoanStatementRequestDto.class))).thenReturn(bodySpec);
        when(bodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(any(ParameterizedTypeReference.class))).thenReturn(mockOffers);

        return uriSpec; //для 4 теста
    }

    private void mockCalculatorCalcResponse(CreditDto creditDto) {
        RestClient.RequestBodyUriSpec uriSpec = mock(RestClient.RequestBodyUriSpec.class);
        RestClient.RequestBodySpec bodySpec = mock(RestClient.RequestBodySpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        when(calculatorRestClient.post()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(bodySpec);
        when(bodySpec.body(any(ScoringDataDto.class))).thenReturn(bodySpec);
        when(bodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(CreditDto.class)).thenReturn(creditDto);
    }

}