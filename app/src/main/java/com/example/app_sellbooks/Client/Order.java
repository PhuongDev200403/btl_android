package com.example.app_sellbooks.Client;

import java.util.Map;

public class Order {
    public String dateOrder;
    public String dateReceive;
    public String status;
    public int totalAmount;
    public String userId;
    public Map<String, Product> booklist; // key: bookId

    public Order() {} // Required for Firebase
}
