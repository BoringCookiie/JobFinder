package com.jobfinderpro.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Modèle représentant une offre d'emploi.
 * Implémente Parcelable pour le passage entre activités.
 */
public class JobOffer implements Parcelable {

    private long id;
    private String title;
    private String description;
    private String companyName;
    private String location;
    private String contractType;
    private String salaryRange;
    private String publicationDate;
    private String imageUrl;
    private boolean isFavorite;

    // Constructeur par défaut
    public JobOffer() {
    }

    // Constructeur complet
    public JobOffer(long id, String title, String description, String companyName,
            String location, String contractType, String salaryRange,
            String publicationDate, String imageUrl, boolean isFavorite) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.companyName = companyName;
        this.location = location;
        this.contractType = contractType;
        this.salaryRange = salaryRange;
        this.publicationDate = publicationDate;
        this.imageUrl = imageUrl;
        this.isFavorite = isFavorite;
    }

    // Constructeur Parcelable
    protected JobOffer(Parcel in) {
        id = in.readLong();
        title = in.readString();
        description = in.readString();
        companyName = in.readString();
        location = in.readString();
        contractType = in.readString();
        salaryRange = in.readString();
        publicationDate = in.readString();
        imageUrl = in.readString();
        isFavorite = in.readByte() != 0;
    }

    public static final Creator<JobOffer> CREATOR = new Creator<JobOffer>() {
        @Override
        public JobOffer createFromParcel(Parcel in) {
            return new JobOffer(in);
        }

        @Override
        public JobOffer[] newArray(int size) {
            return new JobOffer[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeString(title);
        dest.writeString(description);
        dest.writeString(companyName);
        dest.writeString(location);
        dest.writeString(contractType);
        dest.writeString(salaryRange);
        dest.writeString(publicationDate);
        dest.writeString(imageUrl);
        dest.writeByte((byte) (isFavorite ? 1 : 0));
    }

    // Getters et Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getContractType() {
        return contractType;
    }

    public void setContractType(String contractType) {
        this.contractType = contractType;
    }

    public String getSalaryRange() {
        return salaryRange;
    }

    public void setSalaryRange(String salaryRange) {
        this.salaryRange = salaryRange;
    }

    public String getPublicationDate() {
        return publicationDate;
    }

    public void setPublicationDate(String publicationDate) {
        this.publicationDate = publicationDate;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    @Override
    public String toString() {
        return "JobOffer{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", companyName='" + companyName + '\'' +
                ", location='" + location + '\'' +
                ", contractType='" + contractType + '\'' +
                '}';
    }
}
