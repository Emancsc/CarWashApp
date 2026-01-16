package com.example.carwash.activities.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import com.example.carwash.R;
import com.example.carwash.activities.BaseActivity;
import com.example.carwash.activities.customer.CustomerActivity;
import com.example.carwash.activities.employee.EmployeeActivity;
import com.example.carwash.activities.manager.ManagerActivity;
import com.example.carwash.database.FirebaseManager;
import com.example.carwash.models.User;
import com.example.carwash.utils.Constants;
import com.example.carwash.utils.Helpers;

/**
 * AuthActivity.java
 * Handles Login, Register, and Forgot Password in one activity
 * Mode is determined by intent extra
 */
public class AuthActivity extends BaseActivity {

    // UI Components
    private EditText etEmail, etPassword, etConfirmPassword;
    private EditText etName, etPhone;
    private Button btnSubmit;
    private TextView tvToggleMode, tvForgotPassword;
    private View layoutRegisterFields;

    // Current mode
    private String currentMode = Constants.MODE_LOGIN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        initViews();

        // Get mode from intent
        currentMode = getIntent().getStringExtra(Constants.EXTRA_MODE);
        if (currentMode == null) {
            currentMode = Constants.MODE_LOGIN;
        }

        setupMode(currentMode);
        setupListeners();
    }

    /**
     * Initialize views
     */
    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        btnSubmit = findViewById(R.id.btnSubmit);
        tvToggleMode = findViewById(R.id.tvToggleMode);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        layoutRegisterFields = findViewById(R.id.layoutRegisterFields);
    }

    /**
     * Setup UI based on current mode
     */
    private void setupMode(String mode) {
        currentMode = mode;

        switch (mode) {
            case Constants.MODE_LOGIN:
                setupLoginMode();
                break;
            case Constants.MODE_REGISTER:
                setupRegisterMode();
                break;
            case Constants.MODE_FORGOT:
                setupForgotMode();
                break;
        }
    }

    /**
     * Setup Login mode
     */
    private void setupLoginMode() {
        layoutRegisterFields.setVisibility(View.GONE);
        etConfirmPassword.setVisibility(View.GONE);
        btnSubmit.setText(R.string.login);
        tvToggleMode.setText(R.string.dont_have_account);
        tvForgotPassword.setVisibility(View.VISIBLE);
    }

    /**
     * Setup Register mode
     */
    private void setupRegisterMode() {
        layoutRegisterFields.setVisibility(View.VISIBLE);
        etConfirmPassword.setVisibility(View.VISIBLE);
        btnSubmit.setText(R.string.register);
        tvToggleMode.setText(R.string.already_have_account);
        tvForgotPassword.setVisibility(View.GONE);
    }

    /**
     * Setup Forgot Password mode
     */
    private void setupForgotMode() {
        layoutRegisterFields.setVisibility(View.GONE);
        etConfirmPassword.setVisibility(View.GONE);
        etPassword.setVisibility(View.GONE);
        btnSubmit.setText(R.string.send_reset_link);
        tvToggleMode.setText(R.string.already_have_account);
        tvForgotPassword.setVisibility(View.GONE);
    }

    /**
     * Setup listeners
     */
    private void setupListeners() {
        btnSubmit.setOnClickListener(v -> handleSubmit());

        tvToggleMode.setOnClickListener(v -> {
            if (currentMode.equals(Constants.MODE_LOGIN)) {
                setupMode(Constants.MODE_REGISTER);
            } else {
                setupMode(Constants.MODE_LOGIN);
            }
        });

        tvForgotPassword.setOnClickListener(v -> setupMode(Constants.MODE_FORGOT));
    }

    /**
     * Handle submit button click
     */
    private void handleSubmit() {
        switch (currentMode) {
            case Constants.MODE_LOGIN:
                handleLogin();
                break;
            case Constants.MODE_REGISTER:
                handleRegister();
                break;
            case Constants.MODE_FORGOT:
                handleForgotPassword();
                break;
        }
    }

    /**
     * Handle Login
     */
    private void handleLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validation
        if (!validateLogin(email, password)) {
            return;
        }

        showLoading("Logging in...");
        hideKeyboard();

        firebaseManager.login(email, password, new FirebaseManager.OnAuthCompleteListener() {
            @Override
            public void onSuccess(User user) {
                hideLoading();

                // Save user data
                prefManager.saveUser(
                        user.getUserId(),
                        user.getName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getRole()
                );

                showToast("Welcome back, " + user.getName() + "!");
                redirectToRoleDashboard(user.getRole());
            }

            @Override
            public void onFailure(String error) {
                hideLoading();
                showError(error);
            }
        });
    }

    /**
     * Handle Register
     */
    private void handleRegister() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        // Validation
        if (!validateRegister(email, password, confirmPassword, name, phone)) {
            return;
        }

        showLoading("Creating account...");
        hideKeyboard();

        // Default role is customer
        String role = Constants.ROLE_CUSTOMER;

        firebaseManager.register(email, password, name, phone, role,
                new FirebaseManager.OnAuthCompleteListener() {
                    @Override
                    public void onSuccess(User user) {
                        hideLoading();

                        // Save user data
                        prefManager.saveUser(
                                user.getUserId(),
                                user.getName(),
                                user.getEmail(),
                                user.getPhone(),
                                user.getRole()
                        );

                        showToast("Account created successfully!");
                        redirectToRoleDashboard(user.getRole());
                    }

                    @Override
                    public void onFailure(String error) {
                        hideLoading();
                        showError(error);
                    }
                });
    }

    /**
     * Handle Forgot Password
     */
    private void handleForgotPassword() {
        String email = etEmail.getText().toString().trim();

        // Validation
        if (!validateForgotPassword(email)) {
            return;
        }

        showLoading("Sending reset link...");
        hideKeyboard();

        firebaseManager.resetPassword(email, new FirebaseManager.OnResetPasswordListener() {
            @Override
            public void onSuccess() {
                hideLoading();
                showInfo("Reset Link Sent",
                        "Password reset link has been sent to " + email);
                setupMode(Constants.MODE_LOGIN);
            }

            @Override
            public void onFailure(String error) {
                hideLoading();
                showError(error);
            }
        });
    }

    /**
     * Validate Login inputs
     */
    private boolean validateLogin(String email, String password) {
        if (Helpers.isEmpty(email)) {
            etEmail.setError(Constants.ERROR_EMPTY_FIELD);
            etEmail.requestFocus();
            return false;
        }

        if (!Helpers.isValidEmail(email)) {
            etEmail.setError(Constants.ERROR_INVALID_EMAIL);
            etEmail.requestFocus();
            return false;
        }

        if (Helpers.isEmpty(password)) {
            etPassword.setError(Constants.ERROR_EMPTY_FIELD);
            etPassword.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Validate Register inputs
     */
    private boolean validateRegister(String email, String password, String confirmPassword,
                                     String name, String phone) {
        if (Helpers.isEmpty(name)) {
            etName.setError(Constants.ERROR_EMPTY_FIELD);
            etName.requestFocus();
            return false;
        }

        if (Helpers.isEmpty(email)) {
            etEmail.setError(Constants.ERROR_EMPTY_FIELD);
            etEmail.requestFocus();
            return false;
        }

        if (!Helpers.isValidEmail(email)) {
            etEmail.setError(Constants.ERROR_INVALID_EMAIL);
            etEmail.requestFocus();
            return false;
        }

        if (Helpers.isEmpty(phone)) {
            etPhone.setError(Constants.ERROR_EMPTY_FIELD);
            etPhone.requestFocus();
            return false;
        }

        if (!Helpers.isValidPhone(phone)) {
            etPhone.setError(Constants.ERROR_INVALID_PHONE);
            etPhone.requestFocus();
            return false;
        }

        if (Helpers.isEmpty(password)) {
            etPassword.setError(Constants.ERROR_EMPTY_FIELD);
            etPassword.requestFocus();
            return false;
        }

        if (!Helpers.isValidPassword(password)) {
            etPassword.setError(Constants.ERROR_PASSWORD_SHORT);
            etPassword.requestFocus();
            return false;
        }

        if (!Helpers.passwordsMatch(password, confirmPassword)) {
            etConfirmPassword.setError(Constants.ERROR_PASSWORDS_DONT_MATCH);
            etConfirmPassword.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Validate Forgot Password inputs
     */
    private boolean validateForgotPassword(String email) {
        if (Helpers.isEmpty(email)) {
            etEmail.setError(Constants.ERROR_EMPTY_FIELD);
            etEmail.requestFocus();
            return false;
        }

        if (!Helpers.isValidEmail(email)) {
            etEmail.setError(Constants.ERROR_INVALID_EMAIL);
            etEmail.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Redirect to appropriate dashboard based on role
     */
    private void redirectToRoleDashboard(String role) {
        Intent intent;

        switch (role) {
            case Constants.ROLE_CUSTOMER:
                intent = new Intent(this, CustomerActivity.class);
                break;
            case Constants.ROLE_EMPLOYEE:
                intent = new Intent(this, EmployeeActivity.class);
                break;
            case Constants.ROLE_MANAGER:
                intent = new Intent(this, ManagerActivity.class);
                break;
            default:
                showError("Unknown role: " + role);
                return;
        }

        startActivity(intent);
        finish();
    }
}