package com.example.carwash.activities;
// ملف تجريبي فيه بيانات تجريبية عشان اشوف اذا الشغل صح ولا غلط

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.carwash.R;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * SetupActivity.java
 * One-time setup activity to populate Firestore with demo data
 * Run this once to add services, teams, and demo users
 */
public class SetupActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private ProgressBar progressBar;
    private TextView tvStatus;
    private Button btnSetup;

    private AtomicInteger completedTasks = new AtomicInteger(0);
    private int totalTasks = 8; // 4 services + 3 teams + 1 manager user

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);

        db = FirebaseFirestore.getInstance();

        progressBar = findViewById(R.id.progressBar);
        tvStatus = findViewById(R.id.tvStatus);
        btnSetup = findViewById(R.id.btnSetup);

        btnSetup.setOnClickListener(v -> startSetup());
    }

    /**
     * Start setup process
     */
    private void startSetup() {
        btnSetup.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        tvStatus.setText("Starting setup...");

        completedTasks.set(0);

        // Add services
        addServices();

        // Add teams
        addTeams();

        // Add demo manager user data (without authentication)
        addManagerUserData();
    }

    /**
     * Add services to Firestore
     */
    private void addServices() {
        // Service 1: Normal Wash
        Map<String, Object> service1 = new HashMap<>();
        service1.put("type", "Normal Wash");
        service1.put("description", "Basic car wash with soap and water");
        service1.put("duration", 30);
        service1.put("price", 25.0);

        db.collection("services").add(service1)
                .addOnSuccessListener(documentReference -> {
                    updateProgress("✓ Added: Normal Wash");
                })
                .addOnFailureListener(e -> {
                    updateProgress("✗ Failed: Normal Wash - " + e.getMessage());
                });

        // Service 2: VIP Wash
        Map<String, Object> service2 = new HashMap<>();
        service2.put("type", "VIP Wash");
        service2.put("description", "Premium wash with wax and interior cleaning");
        service2.put("duration", 60);
        service2.put("price", 50.0);

        db.collection("services").add(service2)
                .addOnSuccessListener(documentReference -> {
                    updateProgress("✓ Added: VIP Wash");
                })
                .addOnFailureListener(e -> {
                    updateProgress("✗ Failed: VIP Wash - " + e.getMessage());
                });

        // Service 3: Steam Wash
        Map<String, Object> service3 = new HashMap<>();
        service3.put("type", "Steam Wash");
        service3.put("description", "Eco-friendly steam cleaning");
        service3.put("duration", 45);
        service3.put("price", 40.0);

        db.collection("services").add(service3)
                .addOnSuccessListener(documentReference -> {
                    updateProgress("✓ Added: Steam Wash");
                })
                .addOnFailureListener(e -> {
                    updateProgress("✗ Failed: Steam Wash - " + e.getMessage());
                });

        // Service 4: Interior Cleaning
        Map<String, Object> service4 = new HashMap<>();
        service4.put("type", "Interior Cleaning");
        service4.put("description", "Deep interior vacuuming and cleaning");
        service4.put("duration", 40);
        service4.put("price", 35.0);

        db.collection("services").add(service4)
                .addOnSuccessListener(documentReference -> {
                    updateProgress("✓ Added: Interior Cleaning");
                })
                .addOnFailureListener(e -> {
                    updateProgress("✗ Failed: Interior Cleaning - " + e.getMessage());
                });
    }

    /**
     * Add teams to Firestore
     */
    private void addTeams() {
        // Team 1
        Map<String, Object> team1 = new HashMap<>();
        team1.put("name", "Team A");
        team1.put("carNumber", "CAR-001");
        team1.put("carPlate", "ABC-123");
        team1.put("available", true);

        db.collection("teams").add(team1)
                .addOnSuccessListener(documentReference -> {
                    updateProgress("✓ Added: Team A");
                })
                .addOnFailureListener(e -> {
                    updateProgress("✗ Failed: Team A - " + e.getMessage());
                });

        // Team 2
        Map<String, Object> team2 = new HashMap<>();
        team2.put("name", "Team B");
        team2.put("carNumber", "CAR-002");
        team2.put("carPlate", "XYZ-456");
        team2.put("available", true);

        db.collection("teams").add(team2)
                .addOnSuccessListener(documentReference -> {
                    updateProgress("✓ Added: Team B");
                })
                .addOnFailureListener(e -> {
                    updateProgress("✗ Failed: Team B - " + e.getMessage());
                });

        // Team 3
        Map<String, Object> team3 = new HashMap<>();
        team3.put("name", "Team C");
        team3.put("carNumber", "CAR-003");
        team3.put("carPlate", "DEF-789");
        team3.put("available", true);

        db.collection("teams").add(team3)
                .addOnSuccessListener(documentReference -> {
                    updateProgress("✓ Added: Team C");
                })
                .addOnFailureListener(e -> {
                    updateProgress("✗ Failed: Team C - " + e.getMessage());
                });
    }

    /**
     * Add demo manager user data to Firestore
     * Note: You still need to create this user in Firebase Authentication manually
     */
    private void addManagerUserData() {
        Map<String, Object> managerUser = new HashMap<>();
        managerUser.put("name", "Admin Manager");
        managerUser.put("email", "manager@carwash.com");
        managerUser.put("phone", "+1234567890");
        managerUser.put("role", "manager");

        // Use a placeholder userId - you'll need to update this after creating the user in Auth
        db.collection("users").document("manager_placeholder").set(managerUser)
                .addOnSuccessListener(aVoid -> {
                    updateProgress("✓ Added: Manager user data (Remember to create in Auth!)");
                })
                .addOnFailureListener(e -> {
                    updateProgress("✗ Failed: Manager user - " + e.getMessage());
                });
    }

    /**
     * Update progress
     */
    private void updateProgress(String message) {
        int completed = completedTasks.incrementAndGet();

        runOnUiThread(() -> {
            tvStatus.append("\n" + message);
            progressBar.setProgress((completed * 100) / totalTasks);

            if (completed == totalTasks) {
                tvStatus.append("\n\n🎉 Setup Complete!");
                tvStatus.append("\n\n⚠️ IMPORTANT NEXT STEPS:");
                tvStatus.append("\n1. Go to Firebase Console");
                tvStatus.append("\n2. Create users in Authentication:");
                tvStatus.append("\n   - manager@carwash.com (password: manager123)");
                tvStatus.append("\n   - employee@carwash.com (password: employee123)");
                tvStatus.append("\n3. Copy the manager's UID from Authentication");
                tvStatus.append("\n4. Update the manager_placeholder document in Firestore");
                tvStatus.append("\n   with the real UID as document ID");
                tvStatus.append("\n5. You're ready to test!");

                btnSetup.setText("Setup Complete ✓");
            }
        });
    }
}