package com.jobfinderpro.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jobfinderpro.R;
import com.jobfinderpro.data.ApplicationDataSource;
import com.jobfinderpro.model.Application;
import com.jobfinderpro.utils.SessionManager;

import java.util.List;

public class ApplicationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView emptyText;
    private ApplicationDataSource dataSource;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applications);

        sessionManager = new SessionManager(this);
        dataSource = new ApplicationDataSource(this);
        dataSource.open();

        setupToolbar();
        initViews();
        loadApplications();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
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
        recyclerView = findViewById(R.id.applications_recycler);
        emptyText = findViewById(R.id.empty_text);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadApplications() {
        long recruiterId = sessionManager.getUserId();
        List<Application> applications = dataSource.getApplicationsForRecruiter(recruiterId);

        if (applications.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyText.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyText.setVisibility(View.GONE);
            ApplicationAdapter adapter = new ApplicationAdapter(applications, this::onContactClick);
            recyclerView.setAdapter(adapter);
        }
    }

    private void onContactClick(Application application) {
        String phone = application.getApplicantPhone();
        if (phone != null && !phone.isEmpty()) {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phone));
            startActivity(intent);
        } else {
            // Fallback to email if no phone
            String email = application.getApplicantEmail();
            if (email != null && !email.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:" + email));
                intent.putExtra(Intent.EXTRA_SUBJECT, "Concernant votre candidature - " + application.getJobTitle());
                startActivity(intent);
            }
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
