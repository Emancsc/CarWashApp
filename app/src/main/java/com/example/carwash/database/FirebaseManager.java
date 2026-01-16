package com.example.carwash.database;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.carwash.models.User;
import java.util.HashMap;
import java.util.Map;

/**
 * FirebaseManager.java
 * Handles Firebase Authentication and basic Firestore operations
 */
public class FirebaseManager {
    private static FirebaseManager instance;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private FirebaseManager() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }

    // ========================================================================
    // AUTHENTICATION METHODS
    // ========================================================================

    /**
     * Register a new user
     */
    public void register(String email, String password, String name, String phone,
                         String role, OnAuthCompleteListener listener) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser != null) {
                            String userId = firebaseUser.getUid();

                            // Create user document in Firestore
                            Map<String, Object> userData = new HashMap<>();
                            userData.put("userId", userId);
                            userData.put("name", name);
                            userData.put("email", email);
                            userData.put("phone", phone);
                            userData.put("role", role);
                            userData.put("createdAt", System.currentTimeMillis());

                            db.collection("users")
                                    .document(userId)
                                    .set(userData)
                                    .addOnSuccessListener(aVoid -> {
                                        User user = new User(userId, name, email, phone, role);
                                        listener.onSuccess(user);
                                    })
                                    .addOnFailureListener(e -> {
                                        listener.onFailure("Failed to create user profile: " + e.getMessage());
                                    });
                        }
                    } else {
                        String error = task.getException() != null ?
                                task.getException().getMessage() : "Registration failed";
                        listener.onFailure(error);
                    }
                });
    }

    /**
     * Login existing user
     */
    public void login(String email, String password, OnAuthCompleteListener listener) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser != null) {
                            String userId = firebaseUser.getUid();

                            // Fetch user data from Firestore
                            db.collection("users")
                                    .document(userId)
                                    .get()
                                    .addOnSuccessListener(documentSnapshot -> {
                                        if (documentSnapshot.exists()) {
                                            User user = documentSnapshot.toObject(User.class);
                                            if (user != null) {
                                                listener.onSuccess(user);
                                            } else {
                                                listener.onFailure("Failed to parse user data");
                                            }
                                        } else {
                                            listener.onFailure("User profile not found");
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        listener.onFailure("Failed to fetch user data: " + e.getMessage());
                                    });
                        }
                    } else {
                        String error = task.getException() != null ?
                                task.getException().getMessage() : "Login failed";
                        listener.onFailure(error);
                    }
                });
    }

    /**
     * Reset password
     */
    public void resetPassword(String email, OnResetPasswordListener listener) {
        auth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onSuccess();
                    } else {
                        String error = task.getException() != null ?
                                task.getException().getMessage() : "Failed to send reset email";
                        listener.onFailure(error);
                    }
                });
    }

    /**
     * Logout current user
     */
    public void logout() {
        auth.signOut();
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    /**
     * Get current user ID
     */
    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    /**
     * Get current user email
     */
    public String getCurrentUserEmail() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getEmail() : null;
    }

    // ========================================================================
    // FIRESTORE METHODS
    // ========================================================================

    /**
     * Get Firestore instance
     */
    public FirebaseFirestore getFirestore() {
        return db;
    }

    /**
     * Get Firebase Auth instance
     */
    public FirebaseAuth getAuth() {
        return auth;
    }

    // ========================================================================
    // INTERFACES
    // ========================================================================

    /**
     * Authentication callback interface
     */
    public interface OnAuthCompleteListener {
        void onSuccess(User user);
        void onFailure(String error);
    }

    /**
     * Password reset callback interface
     */
    public interface OnResetPasswordListener {
        void onSuccess();
        void onFailure(String error);
    }
}