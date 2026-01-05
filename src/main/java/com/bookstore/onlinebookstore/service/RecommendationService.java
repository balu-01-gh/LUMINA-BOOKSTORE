package com.bookstore.onlinebookstore.service;

import com.bookstore.onlinebookstore.entity.Book;
import com.bookstore.onlinebookstore.entity.Order;
import com.bookstore.onlinebookstore.entity.OrderItem;
import com.bookstore.onlinebookstore.entity.User;
import com.bookstore.onlinebookstore.repository.BookRepository;
import com.bookstore.onlinebookstore.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;

    /**
     * Rule-based recommendation: Books in the same category, excluding the current
     * book.
     */
    public List<Book> getRelatedBooks(Book book) {
        return bookRepository.findByCategoryId(book.getCategory().getId()).stream()
                .filter(b -> !b.getId().equals(book.getId()))
                .limit(4)
                .collect(Collectors.toList());
    }

    /**
     * Basic Collaborative Filtering: Recommend books bought by users who bought the
     * same books as this user.
     */
    public List<Book> getPersonalizedRecommendations(User user) {
        List<Order> userOrders = orderRepository.findByUserId(user.getId());
        if (userOrders.isEmpty()) {
            // Fallback to popular books if no history
            return bookRepository.findAll().stream().limit(4).collect(Collectors.toList());
        }

        Set<Long> userBookIds = userOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getBook().getId())
                .collect(Collectors.toSet());

        // Find all orders that contain any of the books the user has bought
        List<Order> similarOrders = orderRepository.findAll().stream()
                .filter(order -> !order.getUser().getId().equals(user.getId()))
                .filter(order -> order.getItems().stream()
                        .anyMatch(item -> userBookIds.contains(item.getBook().getId())))
                .collect(Collectors.toList());

        // Count frequency of other books in these orders
        Map<Book, Long> bookFrequency = similarOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getBook)
                .filter(book -> !userBookIds.contains(book.getId())) // Don't recommend books they already have
                .collect(Collectors.groupingBy(book -> book, Collectors.counting()));

        return bookFrequency.entrySet().stream()
                .sorted(Map.Entry.<Book, Long>comparingByValue().reversed())
                .limit(4)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
