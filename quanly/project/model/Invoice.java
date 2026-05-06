package project.model;

public class Invoice {
    private int id;
    private int userId;
    private int bookingRoomId;
    private double totalRoomPrice;
    private double totalServicePrice;
    private double totalPrice;
    private String status;
    private String createdAt;

    public Invoice(int id, int userId, int bookingRoomId, double totalRoomPrice,
                   double totalServicePrice, double totalPrice, String status, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.bookingRoomId = bookingRoomId;
        this.totalRoomPrice = totalRoomPrice;
        this.totalServicePrice = totalServicePrice;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBookingRoomId() { return bookingRoomId; }
    public void setBookingRoomId(int bookingRoomId) { this.bookingRoomId = bookingRoomId; }

    public double getTotalRoomPrice() { return totalRoomPrice; }
    public void setTotalRoomPrice(double totalRoomPrice) { this.totalRoomPrice = totalRoomPrice; }

    public double getTotalServicePrice() { return totalServicePrice; }
    public void setTotalServicePrice(double totalServicePrice) { this.totalServicePrice = totalServicePrice; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
