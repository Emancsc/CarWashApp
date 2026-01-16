package com.example.carwash.database;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.Timestamp;
import com.example.carwash.models.Notification;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationRepository {
    private FirebaseFirestore db;
    private static final String COLLECTION = "notifications";

    public NotificationRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public void getUserNotifications(String userId, OnNotificationsLoadedListener listener) {
        db.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Notification> notifications = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Notification notification = document.toObject(Notification.class);
                        notification.setNotificationId(document.getId());
                        notifications.add(notification);
                    }
                    listener.onNotificationsLoaded(notifications);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void createNotification(Notification notification, OnNotificationCreatedListener listener) {
        Map<String, Object> notificationData = new HashMap<>();
        notificationData.put("userId", notification.getUserId());
        notificationData.put("title", notification.getTitle());
        notificationData.put("message", notification.getMessage());
        notificationData.put("type", notification.getType());
        notificationData.put("relatedBookingId", notification.getRelatedBookingId());
        notificationData.put("isRead", false);
        notificationData.put("createdAt", Timestamp.now());

        db.collection(COLLECTION)
                .add(notificationData)
                .addOnSuccessListener(documentReference -> {
                    notification.setNotificationId(documentReference.getId());
                    listener.onNotificationCreated(notification);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void markAsRead(String notificationId, OnNotificationMarkedListener listener) {
        db.collection(COLLECTION)
                .document(notificationId)
                .update("isRead", true)
                .addOnSuccessListener(aVoid -> listener.onNotificationMarked())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public interface OnNotificationsLoadedListener {
        void onNotificationsLoaded(List<Notification> notifications);
        void onError(String error);
    }

    public interface OnNotificationCreatedListener {
        void onNotificationCreated(Notification notification);
        void onError(String error);
    }

    public interface OnNotificationMarkedListener {
        void onNotificationMarked();
        void onError(String error);
    }
}
