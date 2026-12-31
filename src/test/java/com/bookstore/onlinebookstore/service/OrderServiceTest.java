package com.bookstore.onlinebookstore.service;

import com.bookstore.onlinebookstore.dto.CartItem;
import com.bookstore.onlinebookstore.entity.Book;
import com.bookstore.onlinebookstore.entity.Order;
import com.bookstore.onlinebookstore.entity.User;
import com.bookstore.onlinebookstore.repository.BookRepository;
import com.bookstore.onlinebookstore.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceTest {
    @Test
    void placesPendingDemoOrderAndReservesStock() {
        CartService cartService = mock(CartService.class);
        BookRepository bookRepository = mock(BookRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);
        Book cartBook = Book.builder().id(7L).stock(8).price(new BigDecimal("10.00")).build();
        Book currentBook = Book.builder().id(7L).stock(8).price(new BigDecimal("12.50")).build();
        when(cartService.getItems()).thenReturn(List.of(new CartItem(cartBook, 2)));
        when(bookRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(currentBook));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderService orderService = new OrderService(cartService, bookRepository, orderRepository);
        Order order = orderService.placeDemoOrder(
                User.builder().id(3L).build(), "Reader", "10 Main St", "Boston", "02108");

        assertEquals("PENDING", order.getStatus());
        assertEquals(new BigDecimal("25.00"), order.getTotalAmount());
        assertEquals("Reader, 10 Main St, Boston 02108", order.getShippingAddress());
        assertEquals(6, currentBook.getStock());
        assertEquals(new BigDecimal("12.50"), order.getItems().get(0).getPriceAtPurchase());
        verify(orderRepository).save(order);
    }

    @Test
    void refusesOrderWhenStockChangedAfterAddingToCart() {
        CartService cartService = mock(CartService.class);
        BookRepository bookRepository = mock(BookRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);
        Book cartBook = Book.builder().id(7L).stock(8).build();
        Book currentBook = Book.builder().id(7L).stock(1).price(new BigDecimal("12.50")).build();
        when(cartService.getItems()).thenReturn(List.of(new CartItem(cartBook, 2)));
        when(bookRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(currentBook));

        OrderService orderService = new OrderService(cartService, bookRepository, orderRepository);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> orderService.placeDemoOrder(
                        User.builder().id(3L).build(), "Reader", "10 Main St", "Boston", "02108"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals(1, currentBook.getStock());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void doesNotExposeOrdersOwnedByAnotherUser() {
        OrderRepository orderRepository = mock(OrderRepository.class);
        when(orderRepository.findByIdAndUserId(9L, 4L)).thenReturn(Optional.empty());
        OrderService orderService = new OrderService(
                mock(CartService.class), mock(BookRepository.class), orderRepository);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> orderService.findOrderForUser(9L, 4L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(orderRepository).findByIdAndUserId(9L, 4L);
    }
}
