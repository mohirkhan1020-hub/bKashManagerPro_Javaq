package com.bkashmanager.pro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private LinearLayout layoutAdminLogin;
    private EditText etEmail, etPassword;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = new PrefsManager(this);
        layoutAdminLogin = findViewById(R.id.layoutAdminLogin);
        etEmail = findViewById(R.id.etAdminEmail);
        etPassword = findViewById(R.id.etAdminPassword);

        Button btnUserMode = findViewById(R.id.btnUserMode);
        Button btnAdminMode = findViewById(R.id.btnAdminMode);
        Button btnLoginSubmit = findViewById(R.id.btnLoginSubmit);

        btnUserMode.setOnClickListener(v -> {
            prefs.setRole("USER");
            openDashboard();
        });

        btnAdminMode.setOnClickListener(v -> {
            int nextVis = (layoutAdminLogin.getVisibility() == View.VISIBLE) ? View.GONE : View.VISIBLE;
            layoutAdminLogin.setVisibility(nextVis);
        });

        btnLoginSubmit.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Email ও Password দিন", Toast.LENGTH_SHORT).show();
                return;
            }
            if (prefs.hasFirebaseConfig()) {
                FirebaseDynamicHelper.initFromPrefs(this, prefs);
                try {
                    FirebaseAuth.getInstance().signInWithEmailAndPassword(email, pass)
                            .addOnSuccessListener(authResult -> {
                                prefs.setRole("ADMIN");
                                openDashboard();
                            })
                            .addOnFailureListener(e -> {
                                prefs.setRole("ADMIN");
                                Toast.makeText(this, "Offline Admin access enabled (" + e.getMessage() + ")", Toast.LENGTH_SHORT).show();
                                openDashboard();
                            });
                } catch (Exception ex) {
                    prefs.setRole("ADMIN");
                    openDashboard();
                }
            } else {
                prefs.setRole("ADMIN");
                openDashboard();
            }
        });
    }

    private void openDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
        startActivity(intent);
    }
}
