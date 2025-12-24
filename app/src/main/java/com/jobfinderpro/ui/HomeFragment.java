package com.jobfinderpro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.jobfinderpro.R;
import com.jobfinderpro.data.JobOfferDataSource;
import com.jobfinderpro.model.JobOffer;
import com.jobfinderpro.ui.adapter.JobOfferAdapter;
import com.jobfinderpro.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment d'accueil avec recherche et filtres.
 * Affiche la liste des offres d'emploi avec possibilité de recherche et
 * filtrage.
 */
public class HomeFragment extends Fragment implements JobOfferAdapter.OnJobOfferClickListener {

    private RecyclerView recyclerView;
    private JobOfferAdapter adapter;
    private JobOfferDataSource dataSource;
    private EditText searchEditText;
    private ChipGroup filterChipGroup;
    private TextView resultCountText;
    private View emptyStateView;

    private String currentSearchQuery = "";
    private List<String> selectedFilters = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialiser la source de données
        dataSource = new JobOfferDataSource(requireContext());
        dataSource.open();

        // Initialiser les vues
        initViews(view);
        setupSearch();
        setupFilters();
        setupRecyclerView();

        // Charger les données initiales
        loadJobOffers();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Recharger les données quand on revient sur le fragment
        if (dataSource != null) {
            loadJobOffers();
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
        searchEditText = view.findViewById(R.id.search_edit_text);
        filterChipGroup = view.findViewById(R.id.filter_chip_group);
        recyclerView = view.findViewById(R.id.jobs_recycler_view);
        resultCountText = view.findViewById(R.id.result_count_text);
        emptyStateView = view.findViewById(R.id.empty_state_layout);
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                currentSearchQuery = s.toString();
                loadJobOffers();
            }
        });
    }

    private void setupFilters() {
        // Configurer les chips de filtre
        Chip chipCdi = filterChipGroup.findViewById(R.id.chip_cdi);
        Chip chipCdd = filterChipGroup.findViewById(R.id.chip_cdd);
        Chip chipStage = filterChipGroup.findViewById(R.id.chip_stage);
        Chip chipTeletravail = filterChipGroup.findViewById(R.id.chip_teletravail);

        View.OnClickListener chipClickListener = v -> {
            updateSelectedFilters();
            loadJobOffers();
        };

        if (chipCdi != null)
            chipCdi.setOnClickListener(chipClickListener);
        if (chipCdd != null)
            chipCdd.setOnClickListener(chipClickListener);
        if (chipStage != null)
            chipStage.setOnClickListener(chipClickListener);
        if (chipTeletravail != null)
            chipTeletravail.setOnClickListener(chipClickListener);
    }

    private void updateSelectedFilters() {
        selectedFilters.clear();

        Chip chipCdi = filterChipGroup.findViewById(R.id.chip_cdi);
        Chip chipCdd = filterChipGroup.findViewById(R.id.chip_cdd);
        Chip chipStage = filterChipGroup.findViewById(R.id.chip_stage);
        Chip chipTeletravail = filterChipGroup.findViewById(R.id.chip_teletravail);

        if (chipCdi != null && chipCdi.isChecked()) {
            selectedFilters.add(Constants.CONTRACT_CDI);
        }
        if (chipCdd != null && chipCdd.isChecked()) {
            selectedFilters.add(Constants.CONTRACT_CDD);
        }
        if (chipStage != null && chipStage.isChecked()) {
            selectedFilters.add(Constants.CONTRACT_STAGE);
        }
        if (chipTeletravail != null && chipTeletravail.isChecked()) {
            selectedFilters.add(Constants.CONTRACT_TELETRAVAIL);
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new JobOfferAdapter(requireContext(), new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);
    }

    private void loadJobOffers() {
        List<JobOffer> jobOffers;

        if (currentSearchQuery.isEmpty() && selectedFilters.isEmpty()) {
            // Pas de filtres, récupérer toutes les offres
            jobOffers = dataSource.getAllJobOffers();
        } else {
            // Recherche avec filtres
            jobOffers = dataSource.searchWithFilters(currentSearchQuery, selectedFilters);
        }

        adapter.updateData(jobOffers);
        updateResultCount(jobOffers.size());
        updateEmptyState(jobOffers.isEmpty());
    }

    private void updateResultCount(int count) {
        if (count == 0) {
            resultCountText.setText(R.string.no_results);
        } else if (count == 1) {
            resultCountText.setText(R.string.one_result);
        } else {
            resultCountText.setText(getString(R.string.results_count, count));
        }
    }

    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            recyclerView.setVisibility(View.GONE);
            emptyStateView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyStateView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onJobOfferClick(JobOffer jobOffer) {
        // Ouvrir l'écran de détail
        Intent intent = new Intent(requireContext(), JobDetailActivity.class);
        intent.putExtra(Constants.EXTRA_JOB_OFFER, jobOffer);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(JobOffer jobOffer, int position) {
        // Basculer l'état favori
        boolean newState = dataSource.toggleFavorite(jobOffer.getId());
        jobOffer.setFavorite(newState);
        adapter.notifyItemChanged(position);
    }
}
