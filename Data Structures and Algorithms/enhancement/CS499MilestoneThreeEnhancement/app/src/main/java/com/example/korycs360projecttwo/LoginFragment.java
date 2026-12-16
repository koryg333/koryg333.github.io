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

    // Called when the fragment is attached to its context. Build the authentication 
    // helper when the fragment receives valid context so it can use it to access
    // encrypted preference storage.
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

        // Reset the UI elements to their default login state. Start
	// in login mode when this screen is created so registration
	// controls are only shown when user chooses to register
        LoginUI();

        // Redirect to dashboard if already logged in. Restore the
	// existing session instead of asking for credentials every time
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

    // Switch the same screen into registration mode, avoiding
    // a new seperate fragment that uses similar fields
    private void navigateToRegistration() {
        // Hide other buttons during registration process
        loginButton.setVisibility(View.GONE);
        registerButton.setVisibility(View.VISIBLE);
        instructions.setVisibility(View.VISIBLE);
        createAccountButton.setVisibility(View.GONE);

        // Empty fields if text is left inside. Clears prior input so
	// credentials from unsuccesful login are not accidentally left in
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

        // Check if username/password already exists in DB, otherwise create account. Delegates
	// checking for duplicate names, hashing, and secure storage to AuthManager so the
	// fragment is solely responsible for the interface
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

        // Log in user if details are correct. Keep credential verification in
	// AuthManager, the fragment only needs success/failure result to decide
	// between navigation or feedback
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


