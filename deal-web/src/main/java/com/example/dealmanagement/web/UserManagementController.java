package com.example.dealmanagement.web;

import com.example.dealmanagement.domain.AppUser;
import com.example.dealmanagement.domain.UserRole;
import com.example.dealmanagement.persistence.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/users")
public class UserManagementController {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserManagementController(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", users.findAll());
        model.addAttribute("roles", UserRole.values());
        return "users";
    }

    @PostMapping
    public String create(@RequestParam("username") String username,
                         @RequestParam("password") String password,
                         @RequestParam("role") UserRole role) {
        if (username == null || username.isBlank() || password == null || password.length() < 8
                || role == null || users.existsByUsername(username.trim())) {
            throw new IllegalArgumentException("Enter a unique username, a password of at least 8 characters, and a role");
        }
        users.save(new AppUser(username.trim(), passwordEncoder.encode(password), role));
        return "redirect:/admin/users";
    }
}
