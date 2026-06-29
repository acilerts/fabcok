package com.owp.fabcok.controller;

import com.owp.fabcok.model.Product;
import com.owp.fabcok.service.CategoryService;
import com.owp.fabcok.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public String listProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String factoryName,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer minQuantity,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String similarTo,
            @RequestParam(required = false, defaultValue = "name") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir,
            Authentication authentication,
            Model model) {

        List<Product> products;
        boolean isSearching = name != null || categoryId != null || factoryName != null || minPrice != null || maxPrice != null || minQuantity != null || code != null || similarTo != null;

        if (isSearching) {
            if (similarTo != null && !similarTo.isBlank()) {
                try {
                    Long productId = Long.parseLong(similarTo);
                    Product original = productService.getById(productId);
                    products = productService.getSimilarProducts(
                            original.getCategory().getId(), productId);
                    model.addAttribute("similarToProduct", original);
                } catch (Exception e) {
                    products = List.of();
                }
            } else {
                boolean isAdmin = authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                String codeParam = isAdmin ? "code" : null;

                products = productService.searchProducts(name, categoryId, factoryName, minPrice, maxPrice, minQuantity, codeParam, sortBy, sortDir);
            }
        } else {
            products = productService.getActiveDiscountProducts();
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.getAll());
        model.addAttribute("isSearching", isSearching);

        model.addAttribute("paramName", name);
        model.addAttribute("paramCategory", categoryId);
        model.addAttribute("paramFactoryName", factoryName);
        model.addAttribute("paramMinPrice", minPrice);
        model.addAttribute("paramMaxPrice", maxPrice);
        model.addAttribute("paramMinQuantity", minQuantity);
        model.addAttribute("paramCode", code);
        model.addAttribute("paramSortBy", sortBy);
        model.addAttribute("paramSortDir", sortDir);

        return "products/list";
    }

    @GetMapping("/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product product = productService.getById(id);
        List<Product> similarProducts = productService.getSimilarProducts(product.getCategory().getId(), id);

        model.addAttribute("product", product);
        model.addAttribute("similarProducts", similarProducts);
        model.addAttribute("effectivePrice", productService.getEffectivePrice(product));
        model.addAttribute("hasDiscount", productService.hasActiveDiscount(product));

        return "products/detail";
    }
}
