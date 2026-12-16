package com.example.korycs360projecttwo;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;


import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import com.lambdapioneer.argon2kt.Argon2Kt;
import com.lambdapioneer.argon2kt.Argon2KtResult;
import com.lambdapioneer.argon2kt.Argon2Mode;


public class AuthManager {
    // Authentication strings
    private static final String prefFileName = "loginPrefs";
    private static final String keyUsername = "username";
    private static final String keyPasswordHash = "passwordHash";
    private static final String keyPasswordSalt = "passwordSalt";
    private static final String keyLoggedIn = "loggedIn";

    // Shared preferences secure preferences
    private SharedPreferences securePrefs;

    // Constructor that creates the master key and encrypted preferences storage using the context.
    // Keep credential storage ans password handling outside of the UI fragments,
    // giving login and registration a shared implementation
    public AuthManager(Context context) {
        try {
            // Generate the master key, which protects encrypted data at rest
            MasterKey masterKey = new MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build();

	    // Encrypt both preference keys and values so usernames, salts, and hashes
	    // are not stored as readable unencrypted entries
            securePrefs = EncryptedSharedPreferences.create(context, prefFileName, masterKey, EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (GeneralSecurityException | IOException exception) {
            exception.printStackTrace();
        }
    }

    // Register user and return boolean value for unsuccessful/successful registration
    public boolean registerUser(String username, String password) {
        // Do not register a user if secure preferences non-existent
        if (securePrefs == null) {
            return false;
        }

        // Check if username is taken to prevent overwritten credentials
        if (registrationCheck(username)) {
            return false;
        }

        // Generating hashing function's salt, which is fresh for each registration
	// so identical passwords do not produce identical hashes
        byte[] salt = new byte[16];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(salt);

        // Convert salt to string. Base64 makes the random bytes safe to store in
	// SharedPreferences without changing the salt used in the salt operation
        String saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP);

        // Hash and salt user's password before adding credentials to storage
        String hashedPassword = hashingAlgorithm(password, saltBase64);

        // Apply user credentials to database
	// A newly registered account starts logged out, while registration
	// avoids silently creating authenticated sessions. apply() persists
	// values asynchronously without blocking the UI thread
        securePrefs.edit().putString(keyUsername, username).putString(keyPasswordHash, hashedPassword).putString(keyPasswordSalt, saltBase64).putBoolean(keyLoggedIn, false).apply();

        // Register the user and return true
        return true;
    }

    // Login user and return a boolean value for unsuccessful/successful sign in
    public boolean loginUser(String username, String password) {
        // Ensure secure preferences is not null
        if (securePrefs == null) {
            return false;
        }

        // Saved username and passwords
        String savedUsername = securePrefs.getString(keyUsername, null);
        String savedPasswordHash = securePrefs.getString(keyPasswordHash, null);
        String savedPasswordSalt = securePrefs.getString(keyPasswordSalt, null);

        // Ensure that the username and password information is not null
        if (savedUsername == null || savedPasswordHash == null) {
            return false;
        }

        // If username is not recognized then return
        if (!savedUsername.equals(username)) {
            return false;
        }

        // Generate input hash. Reuse stored salt during login so the entered
	// password can be compared against the hash created during registration
        String inputHash = hashingAlgorithm(password, savedPasswordSalt);

        // Log in if password's hash matches the input hash
        if (savedPasswordHash.equals(inputHash)) {
            securePrefs.edit().putBoolean(keyLoggedIn, true).apply();
            return true;
        }

        // Return false for unsuccessful login
        return false;
    }

    // Check if username is already existing in the secured preferences
    public boolean registrationCheck(String username) {
        if (securePrefs == null) {
            return false;
        }

        // Get saved username from SecurePreferences
        String savedUsername = securePrefs.getString(keyUsername, null);

        // Create user if user does not already exist in the system
        if (savedUsername != null) {
            return savedUsername.equalsIgnoreCase(username);
        }

        return false;
    }

    // If user is already logged in navigate to dashboard
    public boolean isLoggedIn() {
        if (securePrefs == null) {
            return false;
        }

        // Return if user is already logged in
        return securePrefs.getBoolean(keyLoggedIn, false);
    }

    // Hashing algorithm for passwords
    public String hashingAlgorithm(String password, String salt) {
        final Argon2Kt argon2Kt = new Argon2Kt();

        // Use ARGON2id to hash password, which is a hashing function designed
	// to make large-scale password guessing more difficult and expensive
	// than using a fast general hash.
        final Argon2KtResult hashResult = argon2Kt.hash(Argon2Mode.ARGON2_ID, password.getBytes(), salt.getBytes(), 2, 65536, 1);
        final String encodedOutput = hashResult.encodedOutputAsString();

        return encodedOutput;
    }
}
