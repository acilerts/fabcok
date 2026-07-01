package com.owp.fabcok.controller;

import com.owp.fabcok.service.LoyaltyCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final LoyaltyCardService loyaltyCardService;

    @GetMapping("/loyalty-requests")
    public String loyaltyRequests(Model model) {
        model.addAttribute("requests", loyaltyCardService.getPendingRequests());
        return "admin/loyalty-requests";
    }

    @PostMapping("/loyalty-requests/{id}/approve")
    public String approveRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            loyaltyCardService.approveRequest(id);
            redirectAttributes.addFlashAttribute("successMessage", "Zahtev odobren!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/loyalty-requests";
    }

    @PostMapping("/loyalty-requests/{id}/reject")
    public String rejectRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            loyaltyCardService.rejectRequest(id);
            redirectAttributes.addFlashAttribute("successMessage", "Zahtev odbijen!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/loyalty-requests";
    }

}
