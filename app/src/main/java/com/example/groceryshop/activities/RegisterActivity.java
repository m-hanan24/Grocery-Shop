package com.example.groceryshop.activities;

import android.os.Bundle;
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

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirm;
    private TextInputEditText etName;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirm;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = DatabaseHelper.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_register);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilName = findViewById(R.id.til_reg_name);
        tilEmail = findViewById(R.id.til_reg_email);
        tilPassword = findViewById(R.id.til_reg_password);
        tilConfirm = findViewById(R.id.til_reg_confirm_password);

        etName = findViewById(R.id.et_reg_name);
        etEmail = findViewById(R.id.et_reg_email);
        etPassword = findViewById(R.id.et_reg_password);
        etConfirm = findViewById(R.id.et_reg_confirm_password);

        MaterialButton btnRegister = findViewById(R.id.btn_register_submit);
        MaterialButton btnBackLogin = findViewById(R.id.btn_back_to_login);

        btnRegister.setOnClickListener(v -> attemptRegister());
        btnBackLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirm = etConfirm.getText() != null ? etConfirm.getText().toString() : "";

        if (!ValidationUtils.isNonEmpty(name)) {
            tilName.setError(getString(R.string.err_empty_name));
            etName.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            etEmail.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            tilPassword.setError(getString(R.string.err_short_password));
            etPassword.requestFocus();
            return;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError(getString(R.string.err_password_mismatch));
            etConfirm.requestFocus();
            return;
        }
        if (dbHelper.emailExists(email)) {
            tilEmail.setError(getString(R.string.err_email_exists));
            etEmail.requestFocus();
            return;
        }

        boolean inserted = dbHelper.registerUser(name, email, password);
        if (inserted) {
            Toast.makeText(this, R.string.msg_registration_success, Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, R.string.err_email_exists, Toast.LENGTH_SHORT).show();
        }
    }
}
