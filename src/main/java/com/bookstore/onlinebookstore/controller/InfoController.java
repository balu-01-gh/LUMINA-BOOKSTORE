package com.bookstore.onlinebookstore.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InfoController {

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("title", "About LuminaBooks");
        model.addAttribute("content",
                "LuminaBooks is a modern online bookstore dedicated to curating the best literature for the contemporary reader.");
        return "info";
    }

    @GetMapping("/shipping")
    public String shipping(Model model) {
        model.addAttribute("title", "Shipping Information");
        model.addAttribute("content",
                "We offer worldwide shipping with real-time tracking. Standard delivery takes 3-5 business days.");
        return "info";
    }

    @GetMapping("/returns")
    public String returns(Model model) {
        model.addAttribute("title", "Returns & Refunds");
        model.addAttribute("content",
                "Your satisfaction is our priority. Returns are accepted within 30 days of purchase in original condition.");
        return "info";
    }
}
