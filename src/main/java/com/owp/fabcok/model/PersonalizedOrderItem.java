package com.owp.fabcok.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "personalized_order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonalizedOrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToMany
    @JoinTable(name = "personalized_item_addons", joinColumns = @JoinColumn(name = "personalized_item_id"), inverseJoinColumns = @JoinColumn(name = "addon_id"))
    private List<Addon> addons;

    @ManyToOne
    @JoinColumn(name = "packaging_id")
    private Packaging packaging;

    @Column(length = 500)
    private String personalMessage;

    @Column(nullable = false)
    private Double totalPrice;
}
