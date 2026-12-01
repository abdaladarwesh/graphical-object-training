package edu.ntg.backend.backend.dto;

import edu.ntg.backend.backend.framwork.database.NTGColumn;
import edu.ntg.backend.backend.framwork.database.NTGTable;

@NTGTable(name = "users")
public class User {
    @NTGColumn
    private long id;
    @NTGColumn(name = "user_name")
    private String userName;
    @NTGColumn
    private String password;
    @NTGColumn
    private String email;
    @NTGColumn(name = "full_name")
    private String fullName;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    
}
