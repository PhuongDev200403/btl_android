package com.example.app_sellbooks.Client;

public class Books {
    private int Book_image;
    private  String Book_Name;
    private  Double Book_Price;
    private int Book_quantity;

    public int getBook_image() {
        return Book_image;
    }

    public void setBook_image(int book_image) {
        Book_image = book_image;
    }

    public String getBook_Name() {
        return Book_Name;
    }

    public void setBook_Name(String book_Name) {
        Book_Name = book_Name;
    }

    public Double getBook_Price() {
        return Book_Price;
    }

    public void setBook_Price(Double book_Price) {
        Book_Price = book_Price;
    }

    public int getBook_quantity() {
        return Book_quantity;
    }

    public void setBook_quantity(int book_quanlity) {
        Book_quantity = book_quanlity;
    }

    public Books() {
    }

    public Books(int book_image, String book_Name, Double book_Price, int book_quantity) {
        Book_image = book_image;
        Book_Name = book_Name;
        Book_Price = book_Price;
        Book_quantity = book_quantity;
    }
}
