package com.example.korycs360projecttwo;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class SMSFragment extends Fragment {
    // Buttons
    private Button enableSMSButton;
    private Button cancelSmsButton;

    // SMS preferences and provided phone number
    private static final String SMS_PREFS = "sms_preferences";
    private static final String PHONE_NUMBER = "phone_number";


    // Launcher to request SMS permission and handle the user's response.
    // The activity result API delivers the permission decision asynchronously,
    // seperating the request from the screen setup code
    private final ActivityResultLauncher<String> smsPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Toast.makeText(requireContext(), "SMS permissions enabled", Toast.LENGTH_SHORT).show();

                    showPhoneNumberDialog();
                } else {
                    Toast.makeText(requireContext(),"SMS permission not granted", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate SMS notifications fragment
        View view = inflater.inflate(R.layout.fragment_smsnotifications, container, false);

        // Set buttons to respective buttons
        enableSMSButton = view.findViewById(R.id.enableSMSButton);
        cancelSmsButton = view.findViewById(R.id.cancelSMSButton);

        // On-click listeners for enable and cancel SMS buttons
        enableSMSButton.setOnClickListener(v -> requestSMSPermission());
        cancelSmsButton.setOnClickListener(v -> cancelSMS());

        // Return the view
        return view;
    }

    // Function of asking the user for their phone number
    private void showPhoneNumberDialog() {
        EditText phoneNumberField = new EditText(requireContext());
        phoneNumberField.setHint("Phone number");
        phoneNumberField.setInputType(InputType.TYPE_CLASS_PHONE);

        // Set saved number to phone number. Pre-fill the last destination
	// so users do not need to re-enter it every time
        String savedNum = requireContext().getSharedPreferences(SMS_PREFS, Context.MODE_PRIVATE).getString(PHONE_NUMBER, "");
        phoneNumberField.setText(savedNum);

        // Create and show the dialog for entering phone numbers
        androidx.appcompat.app.AlertDialog alertDialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("SMS Destination")
                .setMessage("Enter phone number that should receive reminders")
                .setView(phoneNumberField)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        // Override the Save button listener to validate input before dismissing the dialog. 
	// AlertDialog normally dismisses when positive button is tapped. Replacing that
	// listener keeps the dialog open if field is invalid
        alertDialog.setOnShowListener(dialog -> {
            alertDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String phoneNumber = phoneNumberField.getText().toString().trim();
                if (phoneNumber.isEmpty()) {
                    phoneNumberField.setError("Enter a phone number");
                    return;
                }

                savePhoneNumber(phoneNumber);
                alertDialog.dismiss();
                Toast.makeText(requireContext(), "SMS destination saved", Toast.LENGTH_SHORT).show();
            });
        });

        // Show the dialog on its own line
        alertDialog.show();
    }

    // Request the SMS permissions if not already granted
    private void requestSMSPermission() {
	// Avoid showing permission prompt again when already
	// granted access, proceed directly to getting the number
        if (requireContext().checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(requireContext(), "SMS permissions already enabled", Toast.LENGTH_SHORT).show();
            showPhoneNumberDialog();
            return;
        }
        smsPermissionLauncher.launch(Manifest.permission.SEND_SMS);

    }

    // Save phone numbers into the shared preferences
    private void savePhoneNumber(String phoneNumber) {
	// Store the destination seperately from login credentials because it
	// is an app setting used by reminder scheduler and not credentials
        requireContext().getSharedPreferences(SMS_PREFS, Context.MODE_PRIVATE).edit().putString(PHONE_NUMBER, phoneNumber).apply();
    }

    // Return to dashboard
    private void cancelSMS() {
        NavHostFragment.findNavController(this).popBackStack();
    }
}
