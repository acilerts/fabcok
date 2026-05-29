package com.owp.fabcok.model;

import com.owp.fabcok.model.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Korisnicko ime je obavezno")
    private String username;

    @Column(nullable = false)
    @NotBlank(message = "Lozinka je obavezna")
    private String password;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Email je obavezan")
    @Email(message = "Email nije ispravan")
    private String email;

    @Column(nullable = false)
    @NotBlank(message = "Ime je obavezno")
    private String firstName;

    @Column(nullable = false)
    @NotBlank(message = "Prezime je obavezno")
    private String lastName;

    @Column(nullable = false)
    @NotNull(message = "Datum rodjenja je obavezan")
    @Past(message = "Datum rodjenja mora biti u proslosti")
    private LocalDate dateOfBirth;

    //  Automatsko postavljanje pri registraciji
    @Column(nullable = false)
    private LocalDateTime registrationDateTime;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(nullable = false)
    private boolean blocked = false;
}
