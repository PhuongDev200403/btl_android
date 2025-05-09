package com.example.app_sellbooks.Client;

import java.util.HashMap;

public class Carts {
    private String userId;
    private HashMap<String,Books> booklist;

    public Carts() {
    }

    public Carts(String userId, HashMap<String, Books> booklist) {
        this.userId = userId;
        this.booklist = booklist;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public HashMap<String, Books> getBooklist() {
        return booklist;
    }

    public void setBooklist(HashMap<String, Books> booklist) {
        this.booklist = booklist;
    }
}
