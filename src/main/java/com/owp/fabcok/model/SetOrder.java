package com.owp.fabcok.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "set_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SetOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "box_shape_id", nullable = false)
    private BoxShape boxShape;

    @ElementCollection
    @CollectionTable(name = "set_order_slots",
            joinColumns = @JoinColumn(name = "set_order_id"))
    @OrderColumn(name = "slot_index")
    @Column(name = "product_id")
    private List<Long> productIds;

    @Column(nullable = false)
    private Double totalPrice;

    @Column(nullable = false)
    private LocalDateTime createdDateTime;

}
