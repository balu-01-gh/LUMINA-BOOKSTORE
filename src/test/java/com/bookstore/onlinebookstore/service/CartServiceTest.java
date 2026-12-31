package com.bookstore.onlinebookstore.service;

import com.bookstore.onlinebookstore.entity.Book;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CartServiceTest {
    @Test
    void rejectsNonPositiveAndOverStockQuantities() {
        BookService bookService = mock(BookService.class);
        Book book = Book.builder()
                .id(1L)
                .price(new BigDecimal("10.00"))
                .stock(3)
                .build();
        when(bookService.getBookById(1L)).thenReturn(book);
        CartService cartService = new CartService(bookService);

        ResponseStatusException nonPositive = assertThrows(
                ResponseStatusException.class, () -> cartService.addItem(1L, 0));
        assertEquals(HttpStatus.BAD_REQUEST, nonPositive.getStatusCode());

        ResponseStatusException overStock = assertThrows(
                ResponseStatusException.class, () -> cartService.addItem(1L, 4));
        assertEquals(HttpStatus.CONFLICT, overStock.getStatusCode());

        cartService.addItem(1L, 2);
        assertThrows(ResponseStatusException.class, () -> cartService.addItem(1L, 2));
        assertEquals(2, cartService.getItemCount());
    }
}
