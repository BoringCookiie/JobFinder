package com.jobfinderpro.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.jobfinderpro.R;
import com.jobfinderpro.data.UserDataSource;
import com.jobfinderpro.model.User;
import com.jobfinderpro.utils.SessionManager;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText nameInput, emailInput, phoneInput, passwordInput, confirmPasswordInput;
    private UserDataSource dataSource;
    private SessionManager sessionManager;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        sessionManager = new SessionManager(this);
        dataSource = new UserDataSource(this);
        dataSource.open();

        setupToolbar();
        initViews();
        loadUserData();
        setupListeners();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void initViews() {
        nameInput = findViewById(R.id.name_input);
        emailInput = findViewById(R.id.email_input);
        phoneInput = findViewById(R.id.phone_input);
        passwordInput = findViewById(R.id.password_input);
        confirmPasswordInput = findViewById(R.id.confirm_password_input);
    }

    private void loadUserData() {
        long userId = sessionManager.getUserId();
        currentUser = dataSource.getUserById(userId);

        if (currentUser != null) {
            nameInput.setText(currentUser.getName());
            emailInput.setText(currentUser.getEmail());
            phoneInput.setText(currentUser.getPhone());
        }
    }

    private void setupListeners() {
        MaterialButton saveButton = findViewById(R.id.save_button);
        saveButton.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String confirmPassword = confirmPasswordInput.getText().toString();

        // Validation
        if (name.isEmpty()) {
            nameInput.setError("Le nom est obligatoire");
            return;
        }

        if (email.isEmpty()) {
            emailInput.setError("L'email est obligatoire");
            return;
        }

        // Vérifier si l'email est déjà utilisé par un autre utilisateur
        if (dataSource.isEmailExistsForOther(email, currentUser.getId())) {
            emailInput.setError("Cet email est déjà utilisé");
            return;
        }

        // Si un nouveau mot de passe est saisi, vérifier la confirmation
        if (!password.isEmpty()) {
            if (password.length() < 4) {
                passwordInput.setError("Le mot de passe doit contenir au moins 4 caractères");
                return;
            }
            if (!password.equals(confirmPassword)) {
                confirmPasswordInput.setError("Les mots de passe ne correspondent pas");
                return;
            }
        }

        // Mettre à jour l'objet utilisateur
        currentUser.setName(name);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);

        if (!password.isEmpty()) {
            currentUser.setPassword(password);
        } else {
            currentUser.setPassword(null); // Ne pas changer le mot de passe
        }

        // Sauvegarder en base
        boolean success = dataSource.updateUser(currentUser);

        if (success) {
            // Mettre à jour la session
            sessionManager.createLoginSession(
                    currentUser.getId(),
                    currentUser.getName(),
                    currentUser.getEmail(),
                    currentUser.getRole());

            Toast.makeText(this, "Profil mis à jour avec succès", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de la mise à jour", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dataSource != null) {
            dataSource.close();
        }
    }
}
