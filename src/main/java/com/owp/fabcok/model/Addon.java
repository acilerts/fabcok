package com.owp.fabcok.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.swing.*;

@Entity
@Table(name = "addons")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Addon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "Naziv je obavezan")
    private String name;

    @Column(nullable = false)
    @NotNull(message = "Cena je obavezna")
    @Positive(message = "Cena mora biti pozitivna")
    private Double price;
}
