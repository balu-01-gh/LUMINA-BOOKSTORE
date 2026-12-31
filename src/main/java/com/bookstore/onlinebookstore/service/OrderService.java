package com.bookstore.onlinebookstore.service;

import com.bookstore.onlinebookstore.dto.CartItem;
import com.bookstore.onlinebookstore.entity.Book;
import com.bookstore.onlinebookstore.entity.Order;
import com.bookstore.onlinebookstore.entity.OrderItem;
import com.bookstore.onlinebookstore.entity.User;
import com.bookstore.onlinebookstore.repository.BookRepository;
import com.bookstore.onlinebookstore.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final CartService cartService;
    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public Order placeDemoOrder(User user, String fullName, String address, String city, String postalCode) {
        if (cartService.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot place an order with an empty cart");
        }
        if (!StringUtils.hasText(fullName) || !StringUtils.hasText(address)
                || !StringUtils.hasText(city) || !StringUtils.hasText(postalCode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All shipping details are required");
        }

        List<CartItem> cartItems = cartService.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getBook().getId()))
                .toList();
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            int quantity = cartItem.getQuantity();
            if (quantity <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
            }

            Book book = bookRepository.findByIdForUpdate(cartItem.getBook().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
            if (book.getStock() == null || quantity > book.getStock()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Requested quantity exceeds available stock");
            }

            book.setStock(book.getStock() - quantity);
            BigDecimal itemPrice = book.getPrice();
            total = total.add(itemPrice.multiply(BigDecimal.valueOf(quantity)));
            orderItems.add(OrderItem.builder()
                    .book(book)
                    .quantity(quantity)
                    .priceAtPurchase(itemPrice)
                    .build());
        }

        String shippingAddress = String.join(", ", fullName.trim(), address.trim(),
                city.trim() + " " + postalCode.trim());
        if (shippingAddress.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shipping details are too long");
        }

        Order order = Order.builder()
                .user(user)
                .totalAmount(total)
                .status("PENDING")
                .shippingAddress(shippingAddress)
                .items(orderItems)
                .build();
        orderItems.forEach(item -> item.setOrder(order));
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order findOrderForUser(Long orderId, Long userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @Transactional(readOnly = true)
    public List<Order> findOrdersForUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }
}
