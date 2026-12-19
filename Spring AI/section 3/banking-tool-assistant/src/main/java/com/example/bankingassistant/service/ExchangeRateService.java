package com.example.bankingassistant.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/** Calls an external REST API to get live currency rates. */
@Service
public class ExchangeRateService {

    private final RestClient restClient = RestClient.create();
    private final String apiUrl;

    public ExchangeRateService(@Value("${exchange.api.url}") String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String convert(BigDecimal amount, String fromCurrency, String toCurrency) {
        String from = fromCurrency.trim().toUpperCase();
        String to = toCurrency.trim().toUpperCase();
        if (from.equals(to)) {
            return amount + " " + from + " = " + amount + " " + to;
        }
        try {
            Map<?, ?> body = restClient.get()
                    .uri(apiUrl + "?base={base}&symbols={symbols}", from, to)
                    .retrieve()
                    .body(Map.class);

            Map<?, ?> rates = (Map<?, ?>) body.get("rates");
            BigDecimal rate = new BigDecimal(rates.get(to).toString());
            BigDecimal converted = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            return amount + " " + from + " = " + converted + " " + to + " (rate: 1 " + from + " = " + rate + " " + to + ")";
        } catch (Exception e) {
            return "Exchange rate service is not available for " + from + " to " + to;
        }
    }
}
