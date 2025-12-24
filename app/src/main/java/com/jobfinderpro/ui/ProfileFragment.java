package com.jobfinderpro.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.imageview.ShapeableImageView;
import com.jobfinderpro.R;
import com.jobfinderpro.data.JobOfferDataSource;

/**
 * Fragment affichant le profil utilisateur simulé et des statistiques.
 */
public class ProfileFragment extends Fragment {

    private ShapeableImageView avatarImage;
    private TextView userNameText;
    private TextView userEmailText;
    private TextView userTitleText;

    private TextView statApplicationsText;
    private TextView statFavoritesText;
    private TextView statViewedText;

    private JobOfferDataSource dataSource;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialiser la source de données
        dataSource = new JobOfferDataSource(requireContext());
        dataSource.open();

        // Initialiser les vues
        initViews(view);
        setupUserInfo();
        setupStatistics();
        setupActions(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (dataSource != null) {
            updateStatistics();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dataSource != null) {
            dataSource.close();
        }
    }

    private void initViews(View view) {
        avatarImage = view.findViewById(R.id.avatar_image);
        userNameText = view.findViewById(R.id.user_name_text);
        userEmailText = view.findViewById(R.id.user_email_text);
        userTitleText = view.findViewById(R.id.user_title_text);

        statApplicationsText = view.findViewById(R.id.stat_applications_value);
        statFavoritesText = view.findViewById(R.id.stat_favorites_value);
        statViewedText = view.findViewById(R.id.stat_viewed_value);
    }

    private void setupUserInfo() {
        com.jobfinderpro.utils.SessionManager sessionManager = new com.jobfinderpro.utils.SessionManager(
                requireContext());

        String name = sessionManager.getUserName();
        String email = sessionManager.getUserEmail();
        String role = sessionManager.getUserRole();

        userNameText.setText(name != null ? name : "Utilisateur");
        userEmailText.setText(email != null ? email : "");

        if (com.jobfinderpro.model.User.ROLE_RECRUITER.equals(role)) {
            userTitleText.setText("Recruteur");
        } else {
            userTitleText.setText("Chercheur d'emploi");
        }
    }

    private void setupStatistics() {
        updateStatistics();
    }

    private void updateStatistics() {
        com.jobfinderpro.utils.SessionManager sessionManager = new com.jobfinderpro.utils.SessionManager(
                requireContext());
        String role = sessionManager.getUserRole();

        if (com.jobfinderpro.model.User.ROLE_RECRUITER.equals(role)) {
            // Pour les recruteurs: afficher le nombre de candidatures reçues
            com.jobfinderpro.data.ApplicationDataSource appDataSource = new com.jobfinderpro.data.ApplicationDataSource(
                    requireContext());
            appDataSource.open();
            int appCount = appDataSource.getApplicationCountForRecruiter(sessionManager.getUserId());
            appDataSource.close();
            statApplicationsText.setText(String.valueOf(appCount));
        } else {
            // Pour les chercheurs d'emploi: pas encore implémenté
            statApplicationsText.setText("0");
        }

        statFavoritesText.setText(String.valueOf(dataSource.getFavoritesCount()));
        statViewedText.setText(String.valueOf(dataSource.getJobOffersCount()));
    }

    private void setupActions(View view) {
        com.jobfinderpro.utils.SessionManager sessionManager = new com.jobfinderpro.utils.SessionManager(
                requireContext());
        String role = sessionManager.getUserRole();

        // Bouton Modifier le profil - Pour recruteurs: voir les candidatures
        Button editProfileButton = view.findViewById(R.id.edit_profile_button);
        if (editProfileButton != null) {
            if (com.jobfinderpro.model.User.ROLE_RECRUITER.equals(role)) {
                editProfileButton.setText("Voir les candidatures");
                editProfileButton.setOnClickListener(v -> {
                    android.content.Intent intent = new android.content.Intent(requireContext(),
                            ApplicationsActivity.class);
                    startActivity(intent);
                });
            } else {
                editProfileButton.setText("Modifier le profil");
                editProfileButton.setOnClickListener(v -> {
                    android.content.Intent intent = new android.content.Intent(requireContext(),
                            EditProfileActivity.class);
                    startActivity(intent);
                });
            }
        }

        // Bouton Paramètres
        View settingsButton = view.findViewById(R.id.settings_button);
        if (settingsButton != null) {
            settingsButton.setOnClickListener(v -> {
                Toast.makeText(requireContext(),
                        "Fonctionnalité bientôt disponible",
                        Toast.LENGTH_SHORT).show();
            });
        }

        // Bouton Aide
        View helpButton = view.findViewById(R.id.help_button);
        if (helpButton != null) {
            helpButton.setOnClickListener(v -> {
                Toast.makeText(requireContext(),
                        "Fonctionnalité bientôt disponible",
                        Toast.LENGTH_SHORT).show();
            });
        }

        // Bouton Déconnexion
        Button logoutButton = view.findViewById(R.id.logout_button);
        if (logoutButton != null) {
            logoutButton.setOnClickListener(v -> {
                com.jobfinderpro.utils.SessionManager sm = new com.jobfinderpro.utils.SessionManager(requireContext());
                sm.logoutUser();

                android.content.Intent intent = new android.content.Intent(requireContext(),
                        com.jobfinderpro.ui.auth.LoginActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                        | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            });
        }
    }
}
