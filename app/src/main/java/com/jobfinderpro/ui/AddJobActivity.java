package com.jobfinderpro.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.jobfinderpro.R;
import com.jobfinderpro.data.JobOfferDataSource;
import com.jobfinderpro.model.JobOffer;
import com.jobfinderpro.utils.Constants;
import com.jobfinderpro.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddJobActivity extends AppCompatActivity {

    private TextInputEditText titleInput, companyInput, locationInput, salaryInput, descriptionInput;
    private RadioGroup contractGroup;
    private JobOfferDataSource dataSource;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_job);

        dataSource = new JobOfferDataSource(this);
        dataSource.open();
        sessionManager = new SessionManager(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        titleInput = findViewById(R.id.offer_title_input);
        companyInput = findViewById(R.id.company_input);
        locationInput = findViewById(R.id.location_input);
        salaryInput = findViewById(R.id.salary_input);
        descriptionInput = findViewById(R.id.description_input);
        contractGroup = findViewById(R.id.contract_group);
    }

    private void setupListeners() {
        Button submitButton = findViewById(R.id.submit_button);
        submitButton.setOnClickListener(v -> submitJobOffer());
    }

    private void submitJobOffer() {
        String title = titleInput.getText().toString().trim();
        String company = companyInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String salary = salaryInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();

        if (title.isEmpty() || company.isEmpty() || location.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir les champs obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        String contractType = Constants.CONTRACT_CDI;
        int checkedId = contractGroup.getCheckedRadioButtonId();
        if (checkedId == R.id.contract_cdd)
            contractType = Constants.CONTRACT_CDD;
        else if (checkedId == R.id.contract_stage)
            contractType = Constants.CONTRACT_STAGE;

        // Date du jour
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Image par défaut pour l'instant (générée via ui-avatars)
        String imageUrl = "https://ui-avatars.com/api/?name=" + company.substring(0, Math.min(2, company.length())) +
                "&background=random&color=fff&size=128";

        JobOffer newJob = new JobOffer();
        newJob.setTitle(title);
        newJob.setCompanyName(company);
        newJob.setLocation(location);
        newJob.setSalaryRange(salary.isEmpty() ? "Non spécifié" : salary);
        newJob.setDescription(description);
        newJob.setContractType(contractType);
        newJob.setPublicationDate(currentDate);
        newJob.setImageUrl(imageUrl);

        long recruiterId = sessionManager.getUserId();
        long result = dataSource.insertJobOffer(newJob, recruiterId);

        if (result != -1) {
            Toast.makeText(this, "Offre publiée avec succès !", Toast.LENGTH_SHORT).show();
            finish(); // Retour à l'écran précédent
        } else {
            Toast.makeText(this, "Erreur lors de la publication", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dataSource.close();
    }
}
