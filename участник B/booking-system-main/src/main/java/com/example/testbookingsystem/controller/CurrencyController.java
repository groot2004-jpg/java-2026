package com.example.testbookingsystem.controller;

import com.example.testbookingsystem.service.CurrencyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/currency")
public class CurrencyController {

    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    // Страница с конвертером
    @GetMapping
    public String currencyPage(Model model) {
        double usdRate = currencyService.getUsdRate();
        model.addAttribute("usdRate", usdRate);
        return "currency";
    }

    // REST-метод для AJAX (вернёт JSON)
    @GetMapping("/convert")
    @ResponseBody
    public double convert(@RequestParam double rubles) {
        return currencyService.convertRubToUsd(rubles);
    }
}
