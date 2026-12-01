package edu.ntg.backend.backend.controller;

import edu.ntg.backend.backend.dto.Department;
import edu.ntg.backend.backend.framwork.database.ListOperation;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import edu.ntg.backend.backend.dto.User;
import edu.ntg.backend.backend.framwork.database.ConnectionManager;
import edu.ntg.backend.backend.framwork.database.NTGConnection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.InvocationTargetException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserOperations {
    @Autowired
    private ListOperation listOperation;



    @GetMapping
    public List<User> getUsers() throws SQLException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchMethodException {
        return (List<User>) listOperation.getList(User.class);

    }

    @GetMapping("departments")
    public List<Department> getDepartments() throws SQLException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchMethodException {
        return (List<Department>) listOperation.getList(Department.class);
    }

    @PostMapping
    public User saveUser(@RequestBody User user) throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException, InstantiationException {
        return listOperation.save(user, User.class);
    }

    @PutMapping
    public User updateUser(@RequestBody User user) throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        return listOperation.update(user, User.class);
    }


}
