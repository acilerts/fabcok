package com.owp.fabcok.controller;

import com.owp.fabcok.model.User;
import com.owp.fabcok.service.UserService;
import com.owp.fabcok.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/wishlist")
@RequiredArgsConstructor
public class WishlistController {
    private final WishlistService wishlistService;
    private final UserService userService;

    @PostMapping("/add")
    public String addToWishlist(@RequestParam Long productId, @RequestParam(defaultValue = "/products") String redirectionTo, @AuthenticationPrincipal UserDetails userDetails, RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername());
        try {
            wishlistService.addToWishlist(user, productId);
            redirectAttributes.addFlashAttribute("successMessage", "Proizvod dodat u listu zelja!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:" +  redirectionTo;
    }

    @PostMapping("/remove")
    public String removeFromWishlist(@RequestParam Long wishlistItemId, @AuthenticationPrincipal UserDetails userDetails, RedirectAttributes redirectAttributes) {
        User  user = userService.findByUsername(userDetails.getUsername());
        try {
            wishlistService.removeFromWishlist(user, wishlistItemId);
            redirectAttributes.addFlashAttribute("successMessage", "Proizvod uklonjen iz liste zelja!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/profile";
    }

}
