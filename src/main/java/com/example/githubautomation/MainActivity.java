package com.example.githubautomation;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.githubautomation.database.AutomationDatabase;
import com.example.githubautomation.service.AutomationService;

public class MainActivity extends AppCompatActivity {

    private TextView statusTextView;
    private Button connectGitHubBtn;
    private Button codeReviewBtn;
    private Button ciPipelineBtn;
    private Button workflowBtn;
    private AutomationDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        statusTextView = findViewById(R.id.statusTextView);
        connectGitHubBtn = findViewById(R.id.connectGitHubBtn);
        codeReviewBtn = findViewById(R.id.codeReviewBtn);
        ciPipelineBtn = findViewById(R.id.ciPipelineBtn);
        workflowBtn = findViewById(R.id.workflowBtn);

        // Initialize database
        database = AutomationDatabase.getInstance(this);

        // Set up button listeners
        setupListeners();

        // Start automation service (offline processing)
        startAutomationService();

        // Update UI status
        updateStatus("GitHub Automation Ready - Offline Mode");
    }

    private void setupListeners() {
        connectGitHubBtn.setOnClickListener(v -> connectToGitHub());
        codeReviewBtn.setOnClickListener(v -> openCodeReview());
        ciPipelineBtn.setOnClickListener(v -> openCIPipeline());
        workflowBtn.setOnClickListener(v -> openWorkflow());
    }

    private void connectToGitHub() {
        // Optional: Connect to GitHub for cloud sync
        statusTextView.setText("Connecting to GitHub...");
        // TODO: Implement GitHub authentication & connection
    }

    private void openCodeReview() {
        statusTextView.setText("Opening Code Review Automation...");
        // TODO: Launch CodeReviewActivity
    }

    private void openCIPipeline() {
        statusTextView.setText("Opening CI/CD Pipeline...");
        // TODO: Launch CIPipelineActivity
    }

    private void openWorkflow() {
        statusTextView.setText("Opening Workflow Management...");
        // TODO: Launch WorkflowActivity
    }

    private void startAutomationService() {
        AutomationService.startService(this);
    }

    private void updateStatus(String message) {
        statusTextView.setText(message);
    }
}
