package com.example.university_alert;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.view.WindowCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private LinearLayout content;
    private BottomNavigationView bottomNav;

    private final ArrayList<String> reports = new ArrayList<>();

    // Colors
    private final int NAVY = Color.rgb(16, 42, 86);
    private final int BLUE = Color.rgb(50, 103, 214);
    private final int RED = Color.rgb(217, 54, 69);
    private final int GREEN = Color.rgb(21, 154, 104);
    private final int ORANGE = Color.rgb(242, 140, 40);
    private final int PURPLE = Color.rgb(128, 84, 199);
    private final int BG = Color.rgb(244, 246, 250);
    private final int DARK = Color.rgb(23, 36, 58);
    private final int GRAY = Color.rgb(113, 128, 150);

    // Media upload and camera
    private ActivityResultLauncher<String> imagePicker;
    private ActivityResultLauncher<String> videoPicker;
    private ActivityResultLauncher<Void> cameraPhotoLauncher;
    private ActivityResultLauncher<Intent> cameraVideoLauncher;

    private TextView mediaStatus;

    private Uri selectedMediaUri;
    private Bitmap capturedPhoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Fix status bar and top screen overlap
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(0);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Register media pickers before using them
        registerMediaLaunchers();

        setContentView(R.layout.activity_main);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        bottomNav = findViewById(R.id.bottomNav);

        if (bottomNav == null) {
            Toast.makeText(this,
                    "Bottom navigation was not found.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                showHome();
                return true;
            }

            if (id == R.id.nav_alerts) {
                showAlerts();
                return true;
            }

            if (id == R.id.nav_report) {
                showReport();
                return true;
            }

            if (id == R.id.nav_ai) {
                showAI();
                return true;
            }

            if (id == R.id.nav_profile) {
                showProfile();
                return true;
            }

            return false;
        });

        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    // ==========================================
    // MEDIA LAUNCHERS
    // ==========================================

    private void registerMediaLaunchers() {

        // Select photo from gallery
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedMediaUri = uri;
                        capturedPhoto = null;

                        updateMediaStatus(
                                "Photo selected successfully"
                        );
                    }
                }
        );

        // Select video from gallery
        videoPicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedMediaUri = uri;
                        capturedPhoto = null;

                        updateMediaStatus(
                                "Video selected successfully"
                        );
                    }
                }
        );

        // Take a photo using camera
        cameraPhotoLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                bitmap -> {
                    if (bitmap != null) {
                        capturedPhoto = bitmap;
                        selectedMediaUri = null;

                        updateMediaStatus(
                                "Photo captured successfully"
                        );
                    }
                }
        );

        // Record video using camera
        cameraVideoLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK
                            && result.getData() != null) {

                        Uri uri = result.getData().getData();

                        if (uri != null) {
                            selectedMediaUri = uri;
                            capturedPhoto = null;

                            updateMediaStatus(
                                    "Video recorded successfully"
                            );
                        }

                    } else {
                        updateMediaStatus(
                                "Video recording cancelled"
                        );
                    }
                }
        );
    }

    private void updateMediaStatus(String message) {

        if (mediaStatus != null) {
            mediaStatus.setText(message);
        }

        Toast.makeText(this,
                message,
                Toast.LENGTH_SHORT).show();
    }

    // Save camera photo into app cache
    private String saveCapturedPhoto(Bitmap bitmap) {

        if (bitmap == null) {
            return "";
        }

        File file = new File(
                getCacheDir(),
                "campus_photo_" + System.currentTimeMillis() + ".jpg"
        );

        try (FileOutputStream output =
                     new FileOutputStream(file)) {

            bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    90,
                    output
            );

            output.flush();

            return file.getAbsolutePath();

        } catch (IOException e) {

            Toast.makeText(this,
                    "Could not save captured photo.",
                    Toast.LENGTH_LONG).show();

            return "";
        }
    }

    // ==========================================
    // SCREEN PREPARATION
    // ==========================================

    private int dp(float value) {

        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    private void prepareScreen() {

        FrameLayout frame = findViewById(R.id.contentFrame);

        if (frame == null) {
            return;
        }

        frame.removeAllViews();

        if (content.getParent() instanceof ViewGroup) {

            ViewGroup oldParent =
                    (ViewGroup) content.getParent();

            oldParent.removeView(content);
        }

        content.removeAllViews();
        content.setOrientation(LinearLayout.VERTICAL);

        content.setPadding(
                dp(18), dp(18), dp(18), dp(20)
        );

        content.setBackgroundColor(BG);

        ScrollView scroll = new ScrollView(this);

        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);

        scroll.addView(content,
                new ScrollView.LayoutParams(
                        ScrollView.LayoutParams.MATCH_PARENT,
                        ScrollView.LayoutParams.WRAP_CONTENT
                ));

        frame.addView(scroll,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                ));
    }

    // ==========================================
    // DESIGN HELPERS
    // ==========================================

    private GradientDrawable background(
            int color, int radius) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private TextView text(
            String value,
            int size,
            int color,
            boolean bold) {

        TextView tv = new TextView(this);

        tv.setText(value);
        tv.setTextSize(size);
        tv.setTextColor(color);
        tv.setGravity(Gravity.CENTER_VERTICAL);
        tv.setIncludeFontPadding(true);

        if (bold) {
            tv.setTypeface(null, Typeface.BOLD);
        }

        return tv;
    }

    private void addTitle(String value) {

        TextView title = text(
                value, 25, DARK, true
        );

        content.addView(title);

        addSpace(10);
    }

    private void addSpace(int height) {

        View space = new View(this);

        content.addView(space,
                new LinearLayout.LayoutParams(
                        1, dp(height)
                ));
    }

    private void addSpaceInside(
            LinearLayout layout, int height) {

        View space = new View(this);

        layout.addView(space,
                new LinearLayout.LayoutParams(
                        1, dp(height)
                ));
    }

    private Button makeButton(
            String label, int color) {

        Button button = new Button(this);

        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(15);
        button.setTypeface(null, Typeface.BOLD);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setIncludeFontPadding(true);
        button.setMinHeight(dp(54));
        button.setPadding(
                dp(12), dp(8), dp(12), dp(8)
        );

        button.setStateListAnimator(null);
        button.setBackground(background(color, 16));

        return button;
    }

    private void addCard(
            String title,
            String description,
            int color,
            Runnable action) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(17), dp(15), dp(17), dp(15)
        );

        card.setBackground(
                background(Color.WHITE, 20)
        );

        card.setElevation(dp(2));

        TextView heading = text(
                title, 17, color, true
        );

        TextView details = text(
                description, 13, GRAY, false
        );

        details.setGravity(Gravity.TOP);

        card.addView(heading);

        addSpaceInside(card, 5);

        card.addView(details);

        if (action != null) {

            card.setClickable(true);
            card.setFocusable(true);

            card.setOnClickListener(v -> action.run());
        }

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(13));

        content.addView(card, params);
    }

    // ==========================================
    // HOME SCREEN
    // ==========================================

    private void showHome() {

        prepareScreen();

        LinearLayout header = new LinearLayout(this);

        header.setOrientation(LinearLayout.VERTICAL);

        header.setPadding(
                dp(20), dp(22), dp(20), dp(22)
        );

        header.setBackground(
                background(NAVY, 24)
        );

        TextView brand = text(
                "CAMPUS ALERT",
                23, Color.WHITE, true
        );

        TextView university = text(
                "PRESIDENT UNIVERSITY",
                12, Color.LTGRAY, true
        );

        TextView welcome = text(
                "Stay Safe. Stay Alert.",
                25, Color.WHITE, true
        );

        TextView user = text(
                "Welcome back, Student!",
                14, Color.WHITE, false
        );

        TextView date = text(
                getCurrentDate(),
                12, Color.LTGRAY, false
        );

        header.addView(brand);
        header.addView(university);

        addSpaceInside(header, 18);

        header.addView(welcome);

        addSpaceInside(header, 5);

        header.addView(user);

        addSpaceInside(header, 10);

        header.addView(date);

        content.addView(header);

        addSpace(20);

        addTitle("Quick Actions");

        // Fixed emergency button
        Button emergency = makeButton(
                "🚨  EMERGENCY REPORT",
                RED
        );

        emergency.setOnClickListener(
                v -> showEmergencyDialog()
        );

        LinearLayout.LayoutParams emergencyParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(58)
                );

        emergencyParams.setMargins(
                0, 0, 0, dp(18)
        );

        content.addView(
                emergency, emergencyParams
        );

        addCard(
                "🔵 Campus Alerts",
                "View safety alerts and campus updates.",
                BLUE,
                this::showAlerts
        );

        addCard(
                "🟠 Report Incident",
                "Report suspicious activity or safety problems.",
                ORANGE,
                this::showReport
        );

        addCard(
                "🟢 AI Assistant",
                "Ask questions about campus safety.",
                GREEN,
                this::showAI
        );

        addCard(
                "🟣 My Reports",
                "View and track your submitted reports.",
                PURPLE,
                this::showMyReports
        );

        addCard(
                "📍 Emergency Contacts",
                "Find important emergency contact information.",
                RED,
                this::showContacts
        );

        addSpace(8);

        addTitle("Recent Campus Updates");

        addCard(
                "Campus Safety",
                "Stay aware of your surroundings and report safety concerns.",
                BLUE,
                this::showAlerts
        );

        addCard(
                "University Notice",
                "Check official university announcements regularly.",
                GREEN,
                this::showAlerts
        );
    }

    private String getCurrentDate() {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "EEEE, dd MMMM yyyy - hh:mm a",
                        Locale.ENGLISH
                );

        format.setTimeZone(
                TimeZone.getTimeZone("Asia/Jakarta")
        );

        return format.format(new Date()) + " WIB";
    }

    // ==========================================
    // CAMPUS ALERTS
    // ==========================================

    private void showAlerts() {

        prepareScreen();

        addTitle("Campus Alerts");

        addCard(
                "🔴 Emergency Alerts",
                "No live emergency feed connected yet.",
                RED,
                null
        );

        addCard(
                "🟠 Safety Warning",
                "Please remain alert and follow university safety instructions.",
                ORANGE,
                null
        );

        addCard(
                "🔵 General Information",
                "University announcements will appear here.",
                BLUE,
                null
        );

        addSpace(10);

        content.addView(text(
                "DEMO MODE: These are sample notices, not live university alerts.",
                12, GRAY, false
        ));
    }

    // ==========================================
    // REPORT SCREEN
    // ==========================================

    private void showReport() {

        prepareScreen();

        addTitle("Report an Incident");

        addCard(
                "Incident Reporting",
                "Submit a safety or facility report.",
                BLUE,
                null
        );

        Button report = makeButton(
                "Create Incident Report",
                ORANGE
        );

        report.setOnClickListener(
                v -> showReportDialog()
        );

        content.addView(report);

        addSpace(15);

        Button emergency = makeButton(
                "🚨 Report Emergency",
                RED
        );

        emergency.setOnClickListener(
                v -> showEmergencyDialog()
        );

        content.addView(emergency);

        addSpace(15);

        Button myReports = makeButton(
                "View My Reports",
                PURPLE
        );

        myReports.setOnClickListener(
                v -> showMyReports()
        );

        content.addView(myReports);
    }

    // ==========================================
    // INCIDENT REPORT WITH PHOTO AND VIDEO
    // ==========================================

    private void showReportDialog() {

        selectedMediaUri = null;
        capturedPhoto = null;
        mediaStatus = null;

        LinearLayout form = new LinearLayout(this);

        form.setOrientation(LinearLayout.VERTICAL);

        form.setPadding(
                dp(12), dp(8), dp(12), dp(8)
        );

        EditText category = new EditText(this);

        category.setHint("Incident category");
        category.setSingleLine(true);

        EditText description = new EditText(this);

        description.setHint("Describe the incident");
        description.setMinLines(3);
        description.setGravity(Gravity.TOP);

        EditText location = new EditText(this);

        location.setHint("Incident location");
        location.setSingleLine(true);

        form.addView(category);
        form.addView(description);
        form.addView(location);

        addSpaceInside(form, 10);

        TextView mediaTitle = text(
                "📎 Attach Photos or Videos",
                16, DARK, true
        );

        form.addView(mediaTitle);

        addSpaceInside(form, 10);

        // Upload photo
        Button uploadPhoto = makeButton(
                "🖼 Upload Photo",
                BLUE
        );

        uploadPhoto.setOnClickListener(v -> {

            selectedMediaUri = null;
            capturedPhoto = null;

            imagePicker.launch("image/*");
        });

        form.addView(uploadPhoto);

        addSpaceInside(form, 8);

        // Take photo
        Button takePhoto = makeButton(
                "📷 Take Photo",
                GREEN
        );

        takePhoto.setOnClickListener(v -> {

            selectedMediaUri = null;
            capturedPhoto = null;

            cameraPhotoLauncher.launch(null);
        });

        form.addView(takePhoto);

        addSpaceInside(form, 8);

        // Upload video
        Button uploadVideo = makeButton(
                "🎬 Upload Video",
                PURPLE
        );

        uploadVideo.setOnClickListener(v -> {

            selectedMediaUri = null;
            capturedPhoto = null;

            videoPicker.launch("video/*");
        });

        form.addView(uploadVideo);

        addSpaceInside(form, 8);

        // Record video
        Button recordVideo = makeButton(
                "🔴 Record Video",
                RED
        );

        recordVideo.setOnClickListener(v -> {

            selectedMediaUri = null;
            capturedPhoto = null;

            Intent intent = new Intent(
                    MediaStore.ACTION_VIDEO_CAPTURE
            );

            if (intent.resolveActivity(
                    getPackageManager()) != null) {

                cameraVideoLauncher.launch(intent);

            } else {

                Toast.makeText(this,
                        "Camera application not available.",
                        Toast.LENGTH_SHORT).show();
            }
        });

        form.addView(recordVideo);

        addSpaceInside(form, 10);

        mediaStatus = text(
                "No media selected",
                13, GRAY, false
        );

        form.addView(mediaStatus);

        ScrollView scroll = new ScrollView(this);

        scroll.setFillViewport(false);
        scroll.addView(form);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("New Incident Report")
                        .setView(scroll)
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Submit", null)
                        .create();

        dialog.setOnShowListener(d -> {

            Button submit = dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            );

            submit.setOnClickListener(v -> {

                String type = category.getText()
                        .toString().trim();

                String details = description.getText()
                        .toString().trim();

                String place = location.getText()
                        .toString().trim();

                if (type.isEmpty()) {
                    category.setError(
                            "Enter incident category"
                    );
                    return;
                }

                if (details.isEmpty()) {
                    description.setError(
                            "Describe the incident"
                    );
                    return;
                }

                if (place.isEmpty()) {
                    location.setError(
                            "Enter incident location"
                    );
                    return;
                }

                String media = "No media attached";

                if (selectedMediaUri != null) {

                    media = "Attached media URI: "
                            + selectedMediaUri.toString();

                } else if (capturedPhoto != null) {

                    String photoPath =
                            saveCapturedPhoto(capturedPhoto);

                    if (!photoPath.isEmpty()) {
                        media = "Captured photo: " + photoPath;
                    } else {
                        media = "Photo capture failed to save";
                    }
                }

                String report =
                        "Category: " + type
                                + "\nDescription: " + details
                                + "\nLocation: " + place
                                + "\n" + media
                                + "\nStatus: Submitted locally";

                reports.add(report);

                dialog.dismiss();

                Toast.makeText(this,
                        "Incident report saved successfully.",
                        Toast.LENGTH_LONG).show();
            });
        });

        dialog.show();
    }

    // ==========================================
    // EMERGENCY REPORT
    // ==========================================

    private void showEmergencyDialog() {

        LinearLayout form = new LinearLayout(this);

        form.setOrientation(LinearLayout.VERTICAL);

        form.setPadding(
                dp(12), dp(8), dp(12), dp(8)
        );

        Spinner types = new Spinner(this);

        String[] categories = {
                "Fire",
                "Medical Emergency",
                "Accident",
                "Physical Violence",
                "Suspicious Activity",
                "Theft in Progress",
                "Security Threat",
                "Dangerous Infrastructure",
                "Other"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categories
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        types.setAdapter(adapter);

        EditText description = new EditText(this);

        description.setHint("Describe the emergency");
        description.setMinLines(3);
        description.setGravity(Gravity.TOP);

        EditText location = new EditText(this);

        location.setHint("Building / Floor / Room / Location");

        form.addView(text(
                "Emergency Type",
                15, DARK, true
        ));

        form.addView(types);
        form.addView(description);
        form.addView(location);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("🚨 Emergency Report")
                        .setMessage(
                                "Provide the emergency details."
                        )
                        .setView(form)
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Submit", null)
                        .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener(v -> {

                String details = description.getText()
                        .toString().trim();

                String place = location.getText()
                        .toString().trim();

                if (details.isEmpty()) {
                    description.setError(
                            "Describe the emergency"
                    );
                    return;
                }

                if (place.isEmpty()) {
                    location.setError(
                            "Enter the location"
                    );
                    return;
                }

                String report =
                        "EMERGENCY - "
                                + categories[
                                types.getSelectedItemPosition()
                                ]
                                + "\n" + details
                                + "\nLocation: " + place
                                + "\nStatus: Saved locally";

                reports.add(report);

                dialog.dismiss();

                Toast.makeText(this,
                        "Saved locally. Security has NOT been notified.",
                        Toast.LENGTH_LONG).show();
            });
        });

        dialog.show();
    }

    // ==========================================
    // MY REPORTS
    // ==========================================

    private void showMyReports() {

        prepareScreen();

        addTitle("My Reports");

        if (reports.isEmpty()) {

            addCard(
                    "No Reports Yet",
                    "Your submitted reports will appear here.",
                    BLUE,
                    null
            );

        } else {

            for (int i = 0; i < reports.size(); i++) {

                String report = reports.get(i);

                addCard(
                        "Report #" + (i + 1),
                        report,
                        ORANGE,
                        null
                );
            }
        }

        addSpace(10);

        content.addView(text(
                "Reports are currently stored locally in memory. "
                        + "They may disappear when the application closes.",
                12, GRAY, false
        ));
    }

    // ==========================================
    // AI ASSISTANT
    // ==========================================

    private void showAI() {

        prepareScreen();

        addTitle("AI Assistant");

        addCard(
                "🤖 Campus AI Assistant",
                "Ask questions about campus safety, reporting incidents, "
                        + "or finding emergency information.",
                GREEN,
                null
        );

        content.addView(text(
                "Prototype assistant: responses are predefined. "
                        + "No AI service is connected yet.",
                12, GRAY, false
        ));

        addSpace(15);

        EditText question = new EditText(this);

        question.setHint("Ask something...");
        question.setSingleLine(false);
        question.setMinLines(2);
        question.setPadding(
                dp(15), dp(15), dp(15), dp(15)
        );

        question.setBackground(
                background(Color.WHITE, 18)
        );

        content.addView(question);

        addSpace(10);

        Button send = makeButton(
                "Send Message",
                GREEN
        );

        content.addView(send);

        TextView answer = text(
                "Your assistant response will appear here.",
                15, DARK, false
        );

        answer.setPadding(
                dp(12), dp(15), dp(12), dp(15)
        );

        content.addView(answer);

        send.setOnClickListener(v -> {

            String q = question.getText()
                    .toString()
                    .trim()
                    .toLowerCase(Locale.ENGLISH);

            if (q.isEmpty()) {
                question.setError("Enter your question");
                return;
            }

            String response;

            if (q.contains("emergency")
                    || q.contains("danger")
                    || q.contains("fire")) {

                response =
                        "If you are in immediate danger, "
                                + "move to a safe place and contact emergency "
                                + "services or campus security directly. "
                                + "You can use the Emergency Report feature.";

            } else if (q.contains("report")) {

                response =
                        "Open the Report tab to submit an incident. "
                                + "For urgent situations, use Emergency Report.";

            } else if (q.contains("lost")
                    || q.contains("found")) {

                response =
                        "Please contact campus administration "
                                + "for lost and found assistance.";

            } else if (q.contains("security")) {

                response =
                        "For immediate security assistance, "
                                + "contact the university security office directly.";

            } else {

                response =
                        "I can provide basic guidance about campus "
                                + "safety and reporting. For official information, "
                                + "please contact President University staff.";
            }

            answer.setText(
                    "🤖 Assistant:\n\n" + response
            );
        });
    }

    // ==========================================
    // PROFILE
    // ==========================================

    private void showProfile() {

        prepareScreen();

        addTitle("My Profile");

        addCard(
                "👤 Student Profile",
                "Name: Student\nRole: Student\nUniversity: President University",
                PURPLE,
                null
        );

        addCard(
                "Account Settings",
                "Manage your account information.",
                BLUE,
                () -> showMessage(
                        "Profile editing will be added in a later stage."
                )
        );

        addCard(
                "My Reports",
                "Review your submitted reports.",
                ORANGE,
                this::showMyReports
        );

        addCard(
                "Help & Support",
                "Get assistance with using Campus Alert.",
                GREEN,
                this::showHelp
        );

        addCard(
                "About CAMPUS ALERT",
                "University Campus Safety System\nVersion 1.0",
                NAVY,
                null
        );
    }

    // ==========================================
    // EMERGENCY CONTACTS
    // ==========================================

    private void showContacts() {

        prepareScreen();

        addTitle("Emergency Contacts");

        addCard(
                "Campus Security",
                "Contact your university security office directly.",
                RED,
                null
        );

        addCard(
                "Emergency Services - Indonesia",
                "Police: 110\nAmbulance: 119\nFire Department: 113\n"
                        + "Verify local availability before relying on these numbers.",
                ORANGE,
                null
        );

        addCard(
                "Important Notice",
                "This application does not automatically call "
                        + "emergency services or notify campus security.",
                BLUE,
                null
        );
    }

    // ==========================================
    // HELP AND FAQ
    // ==========================================

    private void showHelp() {

        prepareScreen();

        addTitle("Help & FAQ");

        addCard(
                "How do I report an incident?",
                "Open the Report tab and complete the incident form.",
                BLUE,
                null
        );

        addCard(
                "How do I report an emergency?",
                "Use the red Emergency Report button on the Home screen.",
                RED,
                null
        );

        addCard(
                "Does AI use live university data?",
                "Not yet. The current assistant is a prototype.",
                GREEN,
                null
        );

        addCard(
                "Where are my reports stored?",
                "Reports are currently saved locally in memory.",
                PURPLE,
                null
        );
    }

    // ==========================================
    // MESSAGE DIALOG
    // ==========================================

    private void showMessage(String message) {

        new AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    // ==========================================
    // BACK BUTTON
    // ==========================================

    @Override
    public void onBackPressed() {

        if (bottomNav != null
                && bottomNav.getSelectedItemId()
                != R.id.nav_home) {

            bottomNav.setSelectedItemId(
                    R.id.nav_home
            );

        } else {

            super.onBackPressed();
        }
    }
}