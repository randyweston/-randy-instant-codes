package com.jbntech.automatu.ui;

import android.os.Bundle;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.jbntech.automatu.R;

/* JADX INFO: loaded from: classes3.dex */
public class UploadExcelInstructionsActivity extends AppCompatActivity {
    private TextView txtUploadExcelInstruction;
    private TextView txtUploadExcelInstructionTwo;
    private TextView txtVideoTutorial;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_csv_instructions);
        getSupportActionBar().setTitle(R.string.uploaded_excel_instruction);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        this.txtUploadExcelInstruction = (TextView) findViewById(R.id.txtUploadInstruction);
        this.txtUploadExcelInstructionTwo = (TextView) findViewById(R.id.txtUploadInstructionTwo);
        String string = getString(R.string.upload_excel_instruction_html);
        String string2 = getString(R.string.upload_excel_instruction_html_two);
        this.txtUploadExcelInstruction.setText(Html.fromHtml(string, 0));
        this.txtUploadExcelInstructionTwo.setText(Html.fromHtml(string2, 0));
        TextView textView = (TextView) findViewById(R.id.txtVideoTutorial);
        this.txtVideoTutorial = textView;
        textView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}
