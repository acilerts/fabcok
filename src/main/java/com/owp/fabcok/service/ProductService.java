package com.owp.fabcok.service;

import com.owp.fabcok.model.Product;
import com.owp.fabcok.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public List<Product> getActiveDiscountProducts() {
        return productRepository.findActiveDiscountProducts();
    }

    public List<Product> searchProducts(String name, Long categoryId, String factoryName, Double minPrice, Double maxPrice, Integer minQuantity, String code, String sortBy, String sortDir) {
        List<Product> products = productRepository.searchProducts(name, categoryId, factoryName, minPrice, maxPrice, minQuantity, code);

        Comparator<Product> comparator = switch (sortBy != null ? sortBy : "") {
            case "name" -> Comparator.comparing(Product::getName);
            case "price" -> Comparator.comparing(Product::getPrice);
            case "factory"  -> Comparator.comparing(p -> p.getFactory().getName());
            case "category"  -> Comparator.comparing(p -> p.getCategory().getName());
            case "quantity" -> Comparator.comparing(Product::getStockQuantity);
            default -> Comparator.comparing(Product::getName);
        };

        if ("desc".equals(sortDir)) {
            comparator = comparator.reversed();
        }

        return products.stream().sorted(comparator).toList();

    }

    public Product getById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Proizvod nije pronadjen"));
    }

    public List<Product> getSimilarProducts(Long categoryId, Long productId) {
        return productRepository.findByCategoryIdAndIdNot(categoryId, productId);
    }

    public double getEffectivePrice(Product product) {
        if (product.getDiscountPercent() != null
                && product.getDiscountValidUntil() != null
                && product.getDiscountValidUntil().isAfter(java.time.LocalDateTime.now())) {
            return product.getPrice() * (1 - product.getDiscountPercent() / 100);
        }

        return product.getPrice();
    }

    public boolean hasActiveDiscount(Product product) {
        return product.getDiscountPercent() != null
                && product.getDiscountValidUntil() != null
                && product.getDiscountValidUntil().isAfter(java.time.LocalDateTime.now());
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public void save(Product product) {
        productRepository.save(product);
    }

    public void update(Long id, Product updated) {
        Product product = getById(id);
        product.setCode(updated.getCode());
        product.setName(updated.getName());
        product.setDescription(updated.getDescription());
        product.setFactory(updated.getFactory());
        product.setPrice(updated.getPrice());
        product.setStockQuantity(updated.getStockQuantity());
        product.setCategory(updated.getCategory());
        if (updated.getImagePath() != null) {
            product.setImagePath(updated.getImagePath());
        }
        productRepository.save(product);
    }

    public void delete(Long id) {
        if (productRepository.existsInOrders(id)) {
            throw new RuntimeException("Ne mozete obrisati proizvod koji je deo neke porudzbine");
        }
        productRepository.deleteById(id);
    }

    public void setDiscount(Long id, Double discountPercent, LocalDateTime validUntil) {
        Product product = getById(id);
        product.setDiscountPercent(discountPercent);
        product.setDiscountValidUntil(validUntil);
        productRepository.save(product);
    }

    public void removeDiscount(Long id) {
        Product product = getById(id);
        product.setDiscountPercent(null);
        product.setDiscountValidUntil(null);
        productRepository.save(product);
    }

}
