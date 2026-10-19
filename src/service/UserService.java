package service;

import domain.User;

public interface UserService {
    void addUser(User user);
    User removeUser(Long id);
    Iterable<User> getAllUsers();
}