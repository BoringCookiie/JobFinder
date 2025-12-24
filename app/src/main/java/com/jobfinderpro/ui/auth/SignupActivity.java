package com.jobfinderpro.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.jobfinderpro.R;
import com.jobfinderpro.data.UserDataSource;
import com.jobfinderpro.model.User;
import com.jobfinderpro.ui.MainActivity;
import com.jobfinderpro.utils.SessionManager;

public class SignupActivity extends AppCompatActivity {

    private TextInputEditText nameInput, emailInput, phoneInput, passwordInput;
    private RadioGroup roleRadioGroup;
    private UserDataSource userDataSource;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        userDataSource = new UserDataSource(this);
        userDataSource.open();
        sessionManager = new SessionManager(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        nameInput = findViewById(R.id.name_input);
        emailInput = findViewById(R.id.email_input);
        phoneInput = findViewById(R.id.phone_input);
        passwordInput = findViewById(R.id.password_input);
        roleRadioGroup = findViewById(R.id.role_radio_group);
    }

    private void setupListeners() {
        Button signupButton = findViewById(R.id.signup_button);
        signupButton.setOnClickListener(v -> register());

        TextView loginLink = findViewById(R.id.login_link);
        loginLink.setOnClickListener(v -> finish());
    }

    private void register() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        int selectedRoleId = roleRadioGroup.getCheckedRadioButtonId();
        String role = (selectedRoleId == R.id.role_recruiter) ? User.ROLE_RECRUITER : User.ROLE_SEEKER;

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir les champs obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userDataSource.isEmailExists(email)) {
            Toast.makeText(this, "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
            return;
        }

        User newUser = new User(name, email, phone, password, role);
        long id = userDataSource.registerUser(newUser);

        if (id > 0) {
            sessionManager.createLoginSession(id, name, email, role);
            Toast.makeText(this, "Inscription réussie", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(SignupActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finishAffinity();
        } else {
            Toast.makeText(this, "Erreur lors de l'inscription", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        userDataSource.close();
    }
}
