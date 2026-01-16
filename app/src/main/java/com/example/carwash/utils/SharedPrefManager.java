package com.example.carwash.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPrefManager.java
 * Manages SharedPreferences for user session and app settings
 */
public class SharedPrefManager {
    private static SharedPrefManager instance;
    private Context context;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    private SharedPrefManager(Context context) {
        this.context = context.getApplicationContext();
        sharedPreferences = this.context.getSharedPreferences(
                Constants.PREFS_NAME,
                Context.MODE_PRIVATE
        );
        editor = sharedPreferences.edit();
    }

    /**
     * Get singleton instance
     */
    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context);
        }
        return instance;
    }

    // ========================================================================
    // USER SESSION METHODS
    // ========================================================================

    /**
     * Save user data to SharedPreferences
     */
    public void saveUser(String id, String name, String email, String phone, String role) {
        editor.putString(Constants.KEY_USER_ID, id);
        editor.putString(Constants.KEY_USER_NAME, name);
        editor.putString(Constants.KEY_USER_EMAIL, email);
        editor.putString(Constants.KEY_USER_PHONE, phone);
        editor.putString(Constants.KEY_USER_ROLE, role);
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    /**
     * Get user ID
     */
    public String getUserId() {
        return sharedPreferences.getString(Constants.KEY_USER_ID, "");
    }

    /**
     * Get user name
     */
    public String getUserName() {
        return sharedPreferences.getString(Constants.KEY_USER_NAME, "");
    }

    /**
     * Get user email
     */
    public String getUserEmail() {
        return sharedPreferences.getString(Constants.KEY_USER_EMAIL, "");
    }

    /**
     * Get user phone
     */
    public String getUserPhone() {
        return sharedPreferences.getString(Constants.KEY_USER_PHONE, "");
    }

    /**
     * Get user role
     */
    public String getUserRole() {
        return sharedPreferences.getString(Constants.KEY_USER_ROLE, "");
    }

    /**
     * Check if user is customer
     */
    public boolean isCustomer() {
        return Constants.ROLE_CUSTOMER.equals(getUserRole());
    }

    /**
     * Check if user is employee
     */
    public boolean isEmployee() {
        return Constants.ROLE_EMPLOYEE.equals(getUserRole());
    }

    /**
     * Check if user is manager
     */
    public boolean isManager() {
        return Constants.ROLE_MANAGER.equals(getUserRole());
    }

    /**
     * Update user name
     */
    public void updateUserName(String name) {
        editor.putString(Constants.KEY_USER_NAME, name);
        editor.apply();
    }

    /**
     * Update user phone
     */
    public void updateUserPhone(String phone) {
        editor.putString(Constants.KEY_USER_PHONE, phone);
        editor.apply();
    }

    /**
     * Logout user (clear all data)
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }

    // ========================================================================
    // APP SETTINGS METHODS
    // ========================================================================

    /**
     * Check if this is first time opening the app
     */
    public boolean isFirstTime() {
        return sharedPreferences.getBoolean(Constants.KEY_FIRST_TIME, true);
    }

    /**
     * Set first time to false
     */
    public void setNotFirstTime() {
        editor.putBoolean(Constants.KEY_FIRST_TIME, false);
        editor.apply();
    }

    /**
     * Save custom setting
     */
    public void saveSetting(String key, String value) {
        editor.putString(key, value);
        editor.apply();
    }

    /**
     * Get custom setting
     */
    public String getSetting(String key, String defaultValue) {
        return sharedPreferences.getString(key, defaultValue);
    }

    /**
     * Save boolean setting
     */
    public void saveBooleanSetting(String key, boolean value) {
        editor.putBoolean(key, value);
        editor.apply();
    }

    /**
     * Get boolean setting
     */
    public boolean getBooleanSetting(String key, boolean defaultValue) {
        return sharedPreferences.getBoolean(key, defaultValue);
    }
}