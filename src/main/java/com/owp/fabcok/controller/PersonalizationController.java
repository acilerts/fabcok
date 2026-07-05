package com.owp.fabcok.controller;

import com.owp.fabcok.model.User;
import com.owp.fabcok.repository.CartItemRepository;
import com.owp.fabcok.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/personalize")
@RequiredArgsConstructor
public class PersonalizationController {

    private final PersonalizationService personalizationService;
    private final ProductService productService;
    private final AddonService addonService;
    private final PackagingService packagingService;
    private final UserService userService;
    private final CartItemRepository cartItemRepository;

    @GetMapping("/{productId}")
    public String personalizePage(@PathVariable Long productId, Model model) {
        model.addAttribute("product", productService.getById(productId));
        model.addAttribute("addons", addonService.getAll());
        model.addAttribute("packagings", packagingService.getAll());
        return "personalize/form";
    }

    @PostMapping("/{productId}")
    public String submitPersonalization(
            @PathVariable Long productId,
            @RequestParam(required = false) List<Long> addonIds,
            @RequestParam(required = false) Long packagingId,
            @RequestParam(required = false) String personalMessage,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes ra) {

        User user = userService.findByUsername(userDetails.getUsername());
        try {
            personalizationService.addPersonalizedToCart(
                    user, productId, addonIds, packagingId,
                    personalMessage, cartItemRepository);
            ra.addFlashAttribute("successMessage",
                    "Personalizovani proizvod dodat u korpu!");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cart";
    }
}