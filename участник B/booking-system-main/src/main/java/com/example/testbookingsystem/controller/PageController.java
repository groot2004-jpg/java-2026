package com.example.testbookingsystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/rooms")
    public String rooms() {
        return "rooms";
    }

    @GetMapping("/reviews")
    public String reviews() {
        return "reviews";
    }
}
