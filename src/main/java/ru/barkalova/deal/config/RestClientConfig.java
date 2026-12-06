package ru.barkalova.deal.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {
    @Value("${CALCULATOR_BASE_URL}")
    private String calculatorBaseUrl;

    @Bean
    public RestClient calculatorRestClient() {
        return RestClient.builder()
                .baseUrl(calculatorBaseUrl)
                //запрос на сервис должен уйти в формате json
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                //ожидаем что и придет json
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
