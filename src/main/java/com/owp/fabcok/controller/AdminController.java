package com.owp.fabcok.controller;

import com.owp.fabcok.model.*;
import com.owp.fabcok.model.enums.Role;
import com.owp.fabcok.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final LoyaltyCardService loyaltyCardService;
    private final UserService userService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final LocationService locationService;
    private final OrderService orderService;
    private final FactoryService factoryService;

    private final AddonService addonService;
    private final PackagingService packagingService;
    private final BoxShapeService boxShapeService;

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

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String username,
                        @RequestParam(required = false) Role role,
                        @RequestParam(required = false, defaultValue = "username") String sortBy,
                        @RequestParam(required = false, defaultValue = "asc") String sortDir,
                        Model model, Sort sort) {
        List<User> users = userService.searchUsers(username, role);

        users = users.stream().sorted((a, b) -> {
            int cmp = switch (sortBy) {
                case "role" -> a.getRole().name().compareTo(b.getRole().name());
                default -> a.getUsername().compareTo(b.getUsername());
            };
            return "desc".equals(sortDir) ? -cmp : cmp;
        }).toList();

        model.addAttribute("users", users);
        model.addAttribute("roles", role);
        model.addAttribute("paramUsername", username);
        model.addAttribute("paramRole", role);
        model.addAttribute("paramSortBy", sortBy);
        model.addAttribute("paramSortDir", sortDir);
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle-block")
    public String toggleBlock(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleBlock(id);
            redirectAttributes.addFlashAttribute("successMessage", "Status korisnika promenjen.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", productService.getAll());
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        model.addAttribute("factories", factoryService.getAll());
        return "admin/product-form";
    }

    @PostMapping("/products/new")
    public String createProduct(@ModelAttribute Product product, RedirectAttributes redirectAttributes) {
        try {
            productService.save(product);
            redirectAttributes.addFlashAttribute("successMessage", "Proizvod uspesno kreiran!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/products/{id}/edit")
    public String editProductForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getById(id));
        model.addAttribute("categories", categoryService.getAll());
        model.addAttribute("factories", factoryService.getAll());
        return "admin/product-form";
    }

    @PostMapping("/products/{id}/edit")
    public String updateProduct(@PathVariable Long id,
                                @ModelAttribute Product product,
                                RedirectAttributes redirectAttributes) {
        try {
            productService.update(id, product);
            redirectAttributes.addFlashAttribute("successMessage", "Proizvod uspesno azuriran!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Proizvod obrisan.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/actions")
    public String actionsPage(Model model) {
        model.addAttribute("products", productService.getAll());
        return "admin/actions";
    }

    @PostMapping("/actions/{id}/set")
    @ResponseBody
    public String setDiscount(@PathVariable Long id,
                              @RequestParam Double discountPercent,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                              LocalDateTime validUntil) {
        try {
            productService.setDiscount(id, discountPercent, validUntil);
            return "ok";
        } catch (Exception e) {
            return "error:" + e.getMessage();
        }
    }

    @PostMapping("/actions/{id}/remove")
    @ResponseBody
    public String removeDiscount(@PathVariable Long id) {
        try {
            productService.removeDiscount(id);
            return "ok";
        } catch (Exception e) {
            return "error:" + e.getMessage();
        }
    }

    @GetMapping("/factories")
    public String factories(Model model) {
        model.addAttribute("factories", factoryService.getAll());
        return "admin/factories";
    }

    @GetMapping("/factories/new")
    public String newFactoryForm(Model model) {
        model.addAttribute("factory", new Factory());
        model.addAttribute("locations", locationService.getAll());
        return "admin/factory-form";
    }

    @PostMapping("/factories/new")
    public String createFactory(@ModelAttribute Factory factory, RedirectAttributes redirectAttributes) {
        factoryService.save(factory);
        redirectAttributes.addFlashAttribute("successMessage", "Fabrika uspesno kreirana!");
        return "redirect:/admin/factories";
    }

    @GetMapping("/factories/{id}/edit")
    public String editFactoryForm(@PathVariable Long id, Model model) {
        model.addAttribute("factory", factoryService.getById(id));
        model.addAttribute("locations", locationService.getAll());
        return "admin/factory-form";
    }

    @PostMapping("/factories/{id}/edit")
    public String updateFactory(@PathVariable Long id,
                                @ModelAttribute Factory factory,
                                RedirectAttributes redirectAttributes) {
        factoryService.update(id, factory);
        redirectAttributes.addFlashAttribute("successMessage", "Fabrika azurirana!");
        return "redirect:/admin/factories";
    }

    @PostMapping("/factories/{id}/delete")
    public String deleteFactory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            factoryService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Fabrika obrisana.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/factories";
    }

    @GetMapping("/locations")
    public String locations(Model model) {
        model.addAttribute("locations", locationService.getAll());
        return "admin/locations";
    }

    @GetMapping("/locations/new")
    public String newLocationForm(Model model) {
        model.addAttribute("location", new Location());
        return "admin/location-form";
    }

    @PostMapping("/locations/new")
    public String createLocation(@ModelAttribute Location location, RedirectAttributes redirectAttributes) {
        locationService.save(location);
        redirectAttributes.addFlashAttribute("successMessage", "Lokacija kreirana!");
        return "redirect:/admin/locations";
    }

    @GetMapping("/locations/{id}/edit")
    public String editLocationForm(@PathVariable Long id, Model model) {
        model.addAttribute("location", locationService.getById(id));
        return "admin/location-form";
    }

    @PostMapping("/locations/{id}/edit")
    public String updateLocation(@PathVariable Long id,
                                 @ModelAttribute Location location,
                                 RedirectAttributes redirectAttributes) {
        locationService.update(id, location);
        redirectAttributes.addFlashAttribute("successMessage", "Lokacija azurirana!");
        return "redirect:/admin/locations";
    }

    @PostMapping("/locations/{id}/delete")
    public String deleteLocation(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            locationService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Lokacija obrisana.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/locations";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categoryService.getAll());
        return "admin/categories";
    }

    @GetMapping("/categories/new")
    public String newCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category-form";
    }

    @PostMapping("/categories/new")
    public String createCategory(@ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("successMessage", "Kategorija kreirana!");
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/{id}/edit")
    public String editCategoryForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.getById(id));
        return "admin/category-form";
    }

    @PostMapping("/categories/{id}/edit")
    public String updateCategory(@PathVariable Long id,
                                 @ModelAttribute Category category,
                                 RedirectAttributes redirectAttributes) {
        categoryService.update(id, category.getName(), category.getDescription());
        redirectAttributes.addFlashAttribute("successMessage", "Kategorija azurirana!");
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Kategorija obrisana.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        return "admin/reports";
    }

    @GetMapping("/reports/search")
    public String reportsSearch(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) String from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) String to,
            @RequestParam(required = false, defaultValue = "date") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortDir,
            Model model) {

        LocalDateTime fromDt = LocalDateTime.parse(from + "T00:00:00");
        LocalDateTime toDt = LocalDateTime.parse(to + "T23:59:59");

        List<Order> orders = orderService.getOrdersInRange(fromDt, toDt);

        // Sortiranje
        orders = orders.stream().sorted((a, b) -> {
            int cmp = switch (sortBy) {
                case "total" -> Double.compare(a.getTotalPrice(), b.getTotalPrice());
                case "items" -> Integer.compare(a.getItems().size(), b.getItems().size());
                default -> a.getCreatedDateTime().compareTo(b.getCreatedDateTime());
            };
            return "desc".equals(sortDir) ? -cmp : cmp;
        }).toList();

        double grandTotal = orders.stream().mapToDouble(Order::getTotalPrice).sum();
        int grandQuantity = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .mapToInt(OrderItem::getQuantity)
                .sum();

        model.addAttribute("orders", orders);
        model.addAttribute("grandTotal", grandTotal);
        model.addAttribute("grandQuantity", grandQuantity);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("paramSortBy", sortBy);
        model.addAttribute("paramSortDir", sortDir);
        return "admin/reports";
    }

    @GetMapping("/addons")
    public String addons(Model model) {
        model.addAttribute("addons", addonService.getAll());
        return "admin/addons";
    }

    @PostMapping("/addons/new")
    public String createAddon(@RequestParam String name, @RequestParam Double price, RedirectAttributes redirectAttributes) {
        com.owp.fabcok.model.Addon addon = new com.owp.fabcok.model.Addon();
        addon.setName(name);
        addon.setPrice(price);
        addonService.save(addon);
        redirectAttributes.addFlashAttribute("successMessage", "Dodatak kreiran!");
        return "redirect:/admin/addons";
    }

    @PostMapping("/addons/{id}/edit")
    public String updateAddon(@PathVariable Long id,
                              @RequestParam String name,
                              @RequestParam Double price,
                              RedirectAttributes ra) {
        addonService.update(id, name, price);
        ra.addFlashAttribute("successMessage", "Dodatak azuriran!");
        return "redirect:/admin/addons";
    }

    @PostMapping("/addons/{id}/delete")
    public String deleteAddon(@PathVariable Long id, RedirectAttributes ra) {
        addonService.delete(id);
        ra.addFlashAttribute("successMessage", "Dodatak obrisan.");
        return "redirect:/admin/addons";
    }

    @GetMapping("/packagings")
    public String packagings(Model model) {
        model.addAttribute("packagings", packagingService.getAll());
        return "admin/packagings";
    }

    @PostMapping("/packagings/new")
    public String createPackaging(@RequestParam String name,
                                  @RequestParam Double price,
                                  RedirectAttributes ra) {
        com.owp.fabcok.model.Packaging p = new com.owp.fabcok.model.Packaging();
        p.setName(name);
        p.setPrice(price);
        packagingService.save(p);
        ra.addFlashAttribute("successMessage", "Pakovanje kreirano!");
        return "redirect:/admin/packagings";
    }

    @PostMapping("/packagings/{id}/edit")
    public String updatePackaging(@PathVariable Long id,
                                  @RequestParam String name,
                                  @RequestParam Double price,
                                  RedirectAttributes ra) {
        packagingService.update(id, name, price);
        ra.addFlashAttribute("successMessage", "Pakovanje azurirano!");
        return "redirect:/admin/packagings";
    }

    @PostMapping("/packagings/{id}/delete")
    public String deletePackaging(@PathVariable Long id, RedirectAttributes ra) {
        packagingService.delete(id);
        ra.addFlashAttribute("successMessage", "Pakovanje obrisano.");
        return "redirect:/admin/packagings";
    }

    @GetMapping("/box-shapes")
    public String boxShapes(Model model) {
        model.addAttribute("boxShapes", boxShapeService.getAll());
        return "admin/box-shapes";
    }

    @GetMapping("/box-shapes/new")
    public String newBoxShapeForm(Model model) {
        model.addAttribute("boxShape", new com.owp.fabcok.model.BoxShape());
        return "admin/box-shape-form";
    }

    @PostMapping("/box-shapes/new")
    public String createBoxShape(@ModelAttribute com.owp.fabcok.model.BoxShape boxShape,
                                 RedirectAttributes ra) {
        boxShapeService.save(boxShape);
        ra.addFlashAttribute("successMessage", "Oblik seta kreiran!");
        return "redirect:/admin/box-shapes";
    }

    @GetMapping("/box-shapes/{id}/edit")
    public String editBoxShapeForm(@PathVariable Long id, Model model) {
        model.addAttribute("boxShape", boxShapeService.getById(id));
        return "admin/box-shape-form";
    }

    @PostMapping("/box-shapes/{id}/edit")
    public String updateBoxShape(@PathVariable Long id,
                                 @ModelAttribute com.owp.fabcok.model.BoxShape boxShape,
                                 RedirectAttributes ra) {
        boxShapeService.update(id, boxShape);
        ra.addFlashAttribute("successMessage", "Oblik seta azuriran!");
        return "redirect:/admin/box-shapes";
    }

    @PostMapping("/box-shapes/{id}/delete")
    public String deleteBoxShape(@PathVariable Long id, RedirectAttributes ra) {
        try {
            boxShapeService.delete(id);
            ra.addFlashAttribute("successMessage", "Oblik seta obrisan.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/box-shapes";
    }

}
