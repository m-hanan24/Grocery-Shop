package com.example.groceryshop.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.R;
import com.example.groceryshop.database.DatabaseHelper;
import com.example.groceryshop.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilNewPassword;
    private TextInputLayout tilConfirmPassword;
    private TextInputEditText etNewPassword;
    private TextInputEditText etConfirmPassword;
    private DatabaseHelper dbHelper;
    private String verifiedEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        dbHelper = DatabaseHelper.getInstance(this);
        verifiedEmail = getIntent().getStringExtra(ForgotPasswordActivity.EXTRA_VERIFIED_EMAIL);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_reset);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvAccountInfo = findViewById(R.id.tv_reset_account_info);
        if (verifiedEmail != null && !verifiedEmail.isEmpty()) {
            tvAccountInfo.setText(getString(R.string.reset_subtitle) + " (" + verifiedEmail + ")");
        }

        tilNewPassword = findViewById(R.id.til_reset_new_password);
        tilConfirmPassword = findViewById(R.id.til_reset_confirm_password);
        etNewPassword = findViewById(R.id.et_reset_new_password);
        etConfirmPassword = findViewById(R.id.et_reset_confirm_password);
        MaterialButton btnUpdate = findViewById(R.id.btn_update_password);

        btnUpdate.setOnClickListener(v -> updatePassword());
    }

    private void updatePassword() {
        tilNewPassword.setError(null);
        tilConfirmPassword.setError(null);

        String newPass = etNewPassword.getText() != null ? etNewPassword.getText().toString() : "";
        String confirmPass = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        if (!ValidationUtils.isValidPassword(newPass)) {
            tilNewPassword.setError(getString(R.string.err_short_password));
            etNewPassword.requestFocus();
            return;
        }
        if (!newPass.equals(confirmPass)) {
            tilConfirmPassword.setError(getString(R.string.err_password_mismatch));
            etConfirmPassword.requestFocus();
            return;
        }

        if (verifiedEmail != null && dbHelper.updatePassword(verifiedEmail, newPass)) {
            Toast.makeText(this, R.string.msg_password_updated, Toast.LENGTH_LONG).show();
            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, R.string.err_email_not_found, Toast.LENGTH_SHORT).show();
        }
    }
}
