package com.bodyweightplanner.dao;

import com.bodyweightplanner.model.User;

import java.sql.SQLException;
import java.util.List;

public interface UserDAO {
    void insert(User user) throws SQLException;
    User getById(int id) throws SQLException;
    List<User> getAll() throws SQLException;
    boolean update(User user) throws SQLException;
    boolean delete(int id) throws SQLException;
}