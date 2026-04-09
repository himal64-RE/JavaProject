package com.example.pms.dao;

import com.example.pms.model.User;


public interface IUserDAO {
    boolean registerUser(User user);
    User    loginUser(String username, String hashedPassword);
    boolean usernameExists(String username);
}
