package com.owp.fabcok.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "box_shapes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoxShape {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //  Na primer "4x3", "3x5"
    @Column(nullable = false)
    @NotBlank(message = "Naziv je obavezan")
    private String name;

    @Column(nullable = false)
    @NotNull
    @Positive
    private Integer rowCount;

    @Column(nullable = false)
    @NotNull
    @Positive
    private Integer columnCount;

    //  Osnovica
    @Column(nullable = false)
    @NotNull
    @Positive
    private Double basePrice;
}
