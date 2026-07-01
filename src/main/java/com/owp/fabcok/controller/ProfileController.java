package com.owp.fabcok.controller;

import com.owp.fabcok.model.Order;
import com.owp.fabcok.model.User;
import com.owp.fabcok.service.LoyaltyCardService;
import com.owp.fabcok.service.OrderService;
import com.owp.fabcok.service.UserService;
import com.owp.fabcok.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final UserService userService;
    private final OrderService orderService;
    private final LoyaltyCardService loyaltyCardService;
    private final WishlistService wishlistService;

    @GetMapping
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        List<Order> orders = orderService.getUserOrders(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("orders", orders);
        model.addAttribute("loyaltyCard", loyaltyCardService.getByUserId(user.getId()).orElse(null));
        model.addAttribute("hasPendingRequest", loyaltyCardService.hasPendingRequest(user.getId()));
        model.addAttribute("wishlistItems", wishlistService.getWishlist(user.getId()));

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

    @PostMapping("/loyalty-request")
    public String sendLoyaltyRequest(@AuthenticationPrincipal UserDetails userDetails, RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        try {
            loyaltyCardService.sendRequest(user);
            redirectAttributes.addFlashAttribute("successMessage", "Zahtev za loyalty karticu je uspesno poslat!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/profile";
    }

}
