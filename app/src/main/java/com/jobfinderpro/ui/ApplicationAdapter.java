package com.jobfinderpro.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jobfinderpro.R;
import com.jobfinderpro.model.Application;

import java.util.List;

public class ApplicationAdapter extends RecyclerView.Adapter<ApplicationAdapter.ViewHolder> {

    private final List<Application> applications;
    private final OnContactClickListener listener;

    public interface OnContactClickListener {
        void onContactClick(Application application);
    }

    public ApplicationAdapter(List<Application> applications, OnContactClickListener listener) {
        this.applications = applications;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_application, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Application app = applications.get(position);
        holder.bind(app, listener);
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView jobTitleText;
        private final TextView applicantNameText;
        private final TextView applicationDateText;
        private final TextView applicantEmailText;
        private final TextView applicantPhoneText;
        private final Button contactButton;

        ViewHolder(View itemView) {
            super(itemView);
            jobTitleText = itemView.findViewById(R.id.job_title_text);
            applicantNameText = itemView.findViewById(R.id.applicant_name_text);
            applicationDateText = itemView.findViewById(R.id.application_date_text);
            applicantEmailText = itemView.findViewById(R.id.applicant_email_text);
            applicantPhoneText = itemView.findViewById(R.id.applicant_phone_text);
            contactButton = itemView.findViewById(R.id.contact_button);
        }

        void bind(Application app, OnContactClickListener listener) {
            jobTitleText.setText(app.getJobTitle());
            applicantNameText.setText(app.getApplicantName());
            applicationDateText.setText("Postulé le " + app.getApplicationDate());

            String email = app.getApplicantEmail();
            applicantEmailText.setText(email != null ? email : "Non renseigné");

            String phone = app.getApplicantPhone();
            applicantPhoneText.setText(phone != null && !phone.isEmpty() ? phone : "Non renseigné");

            contactButton.setOnClickListener(v -> listener.onContactClick(app));
        }
    }
}
