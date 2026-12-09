package com.example.korycs360projecttwo;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;


public class LoginFragment extends Fragment {
    // AuthManager instance for login
    private AuthManager authManager;

    // Text fields
    private EditText usernameField;
    private EditText passwordField;

    // Buttons
    private Button loginButton;
    private Button registerButton;
    private Button createAccountButton;

    // TextViews
    private TextView instructions;

    public LoginFragment() {
        // Empty constructor
    }

    // Called when the fragment is attached to its context
    @Override
    public void onAttach(@NonNull Context context){
        super.onAttach(context);
        authManager = new AuthManager(context);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate login screen fragment
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        // Set components to variables
        usernameField = view.findViewById(R.id.usernameField);
        passwordField = view.findViewById(R.id.passwordField);
        loginButton = view.findViewById(R.id.loginButton);
        createAccountButton = view.findViewById(R.id.createAccountButton);
        registerButton = view.findViewById(R.id.registerButton);
        instructions = view.findViewById(R.id.instructions);

        // Reset the UI elements to their default login state
        LoginUI();

        // Redirect to dashboard if already logged in
        if (authManager.isLoggedIn()) {
            navigateToDashboard();
        }

        // Create on-click listeners for buttons
        loginButton.setOnClickListener(v -> handleLogin());
        createAccountButton.setOnClickListener(v -> navigateToRegistration());
        registerButton.setOnClickListener(v -> handleRegistration());

        // Return the view
        return view;
    }

    // Navigate to the dashboard using NavController
    private void navigateToDashboard(){
        NavController navController =
                NavHostFragment.findNavController(this);

        navController.navigate(R.id.dashboardFragment);
    }

    private void navigateToRegistration() {
        // Hide other buttons during registration process
        loginButton.setVisibility(View.GONE);
        registerButton.setVisibility(View.VISIBLE);
        instructions.setVisibility(View.VISIBLE);
        createAccountButton.setVisibility(View.GONE);

        // Empty fields if text is left inside
        usernameField.setText("");
        passwordField.setText("");
    }

    private void handleRegistration() {
        // Set username and password fields to user inputs and tidy them
        String inputUser = usernameField.getText().toString().trim();
        String inputPassword = passwordField.getText().toString().trim();

        // Input validation for empty fields
        if (inputUser.isEmpty() || inputPassword.isEmpty()){
            Toast.makeText(requireContext(), "Registration fields cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if username/password already exists in DB, otherwise create account
        authManager.registerUser(inputUser, inputPassword);
    }

    private void handleLogin() {
        // Set username and password fields to user inputs and tidy them
        String inputUser = usernameField.getText().toString().trim();
        String inputPassword = passwordField.getText().toString().trim();

        // Input validation for empty fields
        if (inputUser.isEmpty() || inputPassword.isEmpty()){
            Toast.makeText(requireContext(), "Either username or password are empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // Log in user if details are correct
        boolean successfulEntry = authManager.loginUser(inputUser, inputPassword);

        // Navigate to dashboard if successfully authenticated
        if (successfulEntry) {
            navigateToDashboard();
        } else {
            Toast.makeText(requireContext(), "Username or password incorrect. Please enter correct username/password.", Toast.LENGTH_LONG).show();
        }
    }

    // Set login screen back to default
    private void LoginUI(){
        loginButton.setVisibility(View.VISIBLE);
        createAccountButton.setVisibility(View.VISIBLE);
        registerButton.setVisibility(View.GONE);
        instructions.setVisibility(View.GONE);
    }
}


