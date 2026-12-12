package com.example.travelplanner;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        Button btnSendLink = findViewById(R.id.btnSendLink);
        TextView tvBackLogin = findViewById(R.id.tvBackLogin);

        btnSendLink.setOnClickListener(v -> sendLink());
        tvBackLogin.setOnClickListener(v -> finish());
    }

    private void sendLink() {
        String email = etEmail.getText().toString().trim();
        tilEmail.setError(null);

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_email));
            return;
        }

        if (!new DatabaseHelper(this).emailExists(email)) {
            tilEmail.setError(getString(R.string.error_email_not_registered));
            return;
        }

        Toast.makeText(this, R.string.link_sent, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
        intent.putExtra("email", email);
        startActivity(intent);
        finish();
    }
}