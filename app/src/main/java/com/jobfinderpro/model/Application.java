package com.jobfinderpro.model;

/**
 * Modèle représentant une candidature à une offre d'emploi.
 */
public class Application {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_VIEWED = "VIEWED";
    public static final String STATUS_CONTACTED = "CONTACTED";

    private long id;
    private long jobOfferId;
    private long applicantId;
    private String applicationDate;
    private String status;

    // Champs additionnels pour l'affichage (jointure)
    private String applicantName;
    private String applicantEmail;
    private String applicantPhone;
    private String jobTitle;
    private String companyName;

    public Application() {
        this.status = STATUS_PENDING;
    }

    public Application(long jobOfferId, long applicantId, String applicationDate) {
        this.jobOfferId = jobOfferId;
        this.applicantId = applicantId;
        this.applicationDate = applicationDate;
        this.status = STATUS_PENDING;
    }

    // Getters et Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getJobOfferId() {
        return jobOfferId;
    }

    public void setJobOfferId(long jobOfferId) {
        this.jobOfferId = jobOfferId;
    }

    public long getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(long applicantId) {
        this.applicantId = applicantId;
    }

    public String getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(String applicationDate) {
        this.applicationDate = applicationDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getApplicantEmail() {
        return applicantEmail;
    }

    public void setApplicantEmail(String applicantEmail) {
        this.applicantEmail = applicantEmail;
    }

    public String getApplicantPhone() {
        return applicantPhone;
    }

    public void setApplicantPhone(String applicantPhone) {
        this.applicantPhone = applicantPhone;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
}
