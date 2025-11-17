package logic;

import java.text.NumberFormat;
import java.util.Locale;

public class ServiceOrder {
    private String name;
    private double price;   // Giá của một đơn vị dịch vụ
    private int quantity;
    private double totalPrice;
    private String status;
    private String orderTime;
    private String room;    // << Thêm biến room vào đây

    public ServiceOrder(String name, double price, int quantity, double totalPrice, String status, String orderTime, String room) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
        this.orderTime = orderTime;
        this.room = room; // Gán giá trị room
    }

    public double getPrice() {
        return price;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getRoom() {
        return room;
    }

    @Override
    public String toString() {
        NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

        return String.format(
                "Phòng: %s, Tên dịch vụ: %s, Đơn giá: %s VND, Số lượng: %d, Tổng tiền: %s VND, Thời gian đặt: %s",
                room,
                name,
                currencyFormat.format(price),
                quantity,
                currencyFormat.format(totalPrice),
                orderTime
        );
    }

}
