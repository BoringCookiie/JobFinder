package com.jobfinderpro.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.jobfinderpro.model.JobOffer;
import com.jobfinderpro.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour les opérations CRUD sur les offres d'emploi.
 * Fournit une couche d'abstraction entre l'application et la base de données.
 */
public class JobOfferDataSource {

    private SQLiteDatabase database;
    private final JobOfferDBHelper dbHelper;

    // Colonnes à récupérer dans les requêtes
    private final String[] allColumns = {
            Constants.COLUMN_ID,
            Constants.COLUMN_TITLE,
            Constants.COLUMN_DESCRIPTION,
            Constants.COLUMN_COMPANY_NAME,
            Constants.COLUMN_LOCATION,
            Constants.COLUMN_CONTRACT_TYPE,
            Constants.COLUMN_SALARY_RANGE,
            Constants.COLUMN_PUBLICATION_DATE,
            Constants.COLUMN_IMAGE_URL,
            Constants.COLUMN_IS_FAVORITE
    };

    public JobOfferDataSource(Context context) {
        dbHelper = new JobOfferDBHelper(context);
    }

    /**
     * Ouvre la connexion à la base de données en écriture
     */
    public void open() {
        database = dbHelper.getWritableDatabase();
    }

    /**
     * Ferme la connexion à la base de données
     */
    public void close() {
        dbHelper.close();
    }

    /**
     * Récupère toutes les offres d'emploi triées par date de publication
     * décroissante
     */
    public List<JobOffer> getAllJobOffers() {
        List<JobOffer> jobOffers = new ArrayList<>();

        Cursor cursor = database.query(
                Constants.TABLE_JOB_OFFERS,
                allColumns,
                null,
                null,
                null,
                null,
                Constants.COLUMN_PUBLICATION_DATE + " DESC");

        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            JobOffer jobOffer = cursorToJobOffer(cursor);
            jobOffers.add(jobOffer);
            cursor.moveToNext();
        }
        cursor.close();

        return jobOffers;
    }

    /**
     * Récupère une offre d'emploi par son ID
     */
    public JobOffer getJobOfferById(long id) {
        Cursor cursor = database.query(
                Constants.TABLE_JOB_OFFERS,
                allColumns,
                Constants.COLUMN_ID + " = ?",
                new String[] { String.valueOf(id) },
                null,
                null,
                null);

        JobOffer jobOffer = null;
        if (cursor.moveToFirst()) {
            jobOffer = cursorToJobOffer(cursor);
        }
        cursor.close();

        return jobOffer;
    }

    /**
     * Recherche des offres par mot-clé (titre, description, entreprise, lieu)
     */
    public List<JobOffer> searchJobOffers(String query) {
        List<JobOffer> jobOffers = new ArrayList<>();

        if (query == null || query.trim().isEmpty()) {
            return getAllJobOffers();
        }

        String searchQuery = "%" + query.trim().toLowerCase() + "%";

        String selection = "LOWER(" + Constants.COLUMN_TITLE + ") LIKE ? OR " +
                "LOWER(" + Constants.COLUMN_DESCRIPTION + ") LIKE ? OR " +
                "LOWER(" + Constants.COLUMN_COMPANY_NAME + ") LIKE ? OR " +
                "LOWER(" + Constants.COLUMN_LOCATION + ") LIKE ?";

        String[] selectionArgs = { searchQuery, searchQuery, searchQuery, searchQuery };

        Cursor cursor = database.query(
                Constants.TABLE_JOB_OFFERS,
                allColumns,
                selection,
                selectionArgs,
                null,
                null,
                Constants.COLUMN_PUBLICATION_DATE + " DESC");

        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            JobOffer jobOffer = cursorToJobOffer(cursor);
            jobOffers.add(jobOffer);
            cursor.moveToNext();
        }
        cursor.close();

        return jobOffers;
    }

    /**
     * Filtre les offres par types de contrat
     */
    public List<JobOffer> filterByContractType(List<String> contractTypes) {
        List<JobOffer> jobOffers = new ArrayList<>();

        if (contractTypes == null || contractTypes.isEmpty()) {
            return getAllJobOffers();
        }

        StringBuilder selection = new StringBuilder();
        String[] selectionArgs = new String[contractTypes.size()];

        for (int i = 0; i < contractTypes.size(); i++) {
            if (i > 0) {
                selection.append(" OR ");
            }
            selection.append(Constants.COLUMN_CONTRACT_TYPE).append(" = ?");
            selectionArgs[i] = contractTypes.get(i);
        }

        Cursor cursor = database.query(
                Constants.TABLE_JOB_OFFERS,
                allColumns,
                selection.toString(),
                selectionArgs,
                null,
                null,
                Constants.COLUMN_PUBLICATION_DATE + " DESC");

        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            JobOffer jobOffer = cursorToJobOffer(cursor);
            jobOffers.add(jobOffer);
            cursor.moveToNext();
        }
        cursor.close();

        return jobOffers;
    }

    /**
     * Recherche avec filtres combinés
     */
    public List<JobOffer> searchWithFilters(String query, List<String> contractTypes) {
        List<JobOffer> jobOffers = new ArrayList<>();

        StringBuilder selection = new StringBuilder();
        List<String> selectionArgsList = new ArrayList<>();

        // Ajouter la recherche par mot-clé
        if (query != null && !query.trim().isEmpty()) {
            String searchQuery = "%" + query.trim().toLowerCase() + "%";
            selection.append("(LOWER(").append(Constants.COLUMN_TITLE).append(") LIKE ? OR ");
            selection.append("LOWER(").append(Constants.COLUMN_DESCRIPTION).append(") LIKE ? OR ");
            selection.append("LOWER(").append(Constants.COLUMN_COMPANY_NAME).append(") LIKE ? OR ");
            selection.append("LOWER(").append(Constants.COLUMN_LOCATION).append(") LIKE ?)");
            selectionArgsList.add(searchQuery);
            selectionArgsList.add(searchQuery);
            selectionArgsList.add(searchQuery);
            selectionArgsList.add(searchQuery);
        }

        // Ajouter les filtres de type de contrat
        if (contractTypes != null && !contractTypes.isEmpty()) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }
            selection.append("(");
            for (int i = 0; i < contractTypes.size(); i++) {
                if (i > 0) {
                    selection.append(" OR ");
                }
                selection.append(Constants.COLUMN_CONTRACT_TYPE).append(" = ?");
                selectionArgsList.add(contractTypes.get(i));
            }
            selection.append(")");
        }

        String selectionStr = selection.length() > 0 ? selection.toString() : null;
        String[] selectionArgs = selectionArgsList.isEmpty() ? null : selectionArgsList.toArray(new String[0]);

        Cursor cursor = database.query(
                Constants.TABLE_JOB_OFFERS,
                allColumns,
                selectionStr,
                selectionArgs,
                null,
                null,
                Constants.COLUMN_PUBLICATION_DATE + " DESC");

        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            JobOffer jobOffer = cursorToJobOffer(cursor);
            jobOffers.add(jobOffer);
            cursor.moveToNext();
        }
        cursor.close();

        return jobOffers;
    }

    /**
     * Récupère toutes les offres favorites
     */
    public List<JobOffer> getFavorites() {
        List<JobOffer> favorites = new ArrayList<>();

        Cursor cursor = database.query(
                Constants.TABLE_JOB_OFFERS,
                allColumns,
                Constants.COLUMN_IS_FAVORITE + " = 1",
                null,
                null,
                null,
                Constants.COLUMN_PUBLICATION_DATE + " DESC");

        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            JobOffer jobOffer = cursorToJobOffer(cursor);
            favorites.add(jobOffer);
            cursor.moveToNext();
        }
        cursor.close();

        return favorites;
    }

    /**
     * Bascule l'état favori d'une offre
     * 
     * @return le nouvel état favori (true = favori, false = non favori)
     */
    public boolean toggleFavorite(long id) {
        // Récupérer l'état actuel
        JobOffer jobOffer = getJobOfferById(id);
        if (jobOffer == null) {
            return false;
        }

        // Inverser l'état
        boolean newFavoriteState = !jobOffer.isFavorite();

        ContentValues values = new ContentValues();
        values.put(Constants.COLUMN_IS_FAVORITE, newFavoriteState ? 1 : 0);

        database.update(
                Constants.TABLE_JOB_OFFERS,
                values,
                Constants.COLUMN_ID + " = ?",
                new String[] { String.valueOf(id) });

        return newFavoriteState;
    }

    /**
     * Met à jour l'état favori d'une offre
     */
    public void setFavorite(long id, boolean isFavorite) {
        ContentValues values = new ContentValues();
        values.put(Constants.COLUMN_IS_FAVORITE, isFavorite ? 1 : 0);

        database.update(
                Constants.TABLE_JOB_OFFERS,
                values,
                Constants.COLUMN_ID + " = ?",
                new String[] { String.valueOf(id) });
    }

    /**
     * Compte le nombre total d'offres
     */
    public int getJobOffersCount() {
        Cursor cursor = database.rawQuery(
                "SELECT COUNT(*) FROM " + Constants.TABLE_JOB_OFFERS,
                null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();

        return count;
    }

    /**
     * Compte le nombre de favoris
     */
    public int getFavoritesCount() {
        Cursor cursor = database.rawQuery(
                "SELECT COUNT(*) FROM " + Constants.TABLE_JOB_OFFERS +
                        " WHERE " + Constants.COLUMN_IS_FAVORITE + " = 1",
                null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();

        return count;
    }

    /**
     * Convertit un Cursor en objet JobOffer
     */
    private JobOffer cursorToJobOffer(Cursor cursor) {
        JobOffer jobOffer = new JobOffer();

        int idIndex = cursor.getColumnIndex(Constants.COLUMN_ID);
        int titleIndex = cursor.getColumnIndex(Constants.COLUMN_TITLE);
        int descriptionIndex = cursor.getColumnIndex(Constants.COLUMN_DESCRIPTION);
        int companyNameIndex = cursor.getColumnIndex(Constants.COLUMN_COMPANY_NAME);
        int locationIndex = cursor.getColumnIndex(Constants.COLUMN_LOCATION);
        int contractTypeIndex = cursor.getColumnIndex(Constants.COLUMN_CONTRACT_TYPE);
        int salaryRangeIndex = cursor.getColumnIndex(Constants.COLUMN_SALARY_RANGE);
        int publicationDateIndex = cursor.getColumnIndex(Constants.COLUMN_PUBLICATION_DATE);
        int imageUrlIndex = cursor.getColumnIndex(Constants.COLUMN_IMAGE_URL);
        int isFavoriteIndex = cursor.getColumnIndex(Constants.COLUMN_IS_FAVORITE);

        if (idIndex >= 0)
            jobOffer.setId(cursor.getLong(idIndex));
        if (titleIndex >= 0)
            jobOffer.setTitle(cursor.getString(titleIndex));
        if (descriptionIndex >= 0)
            jobOffer.setDescription(cursor.getString(descriptionIndex));
        if (companyNameIndex >= 0)
            jobOffer.setCompanyName(cursor.getString(companyNameIndex));
        if (locationIndex >= 0)
            jobOffer.setLocation(cursor.getString(locationIndex));
        if (contractTypeIndex >= 0)
            jobOffer.setContractType(cursor.getString(contractTypeIndex));
        if (salaryRangeIndex >= 0)
            jobOffer.setSalaryRange(cursor.getString(salaryRangeIndex));
        if (publicationDateIndex >= 0)
            jobOffer.setPublicationDate(cursor.getString(publicationDateIndex));
        if (imageUrlIndex >= 0)
            jobOffer.setImageUrl(cursor.getString(imageUrlIndex));
        if (isFavoriteIndex >= 0)
            jobOffer.setFavorite(cursor.getInt(isFavoriteIndex) == 1);

        return jobOffer;
    }

    /**
     * Insère une nouvelle offre d'emploi (pour les recruteurs)
     */
    public long insertJobOffer(JobOffer jobOffer, long recruiterId) {
        ContentValues values = new ContentValues();
        values.put(Constants.COLUMN_TITLE, jobOffer.getTitle());
        values.put(Constants.COLUMN_DESCRIPTION, jobOffer.getDescription());
        values.put(Constants.COLUMN_COMPANY_NAME, jobOffer.getCompanyName());
        values.put(Constants.COLUMN_LOCATION, jobOffer.getLocation());
        values.put(Constants.COLUMN_CONTRACT_TYPE, jobOffer.getContractType());
        values.put(Constants.COLUMN_SALARY_RANGE, jobOffer.getSalaryRange());
        values.put(Constants.COLUMN_PUBLICATION_DATE, jobOffer.getPublicationDate());
        values.put(Constants.COLUMN_IMAGE_URL, jobOffer.getImageUrl());
        values.put(Constants.COLUMN_IS_FAVORITE, 0);
        values.put(Constants.COLUMN_RECRUITER_ID, recruiterId);

        return database.insert(Constants.TABLE_JOB_OFFERS, null, values);
    }
}
