package com.example.testbookingsystem.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class CurrencyService {

    private static final Logger log = LoggerFactory.getLogger(CurrencyService.class);
    private final RestTemplate restTemplate = new RestTemplate();

    // Бесплатный API, не требует ключа
    private static final String API_URL = "https://api.exchangerate-api.com/v4/latest/RUB";

    public double getUsdRate() {
        try {
            log.info("Запрос курса USD к RUB");

            Map<String, Object> response = restTemplate.getForObject(API_URL, Map.class);

            @SuppressWarnings("unchecked")
            Map<String, Double> rates = (Map<String, Double>) response.get("rates");

            double usdInRub = rates.get("USD");  // 0.0136 — долларов в одном рубле
            double rubPerUsd = 1.0 / usdInRub;   // 73.53 — рублей в одном долларе
            log.info("Курс: 1 USD = {} RUB", Math.round(rubPerUsd * 100.0) / 100.0);

            return rubPerUsd;

        } catch (Exception e) {
            log.error("Ошибка получения курса валют: {}", e.getMessage());
            return 90.0;
        }
    }

    // Пересчёт рублей в доллары
    public double convertRubToUsd(double rubles) {
        double rate = getUsdRate();  // теперь rate = 73.53
        return Math.round(rubles / rate * 100.0) / 100.0;  // 1000 / 73.53 = 13.60
    }

    // Пересчёт рублей в евро
    public double convertRubToEur(double rubles) {
        try {
            Map<String, Object> response = restTemplate.getForObject(API_URL, Map.class);
            @SuppressWarnings("unchecked")
            Map<String, Double> rates = (Map<String, Double>) response.get("rates");
            double eurRate = rates.get("EUR");
            return Math.round(rubles / eurRate * 100.0) / 100.0;
        } catch (Exception e) {
            log.error("Ошибка получения курса EUR: {}", e.getMessage());
            return Math.round(rubles / 100.0 * 100.0) / 100.0;
        }
    }
}
