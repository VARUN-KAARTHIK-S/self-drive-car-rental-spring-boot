package com.selfdriving.server.controller;

import com.selfdriving.server.model.User;
import com.selfdriving.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping("/partners")
    public List<User> getPartners() {
        return userRepository.findByRole(User.Role.partner);
    }

    @GetMapping("/customers")
    public List<User> getCustomers() {
        return userRepository.findByRole(User.Role.customer);
    }
}
