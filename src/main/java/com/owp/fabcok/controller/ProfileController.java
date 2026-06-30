package com.owp.fabcok.controller;

import com.owp.fabcok.model.Order;
import com.owp.fabcok.model.User;
import com.owp.fabcok.service.OrderService;
import com.owp.fabcok.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final UserService userService;
    private final OrderService orderService;

    @GetMapping
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        List<Order> orders = orderService.getUserOrders(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("orders", orders);

        return "profile/profile";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        Order order = orderService.getById(id);

        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Nemate pristup ovoj porudzbini");
        }

        model.addAttribute("order", order);
        return "profile/order-detail";
    }

}
