package com.example.app_sellbooks.Client;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;

public class Order implements Parcelable {
    private String dateOrder;
    private String dateReceive;
    private String status;
    private double totalAmount;
    private String paymentMethod;
    private String address;
    private List<Books> booklist;
    private String userId;

    public Order() {}

    public Order(String dateOrder, String dateReceive, String status,  String paymentMethod, String address,double totalAmount, List<Books> booklist, String userId) {
        this.dateOrder = dateOrder;
        this.dateReceive = dateReceive;
        this.status = status;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.address = address;
        this.booklist = booklist;
        this.userId = userId;
    }

    protected Order(Parcel in) {
        dateOrder = in.readString();
        dateReceive = in.readString();
        status = in.readString();
        paymentMethod = in.readString();
        address = in.readString();
        totalAmount = in.readDouble();
        booklist = new ArrayList<>();
        in.readTypedList(booklist, Books.CREATOR);
        userId = in.readString();
    }

    public static final Creator<Order> CREATOR = new Creator<Order>() {
        @Override
        public Order createFromParcel(Parcel in) {
            return new Order(in);
        }

        @Override
        public Order[] newArray(int size) {
            return new Order[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(dateOrder);
        dest.writeString(dateReceive);
        dest.writeString(status);
        dest.writeString(paymentMethod);
        dest.writeString(address);
        dest.writeDouble(totalAmount);
        dest.writeTypedList(booklist);
        dest.writeString(userId);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public String getDateOrder() {
        return dateOrder;
    }

    public void setDateOrder(String dateOrder) {
        this.dateOrder = dateOrder;
    }

    public String getDateReceive() {
        return dateReceive;
    }

    public void setDateReceive(String dateReceive) {
        this.dateReceive = dateReceive;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<Books> getBooklist() {
        return booklist;
    }

    public void setBooklist(List<Books> booklist) {
        this.booklist = booklist;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
