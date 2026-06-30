package com.owp.fabcok.controller;

import com.owp.fabcok.model.CartItem;
import com.owp.fabcok.model.User;
import com.owp.fabcok.service.CartService;
import com.owp.fabcok.service.LoyaltyCardService;
import com.owp.fabcok.service.OrderService;
import com.owp.fabcok.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserService userService;
    private final OrderService orderService;
    private final LoyaltyCardService loyaltyCardService;

    @GetMapping
    public String viewCart(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        List<CartItem> items = cartService.getCartItems(user);
        double total = cartService.getCartTotal(items);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", total);
        return "cart/cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        cartService.addToCart(user, productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String updateQuantity(@RequestParam Long cartItemId,
                                 @RequestParam int quantity,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        cartService.updateQuantity(user, cartItemId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long cartItemId,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        cartService.removeFromCart(user, cartItemId);
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkoutPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        List<CartItem> items = cartService.getCartItems(user);

        if (items.isEmpty()) {
            return "redirect:/cart";
        }

        double total = cartService.getCartTotal(items);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", total);
        model.addAttribute("loyaltyCard", loyaltyCardService.getByUserId(user.getId()).orElse(null));

        return "cart/checkout";
    }

    @PostMapping("/checkout")
    public String processCheckout(@RequestParam(defaultValue = "0") int pointsToUse, @AuthenticationPrincipal UserDetails userDetails, RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());

        try {
            var order = orderService.checkout(user, pointsToUse);
            redirectAttributes.addFlashAttribute("successMessage", "Kupovina uspesna!");
            return "redirect:/profile/orders/" + order.getId();
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart/checkout";
        }

    }

}