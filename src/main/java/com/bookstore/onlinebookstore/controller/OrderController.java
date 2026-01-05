package com.bookstore.onlinebookstore.controller;

import com.bookstore.onlinebookstore.entity.Order;
import com.bookstore.onlinebookstore.entity.OrderItem;
import com.bookstore.onlinebookstore.entity.User;
import com.bookstore.onlinebookstore.repository.OrderRepository;
import com.bookstore.onlinebookstore.service.CartService;
import com.bookstore.onlinebookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class OrderController {
    private final CartService cartService;
    private final OrderRepository orderRepository;
    private final UserService userService;

    @PostMapping("/checkout/process")
    public String processOrder(@RequestParam String address,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());

        Order order = Order.builder()
                .user(user)
                .totalAmount(cartService.getTotal())
                .status("COMPLETED")
                .shippingAddress(address)
                .build();

        order.setItems(cartService.getItems().stream()
                .map(item -> OrderItem.builder()
                        .order(order)
                        .book(item.getBook())
                        .quantity(item.getQuantity())
                        .priceAtPurchase(item.getBook().getPrice())
                        .build())
                .collect(Collectors.toList()));

        orderRepository.save(order);
        cartService.clear();

        return "redirect:/orders/success?id=" + order.getId();
    }

    @GetMapping("/orders/success")
    public String orderSuccess(@RequestParam Long id, Model model) {
        Order order = orderRepository.findById(id).orElseThrow();
        model.addAttribute("order", order);
        return "orders/success";
    }

    @GetMapping("/orders")
    public String myOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("orders", orderRepository.findByUserId(user.getId()));
        return "orders/list";
    }
}
