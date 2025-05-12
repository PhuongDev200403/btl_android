package com.example.app_sellbooks.Client;

import android.os.Parcel;
import android.os.Parcelable;

public class Books implements Parcelable {
    private String book_id;
    private String title;
    private String description;
    private int quantity;
    private double price;
    private String imageUrl;
    private boolean check;

    public Books() {
    }

    public Books(String book_id, String title, String description, int quantity, double price, String imageUrl) {
        this.book_id = book_id;
        this.title = title;
        this.description = description;
        this.quantity = quantity;
        this.price = price;
        this.imageUrl = imageUrl;
        this.check = false;
    }

    // Getter & Setter
    public String getBook_id() { return book_id; }
    public void setBook_id(String book_id) { this.book_id = book_id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isCheck() { return check; }
    public void setCheck(boolean check) { this.check = check; }

    // Parcelable constructor
    protected Books(Parcel in) {
        book_id = in.readString();
        title = in.readString();
        description = in.readString();
        quantity = in.readInt();
        price = in.readDouble();
        imageUrl = in.readString();
        check = in.readByte() != 0; // boolean -> byte
    }

    // writeToParcel
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(book_id);
        dest.writeString(title);
        dest.writeString(description);
        dest.writeInt(quantity);
        dest.writeDouble(price);
        dest.writeString(imageUrl);
        dest.writeByte((byte) (check ? 1 : 0));
    }

    // describeContents
    @Override
    public int describeContents() {
        return 0;
    }

    // Parcelable.Creator
    public static final Creator<Books> CREATOR = new Creator<Books>() {
        @Override
        public Books createFromParcel(Parcel in) {
            return new Books(in);
        }

        @Override
        public Books[] newArray(int size) {
            return new Books[size];
        }
    };
}
