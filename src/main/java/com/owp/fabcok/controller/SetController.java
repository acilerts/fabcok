package com.owp.fabcok.controller;

import com.owp.fabcok.model.BoxShape;
import com.owp.fabcok.model.User;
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
@RequestMapping("/sets")
@RequiredArgsConstructor
public class SetController {

    private final SetService setService;
    private final BoxShapeService boxShapeService;
    private final ProductService productService;
    private final UserService userService;

    @GetMapping
    public String choosebox(Model model) {
        model.addAttribute("boxShapes", boxShapeService.getAll());
        return "sets/choose-shape";
    }

    @GetMapping("/{boxShapeId}/fill")
    public String fillSlots(@PathVariable Long boxShapeId, Model model) {
        BoxShape boxShape = boxShapeService.getById(boxShapeId);
        model.addAttribute("boxShape", boxShape);
        model.addAttribute("products", productService.getAll());
        model.addAttribute("totalSlots",
                boxShape.getRowCount() * boxShape.getColumnCount());
        return "sets/fill-slots";
    }

    @PostMapping("/{boxShapeId}/create")
    public String createSet(@PathVariable Long boxShapeId,
                            @RequestParam List<Long> productIds,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes ra) {
        User user = userService.findByUsername(userDetails.getUsername());
        try {
            setService.createSet(user, boxShapeId, productIds);
            ra.addFlashAttribute("successMessage", "Set uspesno kreiran!");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/profile";
    }
}