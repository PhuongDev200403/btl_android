package com.example.app_sellbooks.Admin;

public class ProductStat {
    private String id;
    private String name;
    private int soldQuantity;
    private double revenue;


    public ProductStat(String id, String name, int soldQuantity, double revenue) {
        this.id = id;
        this.name = name;
        this.soldQuantity = soldQuantity;
        this.revenue = revenue;

    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getSoldQuantity() { return soldQuantity; }
    public double getRevenue() { return revenue; }

    public void setSoldQuantity(int soldQuantity) { this.soldQuantity = soldQuantity; }
    public void setRevenue(double revenue) { this.revenue = revenue; }
}