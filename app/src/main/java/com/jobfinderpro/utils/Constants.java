package com.jobfinderpro.utils;

/**
 * Constantes utilisées dans l'application JobFinder Pro.
 */
public class Constants {

    // Base de données
    public static final String DATABASE_NAME = "jobfinder_pro.db";
    public static final int DATABASE_VERSION = 3;

    // Table job_offers
    public static final String TABLE_JOB_OFFERS = "job_offers";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_COMPANY_NAME = "company_name";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_CONTRACT_TYPE = "contract_type";
    public static final String COLUMN_SALARY_RANGE = "salary_range";
    public static final String COLUMN_PUBLICATION_DATE = "publication_date";
    public static final String COLUMN_IMAGE_URL = "image_url";
    public static final String COLUMN_IS_FAVORITE = "is_favorite";
    public static final String COLUMN_RECRUITER_ID = "recruiter_id";

    // Table users
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "_id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PHONE = "phone";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_ROLE = "role";

    // Table applications
    public static final String TABLE_APPLICATIONS = "applications";
    public static final String COLUMN_APP_ID = "_id";
    public static final String COLUMN_APP_JOB_OFFER_ID = "job_offer_id";
    public static final String COLUMN_APP_APPLICANT_ID = "applicant_id";
    public static final String COLUMN_APP_DATE = "application_date";
    public static final String COLUMN_APP_STATUS = "status";

    // Types de contrat
    public static final String CONTRACT_CDI = "CDI";
    public static final String CONTRACT_CDD = "CDD";
    public static final String CONTRACT_STAGE = "Stage";
    public static final String CONTRACT_TELETRAVAIL = "Télétravail";

    // Intent extras
    public static final String EXTRA_JOB_OFFER = "extra_job_offer";
    public static final String EXTRA_JOB_ID = "extra_job_id";

    // Shared Preferences
    public static final String PREFS_NAME = "jobfinder_prefs";
    public static final String PREF_IS_LOGGED_IN = "is_logged_in";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USER_NAME = "user_name";
    public static final String PREF_USER_EMAIL = "user_email";
    public static final String PREF_USER_ROLE = "user_role";

    private Constants() {
        // Empêcher l'instanciation
    }
}
