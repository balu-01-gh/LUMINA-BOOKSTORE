package com.bookstore.onlinebookstore.controller;

import com.bookstore.onlinebookstore.entity.Category;
import com.bookstore.onlinebookstore.service.BookService;
import com.bookstore.onlinebookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final BookService bookService;
    private final CategoryRepository categoryRepository;

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        return "categories/list";
    }

    @GetMapping("/{id}")
    public String listByCategory(@PathVariable Long id, Model model) {
        Category category = categoryRepository.findById(id).orElseThrow();
        model.addAttribute("books", bookService.getBooksByCategory(id));
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("categoryId", id);
        model.addAttribute("categoryName", category.getName());
        return "books/list";
    }
}
