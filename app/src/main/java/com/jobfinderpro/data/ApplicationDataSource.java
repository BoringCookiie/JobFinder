package com.jobfinderpro.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.jobfinderpro.model.Application;
import com.jobfinderpro.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour les candidatures.
 */
public class ApplicationDataSource {

    private SQLiteDatabase database;
    private final JobOfferDBHelper dbHelper;

    public ApplicationDataSource(Context context) {
        dbHelper = new JobOfferDBHelper(context);
    }

    public void open() {
        database = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    /**
     * Soumet une candidature à une offre d'emploi
     * 
     * @return L'ID de la candidature ou -1 si échec
     */
    public long applyToJob(long jobOfferId, long applicantId, String applicationDate) {
        ContentValues values = new ContentValues();
        values.put(Constants.COLUMN_APP_JOB_OFFER_ID, jobOfferId);
        values.put(Constants.COLUMN_APP_APPLICANT_ID, applicantId);
        values.put(Constants.COLUMN_APP_DATE, applicationDate);
        values.put(Constants.COLUMN_APP_STATUS, Application.STATUS_PENDING);

        return database.insert(Constants.TABLE_APPLICATIONS, null, values);
    }

    /**
     * Vérifie si l'utilisateur a déjà postulé à cette offre
     */
    public boolean hasAlreadyApplied(long jobOfferId, long applicantId) {
        Cursor cursor = database.query(
                Constants.TABLE_APPLICATIONS,
                new String[] { Constants.COLUMN_APP_ID },
                Constants.COLUMN_APP_JOB_OFFER_ID + " = ? AND " + Constants.COLUMN_APP_APPLICANT_ID + " = ?",
                new String[] { String.valueOf(jobOfferId), String.valueOf(applicantId) },
                null, null, null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    /**
     * Récupère le nombre de candidatures pour les offres du recruteur
     */
    public int getApplicationCountForRecruiter(long recruiterId) {
        String query = "SELECT COUNT(*) FROM " + Constants.TABLE_APPLICATIONS + " a " +
                "INNER JOIN " + Constants.TABLE_JOB_OFFERS + " j ON a." + Constants.COLUMN_APP_JOB_OFFER_ID + " = j."
                + Constants.COLUMN_ID + " " +
                "WHERE j." + Constants.COLUMN_RECRUITER_ID + " = ?";

        Cursor cursor = database.rawQuery(query, new String[] { String.valueOf(recruiterId) });
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    /**
     * Récupère toutes les candidatures pour les offres du recruteur
     */
    public List<Application> getApplicationsForRecruiter(long recruiterId) {
        List<Application> applications = new ArrayList<>();

        String query = "SELECT a." + Constants.COLUMN_APP_ID + ", " +
                "a." + Constants.COLUMN_APP_JOB_OFFER_ID + ", " +
                "a." + Constants.COLUMN_APP_APPLICANT_ID + ", " +
                "a." + Constants.COLUMN_APP_DATE + ", " +
                "a." + Constants.COLUMN_APP_STATUS + ", " +
                "u." + Constants.COLUMN_USER_NAME + ", " +
                "u." + Constants.COLUMN_USER_EMAIL + ", " +
                "u." + Constants.COLUMN_USER_PHONE + ", " +
                "j." + Constants.COLUMN_TITLE + ", " +
                "j." + Constants.COLUMN_COMPANY_NAME + " " +
                "FROM " + Constants.TABLE_APPLICATIONS + " a " +
                "INNER JOIN " + Constants.TABLE_USERS + " u ON a." + Constants.COLUMN_APP_APPLICANT_ID + " = u."
                + Constants.COLUMN_USER_ID + " " +
                "INNER JOIN " + Constants.TABLE_JOB_OFFERS + " j ON a." + Constants.COLUMN_APP_JOB_OFFER_ID + " = j."
                + Constants.COLUMN_ID + " " +
                "WHERE j." + Constants.COLUMN_RECRUITER_ID + " = ? " +
                "ORDER BY a." + Constants.COLUMN_APP_DATE + " DESC";

        Cursor cursor = database.rawQuery(query, new String[] { String.valueOf(recruiterId) });

        if (cursor.moveToFirst()) {
            do {
                Application app = new Application();
                app.setId(cursor.getLong(0));
                app.setJobOfferId(cursor.getLong(1));
                app.setApplicantId(cursor.getLong(2));
                app.setApplicationDate(cursor.getString(3));
                app.setStatus(cursor.getString(4));
                app.setApplicantName(cursor.getString(5));
                app.setApplicantEmail(cursor.getString(6));
                app.setApplicantPhone(cursor.getString(7));
                app.setJobTitle(cursor.getString(8));
                app.setCompanyName(cursor.getString(9));
                applications.add(app);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return applications;
    }

    /**
     * Met à jour le statut d'une candidature
     */
    public boolean updateApplicationStatus(long applicationId, String status) {
        ContentValues values = new ContentValues();
        values.put(Constants.COLUMN_APP_STATUS, status);

        int rowsAffected = database.update(
                Constants.TABLE_APPLICATIONS,
                values,
                Constants.COLUMN_APP_ID + " = ?",
                new String[] { String.valueOf(applicationId) });

        return rowsAffected > 0;
    }
}
