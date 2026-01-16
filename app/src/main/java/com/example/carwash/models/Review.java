package com.example.carwash.models;

import com.google.firebase.Timestamp;

public class Review {
    private String reviewId;
    private String bookingId;
    private String userId;
    private int rating; // 1-5
    private String comment;
    private Timestamp createdAt;

    public Review() {}

    public Review(String bookingId, String userId, int rating, String comment) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = Timestamp.now();
    }

    // Getters and Setters
    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Review{" +
                "rating=" + rating +
                ", comment='" + comment + '\'' +
                '}';
    }
}
