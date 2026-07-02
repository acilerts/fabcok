package com.owp.fabcok.repository;

import com.owp.fabcok.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {
    //  Trazenje po oznaci
    Optional<Product> findByCode(String code);

    //  Proizvodi na akciji gde snizenje nije null i datum nije istekao
    @Query("SELECT p FROM Product p WHERE p.discountPercent IS NOT NULL and p.discountValidUntil > CURRENT_TIMESTAMP")
    List<Product> findActiveDiscountProducts();

    //  Kombinovana pretraga - svi parametri su opcioni
    @Query("SELECT p FROM Product p WHERE (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND (:categoryId IS NULL OR p.category.id = :categoryId) AND (:factoryName IS NULL OR LOWER(p.factory.name) LIKE LOWER(CONCAT('%', :factoryName, '%'))) AND (:minPrice IS NULL OR p.price >= :minPrice) AND (:maxPrice IS NULL OR p.price <= :maxPrice) AND (:minQuantity IS NULL OR p.stockQuantity >= :minQuantity) AND(:code IS NULL OR p.code = :code)")
    List<Product> searchProducts(@Param("name") String name, @Param("categoryId") Long categoryId, @Param("factoryName") String factoryName, @Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice, @Param("minQuantity") Integer minQuantity, @Param("code") String code);

    List<Product> findByCategoryIdAndIdNot(Long categoryId, Long productId);

    //  Provera da li postoji kupovina sa ovim proizvodom (zbog brisanja)
    @Query("SELECT COUNT(oi) > 0 FROM OrderItem oi WHERE oi.product.id = :productId")
    boolean existsInOrders(@Param("productId") Long productId);

}
