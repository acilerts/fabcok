package com.owp.fabcok.repository;

import com.owp.fabcok.model.User;
import com.owp.fabcok.model.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    //  Trazenje po korisnickom imenu / mejlu / ulozi
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByRole(Role role);

    //  Pretraga - po korisnickom imenu koje sadrzi string
    List<User> findByUsernameContainingIgnoreCase(String username);

    //  Kombinovana pretraga - po korisnickom imenu i ulozi
    List<User> findByUsernameContainingIgnoreCaseAndRole(String username,Role role);

    //  Provera da li postoji korisnik sa datim korisnickim imenom / mejlom
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
