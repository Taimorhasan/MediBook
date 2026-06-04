package com.example.medibook.activities.doctor;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.medibook.R;
import com.example.medibook.models.Doctor;
import com.example.medibook.repositories.DoctorDetailRepository;
import com.example.medibook.services.CloudinaryService;
import com.google.firebase.auth.FirebaseAuth;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class EditDoctorProfileActivity extends AppCompatActivity {

    private ImageView profileImageView;
    private EditText nameEditText, specialtyEditText, experienceEditText, phoneEditText;
    private EditText degreeEditText, licenseEditText, ageEditText, feeEditText, bioEditText;
    private Button uploadPhotoButton, updateButton;
    private ProgressBar progressBar;
    
    private DoctorDetailRepository doctorRepository;
    private CloudinaryService cloudinaryService;
    private String doctorId;
    private Uri selectedImageUri;
    private String profileImageUrl = "";

    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_doctor_profile);

        doctorRepository = new DoctorDetailRepository();
        cloudinaryService = new CloudinaryService();
        doctorId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Initialize views
        profileImageView = findViewById(R.id.profile_image);
        nameEditText = findViewById(R.id.name_edit_text);
        specialtyEditText = findViewById(R.id.specialty_edit_text);
        experienceEditText = findViewById(R.id.experience_edit_text);
        phoneEditText = findViewById(R.id.phone_edit_text);
        degreeEditText = findViewById(R.id.degree_edit_text);
        licenseEditText = findViewById(R.id.license_edit_text);
        ageEditText = findViewById(R.id.age_edit_text);
        feeEditText = findViewById(R.id.fee_edit_text);
        bioEditText = findViewById(R.id.bio_edit_text);
        uploadPhotoButton = findViewById(R.id.upload_photo_button);
        updateButton = findViewById(R.id.update_button);
        progressBar = findViewById(R.id.progress_bar);

        // Load doctor profile
        loadDoctorProfile();

        // Upload photo button
        uploadPhotoButton.setOnClickListener(v -> pickImage());

        // Profile image click to enlarge
        profileImageView.setOnClickListener(v -> pickImage());

        // Update button
        updateButton.setOnClickListener(v -> updateProfile());
    }

    private void pickImage() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                // Show preview
                Glide.with(this)
                    .load(selectedImageUri)
                    .circleCrop()
                    .into(profileImageView);
                
                uploadImageToCloudinary(selectedImageUri);
            }
        }
    }

    private void uploadImageToCloudinary(Uri imageUri) {
        progressBar.setVisibility(View.VISIBLE);
        uploadPhotoButton.setEnabled(false);

        // Get file from URI
        String imagePath = getRealPathFromURI(imageUri);
        if (imagePath != null) {
            File imageFile = new File(imagePath);
            
            cloudinaryService.uploadImage(imageFile, "doctor_profiles/" + doctorId, 
                new CloudinaryService.ImageUploadCallback() {
                    @Override
                    public void onSuccess(String imageUrl) {
                        profileImageUrl = imageUrl;
                        progressBar.setVisibility(View.GONE);
                        uploadPhotoButton.setEnabled(true);
                        Toast.makeText(EditDoctorProfileActivity.this, "Photo uploaded successfully", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(String error) {
                        progressBar.setVisibility(View.GONE);
                        uploadPhotoButton.setEnabled(true);
                        Toast.makeText(EditDoctorProfileActivity.this, "Failed to upload photo: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
        }
    }

    private String getRealPathFromURI(Uri uri) {
        try {
            String[] projection = {android.provider.MediaStore.Images.ImageColumns.DATA};
            android.database.Cursor cursor = managedQuery(uri, projection, null, null, null);
            int column_index = cursor.getColumnIndexOrThrow(android.provider.MediaStore.Images.ImageColumns.DATA);
            cursor.moveToFirst();
            return cursor.getString(column_index);
        } catch (Exception e) {
            return null;
        }
    }

    private void loadDoctorProfile() {
        progressBar.setVisibility(View.VISIBLE);
        
        doctorRepository.getDoctorProfile(doctorId, new DoctorDetailRepository.DoctorCallback() {
            @Override
            public void onSuccess(Doctor doctor) {
                progressBar.setVisibility(View.GONE);
                
                nameEditText.setText(doctor.getName() != null ? doctor.getName() : "");
                specialtyEditText.setText(doctor.getSpecialty() != null ? doctor.getSpecialty() : "");
                experienceEditText.setText(doctor.getExperience() != null ? doctor.getExperience() : "");
                phoneEditText.setText(doctor.getPhone() != null ? doctor.getPhone() : "");
                degreeEditText.setText(doctor.getDegree() != null ? doctor.getDegree() : "");
                licenseEditText.setText(doctor.getLicenseNumber() != null ? doctor.getLicenseNumber() : "");
                ageEditText.setText(doctor.getAge() != null ? doctor.getAge() : "");
                feeEditText.setText(doctor.getConsultationFee() != null ? doctor.getConsultationFee() : "");
                bioEditText.setText(doctor.getBio() != null ? doctor.getBio() : "");

                if (doctor.getProfileImage() != null && !doctor.getProfileImage().isEmpty()) {
                    profileImageUrl = doctor.getProfileImage();
                    Glide.with(EditDoctorProfileActivity.this)
                        .load(profileImageUrl)
                        .circleCrop()
                        .into(profileImageView);
                }
            }

            @Override
            public void onFailure(String error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(EditDoctorProfileActivity.this, "Failed to load profile: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateProfile() {
        String name = nameEditText.getText().toString().trim();
        String specialty = specialtyEditText.getText().toString().trim();
        String experience = experienceEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String degree = degreeEditText.getText().toString().trim();
        String license = licenseEditText.getText().toString().trim();
        String age = ageEditText.getText().toString().trim();
        String fee = feeEditText.getText().toString().trim();
        String bio = bioEditText.getText().toString().trim();

        if (name.isEmpty() || specialty.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        updateButton.setEnabled(false);

        // Create a map with only the fields to update
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("specialty", specialty);
        updates.put("experience", experience);
        updates.put("phone", phone);
        updates.put("degree", degree);
        updates.put("licenseNumber", license);
        updates.put("age", age);
        updates.put("consultationFee", fee);
        updates.put("bio", bio);
        if (!profileImageUrl.isEmpty()) {
            updates.put("profileImage", profileImageUrl);
        }
        
        doctorRepository.updateDoctorProfile(doctorId, updates, new DoctorDetailRepository.VoidCallback() {
            @Override
            public void onSuccess() {
                progressBar.setVisibility(View.GONE);
                updateButton.setEnabled(true);
                Toast.makeText(EditDoctorProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(String error) {
                progressBar.setVisibility(View.GONE);
                updateButton.setEnabled(true);
                Toast.makeText(EditDoctorProfileActivity.this, "Failed to update profile: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
