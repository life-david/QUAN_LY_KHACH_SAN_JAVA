package project.model;

import java.time.LocalDateTime;

public class BookingRoom {
    private int id;
    private int userId;
    private int roomtypeId;
    private String checkInDate;
    private String checkOutDate;
    private LocalDateTime createAt;

    // Constructor
    public BookingRoom(int id, int userId, int roomtypeId, String checkInDate, String checkOutDate, LocalDateTime createAt) {
        this.id = id;
        this.userId = userId;
        this.roomtypeId = roomtypeId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.createAt = createAt;
    }

    // Getters và Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getRoomtypeId() {
        return roomtypeId;
    }

    public void setRoomtypeId(int roomtypeId) {
        this.roomtypeId = roomtypeId;
    }

    public String getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(String checkInDate) {
        this.checkInDate = checkInDate;
    }

    public String getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(String checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public LocalDateTime getCreateAt() {
        return createAt;
    }

    public void setCreateAt(LocalDateTime createAt) {
        this.createAt = createAt;
    }
}
