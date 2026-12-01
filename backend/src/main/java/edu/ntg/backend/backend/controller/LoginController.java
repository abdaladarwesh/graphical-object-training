package edu.ntg.backend.backend.controller;

import edu.ntg.backend.backend.dto.LoginRequest;
import edu.ntg.backend.backend.dto.LoginResponse;
import edu.ntg.backend.backend.dto.NTGError;
import edu.ntg.backend.backend.dto.User;
import edu.ntg.backend.backend.framwork.database.ConnectionManager;
import edu.ntg.backend.backend.framwork.database.NTGConnection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/login")
public class LoginController {

    @Autowired
    private ConnectionManager connectionManager;

    @PostMapping
    public LoginResponse login(@RequestBody LoginRequest request) {

        NTGConnection conn = connectionManager.getConnection();
        try {
            ResultSet result = conn.getStatement().executeQuery(buildFetchSQLForLogin(request));
            LoginResponse re;
            if (result.next()) {
                re = new LoginResponse(result.getString("user_name"), "2837192837198371983127",
                        result.getString("email"), null);
            } else {
                re = new LoginResponse(null, null, null, new NTGError("404", "Login failed please try again"));
            }

            return re;
        } catch (Exception ex) {
            ex.printStackTrace();
            System.out.println(ex);
            return new LoginResponse(null, null, null, new NTGError("404", "Login failed please try again"));
        } finally {
            connectionManager.freeResources(conn);
        }
    }


    private String buildFetchSQLForLogin(LoginRequest req) {
        return """
                select * from users where email like '""" + req.getUsername().split("@")[0].toLowerCase() + """
                '|| '@%' and password = '""" + req.getPassword() + "'";
    }

}
