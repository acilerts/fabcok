package com.owp.fabcok.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "factories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Factory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "Naziv je obavezan")
    private String name;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "PIB je obavezan")
    private String pib;

    //  Mnogo fabrika moze biti na jednoj lokaciji
    @ManyToOne
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    //  Putanja do slike (naziv fajla)
    private String imagePath;
}
