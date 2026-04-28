package com.example.aikidcare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvForgotPassword;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if(getSupportActionBar() != null){
            getSupportActionBar().setTitle("Parent Login");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Views
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);

        // SharedPreferences
        prefs = getSharedPreferences("parent_prefs", Context.MODE_PRIVATE);

        // Initialize default email/password if not exist
        if(!prefs.contains("parent_email")){
            prefs.edit().putString("parent_email", "parent@example.com").apply();
        }
        if(!prefs.contains("parent_password")){
            prefs.edit().putString("parent_password", "1234").apply();
        }

        btnLogin.setOnClickListener(v -> login());
        tvForgotPassword.setOnClickListener(v -> forgotPasswordDialog());
    }

    // Back arrow
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        String savedEmail = prefs.getString("parent_email", "");
        String savedPassword = prefs.getString("parent_password", "");

        if(email.equals(savedEmail) && password.equals(savedPassword)){
            Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(LoginActivity.this, ParentDashboardActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Incorrect email or password", Toast.LENGTH_SHORT).show();
        }
    }

    private void forgotPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Reset Password");

        final EditText etNewPassword = new EditText(this);
        etNewPassword.setHint("Enter new password");
        builder.setView(etNewPassword);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newPassword = etNewPassword.getText().toString().trim();
            if(newPassword.isEmpty()){
                Toast.makeText(this, "Password cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putString("parent_password", newPassword).apply();
            Toast.makeText(this, "Password reset successful!", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
