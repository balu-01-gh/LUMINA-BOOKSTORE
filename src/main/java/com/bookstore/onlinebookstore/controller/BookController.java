package com.bookstore.onlinebookstore.controller;

import com.bookstore.onlinebookstore.entity.Book;
import com.bookstore.onlinebookstore.service.BookService;
import com.bookstore.onlinebookstore.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.bookstore.onlinebookstore.repository.CategoryRepository;
import com.bookstore.onlinebookstore.service.ReviewService;
import java.util.List;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;
    private final RecommendationService recommendationService;
    private final CategoryRepository categoryRepository;
    private final ReviewService reviewService;

    @ModelAttribute("categories")
    public List<com.bookstore.onlinebookstore.entity.Category> allCategories() {
        return categoryRepository.findAll();
    }

    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        return "books/list";
    }

    @GetMapping("/{id}")
    public String bookDetails(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id);
        model.addAttribute("book", book);
        model.addAttribute("relatedBooks", recommendationService.getRelatedBooks(book));
        model.addAttribute("averageRating", reviewService.getAverageRating(id));
        return "books/details";
    }

    @GetMapping("/search")
    public String searchBooks(@RequestParam String query, Model model) {
        List<Book> searchResults = bookService.searchBooks(query);
        model.addAttribute("books", searchResults);
        model.addAttribute("query", query);
        return "books/list";
    }
}
