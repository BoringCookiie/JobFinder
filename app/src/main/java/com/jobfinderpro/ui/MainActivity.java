package com.jobfinderpro.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.jobfinderpro.R;

/**
 * Activité principale avec navigation par BottomNavigationView.
 * Gère les trois fragments principaux : Accueil, Favoris et Profil.
 */
public class MainActivity extends AppCompatActivity {

    private static final String KEY_CURRENT_FRAGMENT = "current_fragment";
    private int currentFragmentId = R.id.nav_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Vérifier la connexion
        com.jobfinderpro.utils.SessionManager sessionManager = new com.jobfinderpro.utils.SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new android.content.Intent(this, com.jobfinderpro.ui.auth.LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        // Restaurer l'état si l'activité est recréée
        if (savedInstanceState != null) {
            currentFragmentId = savedInstanceState.getInt(KEY_CURRENT_FRAGMENT, R.id.nav_home);
        }

        setupBottomNavigation();

        // Charger le fragment initial si c'est la première création
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        setupFab();
    }

    private void setupFab() {
        com.google.android.material.floatingactionbutton.FloatingActionButton fab = findViewById(R.id.fab_add_job);
        com.jobfinderpro.utils.SessionManager sessionManager = new com.jobfinderpro.utils.SessionManager(this);

        if (com.jobfinderpro.model.User.ROLE_RECRUITER.equals(sessionManager.getUserRole())) {
            fab.setVisibility(android.view.View.VISIBLE);
            fab.setOnClickListener(v -> {
                startActivity(new android.content.Intent(MainActivity.this, AddJobActivity.class));
            });
        } else {
            fab.setVisibility(android.view.View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rafraîchir l'affichage du FAB si le rôle a changé (peu probable sans
        // reconnexion)
        setupFab();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_CURRENT_FRAGMENT, currentFragmentId);
    }

    /**
     * Configure la navigation par onglets
     */
    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        bottomNav.setSelectedItemId(currentFragmentId);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
                currentFragmentId = R.id.nav_home;
            } else if (itemId == R.id.nav_favorites) {
                selectedFragment = new FavoritesFragment();
                currentFragmentId = R.id.nav_favorites;
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
                currentFragmentId = R.id.nav_profile;
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });
    }

    /**
     * Charge un fragment dans le conteneur principal
     */
    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    /**
     * Recharge le fragment actuel (utile après modifications)
     */
    public void refreshCurrentFragment() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(currentFragmentId);
    }
}
