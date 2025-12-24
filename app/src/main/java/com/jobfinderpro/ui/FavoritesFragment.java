package com.jobfinderpro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jobfinderpro.R;
import com.jobfinderpro.data.JobOfferDataSource;
import com.jobfinderpro.model.JobOffer;
import com.jobfinderpro.ui.adapter.JobOfferAdapter;
import com.jobfinderpro.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment affichant les offres d'emploi mises en favoris.
 */
public class FavoritesFragment extends Fragment implements JobOfferAdapter.OnJobOfferClickListener {

    private RecyclerView recyclerView;
    private JobOfferAdapter adapter;
    private JobOfferDataSource dataSource;
    private View emptyStateView;
    private TextView favoritesCountText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialiser la source de données
        dataSource = new JobOfferDataSource(requireContext());
        dataSource.open();

        // Initialiser les vues
        initViews(view);
        setupRecyclerView();

        // Charger les favoris
        loadFavorites();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Recharger les favoris quand on revient sur le fragment
        if (dataSource != null) {
            loadFavorites();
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
        recyclerView = view.findViewById(R.id.favorites_recycler_view);
        emptyStateView = view.findViewById(R.id.empty_state_layout);
        favoritesCountText = view.findViewById(R.id.favorites_count_text);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new JobOfferAdapter(requireContext(), new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);
    }

    private void loadFavorites() {
        List<JobOffer> favorites = dataSource.getFavorites();
        adapter.updateData(favorites);
        updateFavoritesCount(favorites.size());
        updateEmptyState(favorites.isEmpty());
    }

    private void updateFavoritesCount(int count) {
        if (count == 0) {
            favoritesCountText.setText(R.string.no_favorites);
        } else if (count == 1) {
            favoritesCountText.setText(R.string.one_favorite);
        } else {
            favoritesCountText.setText(getString(R.string.favorites_count, count));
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
        // Retirer des favoris
        dataSource.toggleFavorite(jobOffer.getId());
        // Recharger la liste
        loadFavorites();
    }
}
