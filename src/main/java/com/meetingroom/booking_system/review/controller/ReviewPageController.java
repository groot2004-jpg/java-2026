package com.meetingroom.booking_system.review.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReviewPageController {

    @GetMapping("/reviews")
    public String reviewsPage() {
        return "reviews";
    }
}
