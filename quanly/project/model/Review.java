package project.model;

public class Review {
    private int id;
    private int userId;
    private int bookingRoomId;
    private int rating;
    private String comment;
    private String createdAt;

    public Review(int id, int userId, int bookingRoomId, int rating, String comment, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.bookingRoomId = bookingRoomId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBookingRoomId() { return bookingRoomId; }
    public void setBookingRoomId(int bookingRoomId) { this.bookingRoomId = bookingRoomId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
