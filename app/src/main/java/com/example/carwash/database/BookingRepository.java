package com.example.carwash.database;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.Timestamp;
import com.example.carwash.models.Booking;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingRepository {
    private FirebaseFirestore db;
    private static final String COLLECTION = "bookings";

    public BookingRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public void createBooking(Booking booking, OnBookingCreatedListener listener) {
        Map<String, Object> bookingData = new HashMap<>();
        bookingData.put("userId", booking.getUserId());
        bookingData.put("carId", booking.getCarId());
        bookingData.put("serviceId", booking.getServiceId());
        bookingData.put("status", "pending");
        bookingData.put("bookingDate", booking.getBookingDate());
        bookingData.put("bookingTime", booking.getBookingTime());
        bookingData.put("locationAddress", booking.getLocationAddress());
        bookingData.put("totalPrice", booking.getTotalPrice());
        bookingData.put("createdAt", Timestamp.now());

        db.collection(COLLECTION)
                .add(bookingData)
                .addOnSuccessListener(documentReference -> {
                    booking.setBookingId(documentReference.getId());
                    listener.onBookingCreated(booking);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getUserBookings(String userId, OnBookingsLoadedListener listener) {
        db.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Booking> bookings = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Booking booking = document.toObject(Booking.class);
                        booking.setBookingId(document.getId());
                        bookings.add(booking);
                    }
                    listener.onBookingsLoaded(bookings);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getBookingById(String bookingId, OnBookingLoadedListener listener) {
        db.collection(COLLECTION)
                .document(bookingId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Booking booking = documentSnapshot.toObject(Booking.class);
                        if (booking != null) {
                            booking.setBookingId(documentSnapshot.getId());
                            listener.onBookingLoaded(booking);
                        } else {
                            listener.onError("Failed to parse booking data");
                        }
                    } else {
                        listener.onError("Booking not found");
                    }
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void updateBookingStatus(String bookingId, String newStatus, OnBookingStatusUpdatedListener listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", newStatus);

        if (newStatus.equals("completed")) {
            updates.put("completedAt", Timestamp.now());
        }

        db.collection(COLLECTION)
                .document(bookingId)
                .update(updates)
                .addOnSuccessListener(aVoid -> listener.onStatusUpdated())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void assignTeam(String bookingId, String teamId, OnTeamAssignedListener listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("teamId", teamId);
        updates.put("status", "assigned");

        db.collection(COLLECTION)
                .document(bookingId)
                .update(updates)
                .addOnSuccessListener(aVoid -> listener.onTeamAssigned())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void rateBooking(String bookingId, int rating, String review, OnBookingRatedListener listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("rating", rating);
        updates.put("review", review);

        db.collection(COLLECTION)
                .document(bookingId)
                .update(updates)
                .addOnSuccessListener(aVoid -> listener.onBookingRated())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void cancelBooking(String bookingId, OnBookingCancelledListener listener) {
        db.collection(COLLECTION)
                .document(bookingId)
                .update("status", "cancelled_by_customer")
                .addOnSuccessListener(aVoid -> listener.onBookingCancelled())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public interface OnBookingCreatedListener {
        void onBookingCreated(Booking booking);
        void onError(String error);
    }

    public interface OnBookingsLoadedListener {
        void onBookingsLoaded(List<Booking> bookings);
        void onError(String error);
    }

    public interface OnBookingLoadedListener {
        void onBookingLoaded(Booking booking);
        void onError(String error);
    }

    public interface OnBookingStatusUpdatedListener {
        void onStatusUpdated();
        void onError(String error);
    }

    public interface OnTeamAssignedListener {
        void onTeamAssigned();
        void onError(String error);
    }

    public interface OnBookingRatedListener {
        void onBookingRated();
        void onError(String error);
    }

    public interface OnBookingCancelledListener {
        void onBookingCancelled();
        void onError(String error);
    }
}
