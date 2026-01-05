package com.bookstore.onlinebookstore.controller;

import com.bookstore.onlinebookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookRestController {
    private final BookService bookService;

    @GetMapping("/suggestions")
    public List<SuggestionResponse> getSuggestions(@RequestParam String q) {
        return bookService.searchBooks(q).stream()
                .limit(5)
                .map(book -> new SuggestionResponse(book.getId(), book.getTitle(), book.getAuthor().getName()))
                .collect(Collectors.toList());
    }

    public record SuggestionResponse(Long id, String title, String author) {
    }
}
