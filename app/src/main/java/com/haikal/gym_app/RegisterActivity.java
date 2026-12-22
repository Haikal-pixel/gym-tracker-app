package com.haikal.gym_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.haikal.gym_app.database.DatabaseHelper;
import com.haikal.gym_app.models.User;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilNama, tilEmail, tilPassword;
    private EditText etNama, etEmail, etPassword;
    private MaterialButton btnRegister;
    private TextView tvGoLogin;

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        tilNama = findViewById(R.id.tilNama);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etNama = findViewById(R.id.etNama);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoLogin = findViewById(R.id.tvGoLogin);

        btnRegister.setOnClickListener(v -> performRegister());

        // Karena Register dibuka dari Login, cukup finish() untuk kembali
        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void performRegister() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        tilNama.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);

        if (nama.isEmpty()) {
            tilNama.setError("Nama lengkap tidak boleh kosong");
            etNama.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            tilEmail.setError("Email tidak boleh kosong");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            tilPassword.setError("Password tidak boleh kosong");
            etPassword.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Format email tidak valid");
            etEmail.requestFocus();
            return;
        }

        if (password.length() < 6) {
            tilPassword.setError("Password minimal 6 karakter");
            etPassword.requestFocus();
            return;
        }

        if (db.isEmailTaken(email, -1)) {
            tilEmail.setError("Email sudah terdaftar");
            etEmail.requestFocus();
            return;
        }

        User user = new User(0, nama, email, password, 0, 0);
        boolean success = db.registerUser(user);

        if (success) {
            Toast.makeText(this, "Registrasi berhasil. Silakan login.", Toast.LENGTH_SHORT).show();

            // LoginActivity yang lama dipakai ulang supaya tidak menumpuk di back stack
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Registrasi gagal. Silakan coba lagi.", Toast.LENGTH_SHORT).show();
        }
    }
}
