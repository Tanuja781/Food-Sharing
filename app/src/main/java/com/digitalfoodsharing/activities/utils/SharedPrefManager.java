package com.digitalfoodsharing.activities.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {
    private static SharedPrefManager instance;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "DigitalFoodSharingPref";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_PHONE = "userPhone";
    private static final String KEY_USER_TYPE = "userType";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private SharedPrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context);
        }
        return instance;
    }

    public void saveUserSession(String userId, String name, String email, String phone, String userType) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_PHONE, phone);
        editor.putString(KEY_USER_TYPE, userType);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public String getUserName() { return sharedPreferences.getString(KEY_USER_NAME, ""); }
    public String getUserPhone() { return sharedPreferences.getString(KEY_USER_PHONE, ""); }
    public String getUserId() { return sharedPreferences.getString(KEY_USER_ID, ""); }
    public String getUserEmail() { return sharedPreferences.getString(KEY_USER_EMAIL, ""); }
    public String getUserType() { return sharedPreferences.getString(KEY_USER_TYPE, ""); }
    public boolean isLoggedIn() { return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false); }
    public void clearUserSession() { sharedPreferences.edit().clear().apply(); }
}