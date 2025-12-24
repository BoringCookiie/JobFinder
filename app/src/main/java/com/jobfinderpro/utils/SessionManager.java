package com.jobfinderpro.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.jobfinderpro.model.User;

/**
 * Gestionnaire de session utilisateur via SharedPreferences.
 */
public class SessionManager {

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    private final Context _context;

    public SessionManager(Context context) {
        this._context = context;
        pref = _context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(long id, String name, String email, String role) {
        editor.putBoolean(Constants.PREF_IS_LOGGED_IN, true);
        editor.putLong(Constants.PREF_USER_ID, id);
        editor.putString(Constants.PREF_USER_NAME, name);
        editor.putString(Constants.PREF_USER_EMAIL, email);
        editor.putString(Constants.PREF_USER_ROLE, role);
        editor.commit();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(Constants.PREF_IS_LOGGED_IN, false);
    }

    public void logoutUser() {
        editor.clear();
        editor.commit();
    }

    public long getUserId() {
        return pref.getLong(Constants.PREF_USER_ID, -1);
    }

    public String getUserName() {
        return pref.getString(Constants.PREF_USER_NAME, null);
    }

    public String getUserEmail() {
        return pref.getString(Constants.PREF_USER_EMAIL, null);
    }

    public String getUserRole() {
        return pref.getString(Constants.PREF_USER_ROLE, User.ROLE_SEEKER);
    }
}
