package com.example.User.controller;

import com.example.User.dto.JwtResponse;
import com.example.User.entity.Role;
import com.example.User.entity.User;
import com.example.User.security.JwtUtil;
import com.example.User.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin("*")
public class UserController {

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody User user) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
        );
        UserDetails details = (UserDetails) auth.getPrincipal();
        String role = details.getAuthorities().iterator().next().getAuthority();
        String token = jwtUtil.generateToken(details.getUsername(), role);
        return ResponseEntity.ok(new JwtResponse(token));
    }

    @PostMapping("/admin")
    public ResponseEntity<User> createAdmin(@RequestBody User user) {
        return ResponseEntity.ok(userService.registerAdmin(user));
    }

    // User registration
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.register(user);
    }

    // USER: view own data
    @GetMapping("/user/{id}")
    @PreAuthorize("hasRole('USER')")
    public User getUser(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    //    USER : update own data
    @PutMapping("/user/{id}")
    @PreAuthorize("hasRole('USER')")
    public User updateUser(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }

//    USER : delete own data

    @DeleteMapping("/user/{id}")
    @PreAuthorize("hasRole('USER')")
    public String deleteUser(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user.getRole() == Role.USER) {
            userService.deleteUser(id);
            return "User deleted successfully" ;
        }
        return "Only users can be deleted by user id";
    }


    //     ADMIN: get all users

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAll() {
        return userService.getAllUser();
    }

    // ADMIN: user update

    @PutMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public User updateAdmin(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }


//        SUPERADMIN DELETE ADMIN ONLY

    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public String deleteAdmin(@PathVariable Long id) {
        User admin = userService.getUserById(id);
        if (admin.getRole() == Role.ADMIN) {
            userService.deleteUser(id);
            return "Admin deleted successfully";
        }
        return "Only Admins can be deleted by SuperAdmin";
    }
}
