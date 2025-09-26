package com.example.User.service;

import com.example.User.entity.User;

import java.util.List;

public interface UserService {


    User registerAdmin(User user);
    User register(User user);
    List<User> getAllUser();
    User getUserById(Long id);
    User updateUser(Long id, User updatedUser);
    String deleteUser(Long id);


}
