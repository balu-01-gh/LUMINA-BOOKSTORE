package com.bookstore.onlinebookstore.controller;

import com.bookstore.onlinebookstore.entity.Book;
import com.bookstore.onlinebookstore.entity.User;
import com.bookstore.onlinebookstore.service.BookService;
import com.bookstore.onlinebookstore.service.RecommendationService;
import com.bookstore.onlinebookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final BookService bookService;
    private final RecommendationService recommendationService;
    private final UserService userService;

    @GetMapping("/")
    public String home(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        List<Book> allBooks = bookService.getAllBooks();
        model.addAttribute("featuredBooks", allBooks.stream().limit(6).toList());

        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername());
            model.addAttribute("personalizedBooks", recommendationService.getPersonalizedRecommendations(user));
        }

        model.addAttribute("cartItemCount", 0); // Placeholder
        return "index";
    }
}
