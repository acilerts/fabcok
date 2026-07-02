package com.owp.fabcok.service;

import com.owp.fabcok.dto.RegisterDto;
import com.owp.fabcok.model.User;
import com.owp.fabcok.model.enums.Role;
import com.owp.fabcok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public void register(RegisterDto dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setDateOfBirth(dto.getDateOfBirth());
        user.setRegistrationDateTime(LocalDateTime.now());
        user.setRole(Role.CUSTOMER);
        user.setBlocked(false);
        userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow();
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> searchUsers(String username, Role role) {
        if (username != null && !username.isBlank() && role != null) {
            return userRepository.findByUsernameContainingIgnoreCaseAndRole(username, role);
        } else if (username != null && !username.isBlank()) {
            return userRepository.findByUsernameContainingIgnoreCase(username);
        } else if (role != null) {
            return userRepository.findByRole(role);
        }
        return userRepository.findAll();
    }

    public User getById(Long id) {
        return userRepository.findById(id).orElseThrow();
    }

    public void toggleBlock(Long id) {
        User user = getById(id);
        if (user.getRole() == Role.ADMIN) {
            throw new RuntimeException("Ne mozete blokirati administratora");
        }
        user.setBlocked(!user.isBlocked());
        userRepository.save(user);
    }

    public void updateProfile(User user, String firstName, String lastName,
                              String email, LocalDate dateOfBirth) {
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setDateOfBirth(dateOfBirth);
        userRepository.save(user);
    }

    public void changePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

}
