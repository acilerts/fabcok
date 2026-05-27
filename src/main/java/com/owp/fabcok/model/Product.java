package com.owp.fabcok.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //  Jedinstvena oznaka - odvojeno od id-ja
    @Column(nullable = false, unique = true)
    @NotBlank(message = "Oznaka je obavezna")
    private String code;

    @Column(nullable = false)
    @NotBlank(message = "Naziv je obavezan")
    private String name;

    @Column(length = 1000)
    private String description;

    @ManyToOne
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    @Column(nullable = false)
    @NotNull(message = "Cena je obavezna")
    @Positive(message = "Cena mora biti pozitivna")
    private Double price;

    private String imagePath;

    //  Kolicina na skladistu
    @Column(nullable = false)
    @NotNull(message = "Kolicina je obavezna")
    @PositiveOrZero(message = "Kolicina ne moze biti negativna")
    private Integer stockQuantity;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    //  Akcija
    private Double discountPercent;
    private LocalDateTime discountValidUntil;
}
