package com.example.inventoryapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

/**
 * First screen the user sees. Handles two actions against the users table:
 *   - Log In: verify the username/password already exist.
 *   - Create New Account: save a new username/password if it isn't taken.
 */
public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private EditText usernameInput;
    private EditText passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        databaseHelper = new DatabaseHelper(this);
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);

        MaterialButton loginButton = findViewById(R.id.loginButton);
        MaterialButton createAccountButton = findViewById(R.id.createAccountButton);

        loginButton.setOnClickListener(v -> attemptLogin());
        createAccountButton.setOnClickListener(v -> attemptCreateAccount());
    }

    /** Checks the entered credentials against the database and moves on if they match. */
    private void attemptLogin() {
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (!fieldsAreFilled(username, password)) {
            return;
        }

        if (databaseHelper.checkUser(username, password)) {
            // Credentials valid -> continue to the SMS permission prompt.
            startActivity(new Intent(this, SmsPermissionActivity.class));
            finish();
        } else {
            Toast.makeText(this, R.string.msg_login_failed, Toast.LENGTH_SHORT).show();
        }
    }

    /** Saves a new account if the username is free, then lets the user log in. */
    private void attemptCreateAccount() {
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (!fieldsAreFilled(username, password)) {
            return;
        }

        if (databaseHelper.userExists(username)) {
            Toast.makeText(this, R.string.msg_username_taken, Toast.LENGTH_SHORT).show();
            return;
        }

        databaseHelper.addUser(username, password);
        Toast.makeText(this, R.string.msg_account_created, Toast.LENGTH_SHORT).show();
    }

    /** Shared guard so both buttons reject empty input the same way. */
    private boolean fieldsAreFilled(String username, String password) {
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.msg_fill_all_fields, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}
