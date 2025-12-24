package com.jobfinderpro.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.jobfinderpro.model.User;
import com.jobfinderpro.utils.Constants;

/**
 * Data Access Object pour les opérations sur les utilisateurs (Auth).
 */
public class UserDataSource {

    private SQLiteDatabase database;
    private final JobOfferDBHelper dbHelper;

    private final String[] allColumns = {
            Constants.COLUMN_USER_ID,
            Constants.COLUMN_USER_NAME,
            Constants.COLUMN_USER_EMAIL,
            Constants.COLUMN_USER_PHONE,
            Constants.COLUMN_USER_PASSWORD,
            Constants.COLUMN_USER_ROLE
    };

    public UserDataSource(Context context) {
        dbHelper = new JobOfferDBHelper(context);
    }

    public void open() {
        database = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    /**
     * Inscrit un nouvel utilisateur
     * 
     * @return L'ID du nouvel utilisateur ou -1 si échec
     */
    public long registerUser(User user) {
        ContentValues values = new ContentValues();
        values.put(Constants.COLUMN_USER_NAME, user.getName());
        values.put(Constants.COLUMN_USER_EMAIL, user.getEmail());
        values.put(Constants.COLUMN_USER_PHONE, user.getPhone());
        values.put(Constants.COLUMN_USER_PASSWORD, user.getPassword());
        values.put(Constants.COLUMN_USER_ROLE, user.getRole());

        return database.insert(Constants.TABLE_USERS, null, values);
    }

    /**
     * Vérifie les identifiants pour la connexion
     * 
     * @return L'objet User si succès, null sinon
     */
    public User login(String email, String password) {
        Cursor cursor = database.query(
                Constants.TABLE_USERS,
                allColumns,
                Constants.COLUMN_USER_EMAIL + " = ? AND " + Constants.COLUMN_USER_PASSWORD + " = ?",
                new String[] { email, password },
                null,
                null,
                null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    /**
     * Vérifie si un email existe déjà
     */
    public boolean isEmailExists(String email) {
        Cursor cursor = database.query(
                Constants.TABLE_USERS,
                new String[] { Constants.COLUMN_USER_ID },
                Constants.COLUMN_USER_EMAIL + " = ?",
                new String[] { email },
                null,
                null,
                null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    /**
     * Récupère un utilisateur par son ID
     */
    public User getUserById(long id) {
        Cursor cursor = database.query(
                Constants.TABLE_USERS,
                allColumns,
                Constants.COLUMN_USER_ID + " = ?",
                new String[] { String.valueOf(id) },
                null,
                null,
                null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    /**
     * Met à jour les informations d'un utilisateur
     * @return true si la mise à jour a réussi
     */
    public boolean updateUser(User user) {
        ContentValues values = new ContentValues();
        values.put(Constants.COLUMN_USER_NAME, user.getName());
        values.put(Constants.COLUMN_USER_EMAIL, user.getEmail());
        values.put(Constants.COLUMN_USER_PHONE, user.getPhone());
        
        // Ne mettre à jour le mot de passe que s'il est fourni
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            values.put(Constants.COLUMN_USER_PASSWORD, user.getPassword());
        }

        int rowsAffected = database.update(
                Constants.TABLE_USERS,
                values,
                Constants.COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(user.getId())});

        return rowsAffected > 0;
    }

    /**
     * Vérifie si un email existe déjà pour un autre utilisateur
     */
    public boolean isEmailExistsForOther(String email, long excludeUserId) {
        Cursor cursor = database.query(
                Constants.TABLE_USERS,
                new String[]{Constants.COLUMN_USER_ID},
                Constants.COLUMN_USER_EMAIL + " = ? AND " + Constants.COLUMN_USER_ID + " != ?",
                new String[]{email, String.valueOf(excludeUserId)},
                null,
                null,
                null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    private User cursorToUser(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getLong(0));
        user.setName(cursor.getString(1));
        user.setEmail(cursor.getString(2));
        user.setPhone(cursor.getString(3));
        user.setPassword(cursor.getString(4));
        user.setRole(cursor.getString(5));
        return user;
    }
}
