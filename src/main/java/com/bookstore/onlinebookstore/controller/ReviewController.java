package com.bookstore.onlinebookstore.controller;

import com.bookstore.onlinebookstore.entity.Book;
import com.bookstore.onlinebookstore.entity.Review;
import com.bookstore.onlinebookstore.entity.User;
import com.bookstore.onlinebookstore.service.BookService;
import com.bookstore.onlinebookstore.service.ReviewService;
import com.bookstore.onlinebookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;
    private final BookService bookService;
    private final UserService userService;

    @PostMapping("/add")
    public String addReview(@RequestParam Long bookId, @RequestParam Integer rating,
            @RequestParam String comment, @AuthenticationPrincipal UserDetails userDetails) {

        Book book = bookService.getBookById(bookId);
        User user = userService.findByUsername(userDetails.getUsername());

        Review review = Review.builder()
                .book(book)
                .user(user)
                .rating(rating)
                .comment(comment)
                .createdAt(LocalDateTime.now())
                .build();

        reviewService.saveReview(review);
        return "redirect:/books/" + bookId;
    }
}
