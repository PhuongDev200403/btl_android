package com.example.app_sellbooks.Admin;

public class Account {
    private String user_id;
    private String name_User;
    private String email;
    private String password;
    private String phone;

    public Account() {
    }

    public Account(String name_User, String email, String password, String phone) {
        this.name_User = name_User;
        this.email = email;
        this.password = password;
        this.phone = phone;
    }

    public String getName_User() {
        return name_User;
    }

    public void setName_User(String name_User) {
        this.name_User = name_User;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }
}