package com.example.User.serviceimpl;
import com.example.User.entity.Role;
import com.example.User.entity.User;
import com.example.User.repository.UserRepository;
import com.example.User.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User registerAdmin(User user) {
        String currentUsername = getCurrentUsername();
        User creator = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Creator not found"));

        if (creator.getRole() != Role.SUPERADMIN) {
            throw new RuntimeException("Only SUPERADMIN can create ADMIN");
        }

        user.setRole(Role.ADMIN);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    // Register User
    @Override
    public User register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);
        return userRepository.save(user);
    }

    // Get all users
    @Override
    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    // Get user by id
    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // Update user

    @Override
    public User updateUser(Long id, User user) {
        User existingUser = userRepository.findById(id).orElseThrow(() ->
                new RuntimeException("user not find with id:" + id));

        existingUser.setUsername(user.getUsername());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEmail(user.getEmail());
        existingUser.setRole(user.getRole());

        return userRepository.save(existingUser);
    }

    // Delete user

    @Override
    public String deleteUser(Long id)
    {
        userRepository.deleteById(id);
        return "user deleted successfully";
    }

    private String getCurrentUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }
}

