package com.example.travelplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilNewPassword, tilConfirm;
    private TextInputEditText etNewPassword, etConfirm;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        email = getIntent().getStringExtra("email");
        if (email == null) {
            finish(); // opened without an email, nothing to reset
            return;
        }

        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirm = findViewById(R.id.tilConfirm);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirm);
        Button btnReset = findViewById(R.id.btnReset);

        btnReset.setOnClickListener(v -> attemptReset());
    }

    private void attemptReset() {
        String newPassword = etNewPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

        tilNewPassword.setError(null);
        tilConfirm.setError(null);

        if (newPassword.length() < 6) {
            tilNewPassword.setError(getString(R.string.error_password));
            return;
        }
        if (!newPassword.equals(confirm)) {
            tilConfirm.setError(getString(R.string.error_password_match));
            return;
        }

        new DatabaseHelper(this).updatePassword(email, newPassword);

        Toast.makeText(this, R.string.reset_success, Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(ResetPasswordActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}