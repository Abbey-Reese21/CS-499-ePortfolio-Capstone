package com.example.cs360abbeyreese;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private TextView tvError;
    private MaterialButton btnLogin;
    private MaterialButton btnCreateAccount;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        btnLogin = findViewById(R.id.btnLogin);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
            }
        });

        btnCreateAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleCreateAccount();
            }
        });
    }

    private void handleLogin() {
        String username = getUsername();
        String password = getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter a username and password.");
            return;
        }

        if (dbHelper.validateUser(username, password)) {
            navigateToInventory();
        } else {
            showError("Invalid username or password.");
        }
    }

    private void handleCreateAccount() {
        String username = getUsername();
        String password = getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter a username and password.");
            return;
        }

        if (dbHelper.usernameExists(username)) {
            showError("Username already exists. Please choose another.");
            return;
        }

        boolean success = dbHelper.addUser(username, password);
        if (success) {
            navigateToInventory();
        } else {
            showError("Account creation failed. Please try again.");
        }
    }

    private void navigateToInventory() {
        Intent intent = new Intent(LoginActivity.this, InventoryActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private String getUsername() {
        return etUsername.getText() != null
                ? etUsername.getText().toString().trim() : "";
    }

    private String getPassword() {
        return etPassword.getText() != null
                ? etPassword.getText().toString().trim() : "";
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }
}