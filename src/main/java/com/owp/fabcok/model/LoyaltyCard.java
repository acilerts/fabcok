package com.owp.fabcok.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "loyalty_cards")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltyCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //  Svaki korisnik ima najvise jednu karticu
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private Integer points = 0;

    @Column(nullable = false)
    private Double discountPercent = 0.0;
}
