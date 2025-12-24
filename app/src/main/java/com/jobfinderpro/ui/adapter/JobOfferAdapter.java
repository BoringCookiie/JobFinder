package com.jobfinderpro.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.jobfinderpro.R;
import com.jobfinderpro.model.JobOffer;
import com.jobfinderpro.utils.Constants;

import java.util.List;

/**
 * Adapter RecyclerView pour afficher les offres d'emploi en cartes.
 */
public class JobOfferAdapter extends RecyclerView.Adapter<JobOfferAdapter.JobOfferViewHolder> {

    private final Context context;
    private List<JobOffer> jobOffers;
    private final OnJobOfferClickListener listener;

    public interface OnJobOfferClickListener {
        void onJobOfferClick(JobOffer jobOffer);

        void onFavoriteClick(JobOffer jobOffer, int position);
    }

    public JobOfferAdapter(Context context, List<JobOffer> jobOffers, OnJobOfferClickListener listener) {
        this.context = context;
        this.jobOffers = jobOffers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public JobOfferViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_job_offer, parent, false);
        return new JobOfferViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobOfferViewHolder holder, int position) {
        JobOffer jobOffer = jobOffers.get(position);
        holder.bind(jobOffer, position);
    }

    @Override
    public int getItemCount() {
        return jobOffers != null ? jobOffers.size() : 0;
    }

    public void updateData(List<JobOffer> newJobOffers) {
        this.jobOffers = newJobOffers;
        notifyDataSetChanged();
    }

    class JobOfferViewHolder extends RecyclerView.ViewHolder {

        private final MaterialCardView cardView;
        private final ImageView companyImage;
        private final TextView titleText;
        private final TextView companyText;
        private final TextView locationText;
        private final Chip contractChip;
        private final TextView salaryText;
        private final TextView dateText;
        private final ImageButton favoriteButton;

        public JobOfferViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.job_card);
            companyImage = itemView.findViewById(R.id.company_image);
            titleText = itemView.findViewById(R.id.job_title_text);
            companyText = itemView.findViewById(R.id.company_name_text);
            locationText = itemView.findViewById(R.id.location_text);
            contractChip = itemView.findViewById(R.id.contract_type_chip);
            salaryText = itemView.findViewById(R.id.salary_text);
            dateText = itemView.findViewById(R.id.date_text);
            favoriteButton = itemView.findViewById(R.id.favorite_button);
        }

        public void bind(JobOffer jobOffer, int position) {
            // Titre du poste
            titleText.setText(jobOffer.getTitle());

            // Nom de l'entreprise
            companyText.setText(jobOffer.getCompanyName());

            // Localisation
            locationText.setText(jobOffer.getLocation());

            // Type de contrat
            contractChip.setText(jobOffer.getContractType());
            setContractChipStyle(contractChip, jobOffer.getContractType());

            // Salaire
            if (jobOffer.getSalaryRange() != null && !jobOffer.getSalaryRange().isEmpty()) {
                salaryText.setText(jobOffer.getSalaryRange());
                salaryText.setVisibility(View.VISIBLE);
            } else {
                salaryText.setVisibility(View.GONE);
            }

            // Date de publication
            dateText.setText(jobOffer.getPublicationDate());

            // Image de l'entreprise avec Glide
            if (jobOffer.getImageUrl() != null && !jobOffer.getImageUrl().isEmpty()) {
                Glide.with(context)
                        .load(jobOffer.getImageUrl())
                        .transition(DrawableTransitionOptions.withCrossFade())
                        .placeholder(R.drawable.ic_company_placeholder)
                        .error(R.drawable.ic_company_placeholder)
                        .circleCrop()
                        .into(companyImage);
            } else {
                companyImage.setImageResource(R.drawable.ic_company_placeholder);
            }

            // État favori
            updateFavoriteIcon(jobOffer.isFavorite());

            // Click listeners
            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onJobOfferClick(jobOffer);
                }
            });

            favoriteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteClick(jobOffer, position);
                }
            });
        }

        private void updateFavoriteIcon(boolean isFavorite) {
            if (isFavorite) {
                favoriteButton.setImageResource(R.drawable.ic_favorite_filled);
            } else {
                favoriteButton.setImageResource(R.drawable.ic_favorite);
            }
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
    }
}
