package com.owp.fabcok.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    //  Jedna porudzbina ima vise stavki
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;

    @Column(nullable = false)
    private LocalDateTime createdDateTime;

    @Column(nullable = false)
    private Double totalPrice;

    //  Koliko bodova je iskorisceno pri kupovini
    private Integer pointsUsed = 0;

    // Ukupna količina svih stavki
    public int getTotalQuantity() {
        if (items == null) return 0;
        return items.stream().mapToInt(OrderItem::getQuantity).sum();
    }

    // Broj različitih proizvoda
    public long getDistinctProductCount() {
        if (items == null) return 0;
        return items.stream().map(i -> i.getProduct().getId()).distinct().count();
    }
}
