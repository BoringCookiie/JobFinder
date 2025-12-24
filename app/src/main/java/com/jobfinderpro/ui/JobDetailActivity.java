package com.jobfinderpro.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.jobfinderpro.R;
import com.jobfinderpro.data.JobOfferDataSource;
import com.jobfinderpro.model.JobOffer;
import com.jobfinderpro.utils.Constants;

/**
 * Activité affichant les détails complets d'une offre d'emploi.
 */
public class JobDetailActivity extends AppCompatActivity {

    private JobOffer jobOffer;
    private JobOfferDataSource dataSource;
    private ImageButton favoriteButton;
    private boolean isFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_detail);

        // Récupérer l'offre depuis l'intent
        jobOffer = getIntent().getParcelableExtra(Constants.EXTRA_JOB_OFFER);
        if (jobOffer == null) {
            finish();
            return;
        }

        // Initialiser la source de données
        dataSource = new JobOfferDataSource(this);
        dataSource.open();

        // Récupérer l'état favori actuel depuis la base
        JobOffer freshOffer = dataSource.getJobOfferById(jobOffer.getId());
        if (freshOffer != null) {
            isFavorite = freshOffer.isFavorite();
        } else {
            isFavorite = jobOffer.isFavorite();
        }

        setupToolbar();
        displayJobDetails();
        setupActions();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dataSource != null) {
            dataSource.close();
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("");
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void displayJobDetails() {
        // Image de l'entreprise
        ImageView companyImage = findViewById(R.id.company_image);
        if (jobOffer.getImageUrl() != null && !jobOffer.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(jobOffer.getImageUrl())
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.ic_company_placeholder)
                    .error(R.drawable.ic_company_placeholder)
                    .into(companyImage);
        }

        // Titre du poste
        TextView titleText = findViewById(R.id.job_title_text);
        titleText.setText(jobOffer.getTitle());

        // Nom de l'entreprise
        TextView companyText = findViewById(R.id.company_name_text);
        companyText.setText(jobOffer.getCompanyName());

        // Localisation
        TextView locationText = findViewById(R.id.location_text);
        locationText.setText(jobOffer.getLocation());

        // Type de contrat (Chip)
        Chip contractChip = findViewById(R.id.contract_type_chip);
        contractChip.setText(jobOffer.getContractType());
        setContractChipStyle(contractChip, jobOffer.getContractType());

        // Salaire
        TextView salaryText = findViewById(R.id.salary_text);
        if (jobOffer.getSalaryRange() != null && !jobOffer.getSalaryRange().isEmpty()) {
            salaryText.setText(jobOffer.getSalaryRange());
            salaryText.setVisibility(View.VISIBLE);
        } else {
            salaryText.setVisibility(View.GONE);
        }

        // Date de publication
        TextView dateText = findViewById(R.id.publication_date_text);
        dateText.setText(getString(R.string.published_on, jobOffer.getPublicationDate()));

        // Description complète
        TextView descriptionText = findViewById(R.id.description_text);
        descriptionText.setText(jobOffer.getDescription());
    }

    private void setContractChipStyle(Chip chip, String contractType) {
        int colorRes;
        switch (contractType) {
            case Constants.CONTRACT_CDI:
                colorRes = R.color.chip_cdi;
                break;
            case Constants.CONTRACT_CDD:
                colorRes = R.color.chip_cdd;
                break;
            case Constants.CONTRACT_STAGE:
                colorRes = R.color.chip_stage;
                break;
            case Constants.CONTRACT_TELETRAVAIL:
                colorRes = R.color.chip_teletravail;
                break;
            default:
                colorRes = R.color.chip_default;
        }
        chip.setChipBackgroundColorResource(colorRes);
    }

    private void setupActions() {
        // Bouton favori
        favoriteButton = findViewById(R.id.favorite_button);
        updateFavoriteButton();
        favoriteButton.setOnClickListener(v -> toggleFavorite());

        // Bouton postuler - uniquement pour les chercheurs d'emploi
        ExtendedFloatingActionButton applyButton = findViewById(R.id.apply_button);
        com.jobfinderpro.utils.SessionManager sessionManager = new com.jobfinderpro.utils.SessionManager(this);
        String userRole = sessionManager.getUserRole();

        if (com.jobfinderpro.model.User.ROLE_RECRUITER.equals(userRole)) {
            // Cacher le bouton pour les recruteurs
            applyButton.setVisibility(View.GONE);
        } else {
            // Pour les chercheurs d'emploi
            com.jobfinderpro.data.ApplicationDataSource appDataSource = new com.jobfinderpro.data.ApplicationDataSource(
                    this);
            appDataSource.open();

            long userId = sessionManager.getUserId();
            boolean alreadyApplied = appDataSource.hasAlreadyApplied(jobOffer.getId(), userId);
            appDataSource.close();

            if (alreadyApplied) {
                applyButton.setText("Déjà postulé");
                applyButton.setEnabled(false);
                applyButton.setIconResource(android.R.drawable.checkbox_on_background);
            } else {
                applyButton.setOnClickListener(v -> {
                    // Créer la candidature
                    com.jobfinderpro.data.ApplicationDataSource appDs = new com.jobfinderpro.data.ApplicationDataSource(
                            this);
                    appDs.open();
                    String date = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                            .format(new java.util.Date());
                    long result = appDs.applyToJob(jobOffer.getId(), userId, date);
                    appDs.close();

                    if (result > 0) {
                        Toast.makeText(this,
                                "Candidature envoyée à " + jobOffer.getCompanyName() + " !",
                                Toast.LENGTH_LONG).show();
                        applyButton.setText("Déjà postulé");
                        applyButton.setEnabled(false);
                    } else {
                        Toast.makeText(this, "Erreur lors de l'envoi", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }

        // Bouton partager
        MaterialButton shareButton = findViewById(R.id.share_button);
        if (shareButton != null) {
            shareButton.setOnClickListener(v -> shareJobOffer());
        }
    }

    private void toggleFavorite() {
        isFavorite = dataSource.toggleFavorite(jobOffer.getId());
        jobOffer.setFavorite(isFavorite);
        updateFavoriteButton();

        String message = isFavorite ? getString(R.string.added_to_favorites)
                : getString(R.string.removed_from_favorites);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void updateFavoriteButton() {
        if (isFavorite) {
            favoriteButton.setImageResource(R.drawable.ic_favorite_filled);
            favoriteButton.setContentDescription(getString(R.string.remove_from_favorites));
        } else {
            favoriteButton.setImageResource(R.drawable.ic_favorite);
            favoriteButton.setContentDescription(getString(R.string.add_to_favorites));
        }
    }

    private void shareJobOffer() {
        String shareText = getString(R.string.share_text,
                jobOffer.getTitle(),
                jobOffer.getCompanyName(),
                jobOffer.getLocation());

        android.content.Intent shareIntent = new android.content.Intent();
        shareIntent.setAction(android.content.Intent.ACTION_SEND);
        shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareText);
        shareIntent.setType("text/plain");
        startActivity(android.content.Intent.createChooser(shareIntent, getString(R.string.share_via)));
    }
}
