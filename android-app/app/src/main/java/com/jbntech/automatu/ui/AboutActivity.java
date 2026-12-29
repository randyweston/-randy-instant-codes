package com.jbntech.automatu.ui;

import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.jbntech.automatu.R;

public class AboutActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.about);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView version = findViewById(R.id.txtAboutVersion);
        try {
            version.setText(getString(R.string.version_label, getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName));
        } catch (Exception exception) {
            version.setText(getString(R.string.version_unavailable));
        }

        MaterialButton emailButton = findViewById(R.id.btnEmailDeveloper);
        emailButton.setOnClickListener(view -> openEmail());
    }

    private void openEmail() {
        Intent email = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + getString(R.string.developer_email)));
        email.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.about_email_subject));
        try {
            startActivity(email);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.no_email_app, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
