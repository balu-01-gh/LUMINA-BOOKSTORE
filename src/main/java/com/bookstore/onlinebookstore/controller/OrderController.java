package com.bookstore.onlinebookstore.controller;

import com.bookstore.onlinebookstore.entity.Order;
import com.bookstore.onlinebookstore.entity.User;
import com.bookstore.onlinebookstore.service.CartService;
import com.bookstore.onlinebookstore.service.OrderService;
import com.bookstore.onlinebookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class OrderController {
    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;

    @PostMapping("/checkout/process")
    public String processOrder(@RequestParam String fullName,
            @RequestParam String address,
            @RequestParam String city,
            @RequestParam String postalCode,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        Order order = orderService.placeDemoOrder(user, fullName, address, city, postalCode);
        cartService.clear();

        return "redirect:/orders/success?id=" + order.getId();
    }

    @GetMapping("/orders/success")
    public String orderSuccess(@RequestParam Long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        Order order = orderService.findOrderForUser(id, user.getId());
        model.addAttribute("order", order);
        return "orders/success";
    }

    @GetMapping("/orders")
    public String myOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("orders", orderService.findOrdersForUser(user.getId()));
        return "orders/list";
    }
}
