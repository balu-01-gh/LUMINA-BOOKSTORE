package com.bookstore.onlinebookstore.service;

import com.bookstore.onlinebookstore.dto.CartItem;
import com.bookstore.onlinebookstore.entity.Book;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.context.annotation.SessionScope;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@SessionScope
@RequiredArgsConstructor
public class CartService {
    private final List<CartItem> items = new ArrayList<>();
    private final BookService bookService;

    public void addItem(Long bookId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
        }

        Book book = bookService.getBookById(bookId);
        int stock = availableStock(book);
        Optional<CartItem> existingItem = items.stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst();

        if (existingItem.isPresent()) {
            int existingQuantity = existingItem.get().getQuantity();
            if (quantity > stock - existingQuantity) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Requested quantity exceeds available stock");
            }
            existingItem.get().setQuantity(existingQuantity + quantity);
        } else {
            if (quantity > stock) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Requested quantity exceeds available stock");
            }
            items.add(new CartItem(book, quantity));
        }
    }

    public void updateQuantity(Long bookId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
        }

        items.stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst()
                .ifPresent(item -> {
                    Book book = bookService.getBookById(bookId);
                    if (quantity > availableStock(book)) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "Requested quantity exceeds available stock");
                    }
                    item.setBook(book);
                    item.setQuantity(quantity);
                });
    }

    public void removeItem(Long bookId) {
        items.removeIf(item -> item.getBook().getId().equals(bookId));
    }

    public List<CartItem> getItems() {
        return List.copyOf(items);
    }

    public void clear() {
        items.clear();
    }

    public BigDecimal getTotal() {
        return items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getItemCount() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }

    private int availableStock(Book book) {
        if (book.getStock() == null || book.getStock() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book is out of stock");
        }
        return book.getStock();
    }
}
