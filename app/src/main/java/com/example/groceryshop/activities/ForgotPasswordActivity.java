package com.example.groceryshop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.R;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.models.User;
import com.example.groceryshop.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    public static final String EXTRA_VERIFIED_EMAIL = "verified_email";

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        dbHelper = DatabaseHelper.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_forgot);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilEmail = findViewById(R.id.til_forgot_email);
        etEmail = findViewById(R.id.et_forgot_email);
        MaterialButton btnVerify = findViewById(R.id.btn_verify_email);
        MaterialButton btnBack = findViewById(R.id.btn_forgot_back);

        btnVerify.setOnClickListener(v -> verifyAccount());
        btnBack.setOnClickListener(v -> finish());
    }

    private void verifyAccount() {
        tilEmail.setError(null);
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            etEmail.requestFocus();
            return;
        }

        User user = dbHelper.getUserByEmail(email);
        if (user == null) {
            tilEmail.setError(getString(R.string.err_email_not_found));
            etEmail.requestFocus();
            return;
        }

        Toast.makeText(
                this,
                getString(R.string.msg_recovery_verified, user.getName()),
                Toast.LENGTH_SHORT
        ).show();

        Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
        intent.putExtra(EXTRA_VERIFIED_EMAIL, user.getEmail());
        startActivity(intent);
        finish();
    }
}
