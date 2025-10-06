package com.myspps.stepcounter.activity;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.myspps.stepcounter.R;

public class BMI_Calculator_Activity extends AppCompatActivity {
    Toolbar animtoolbar;
    Context context;
    EditText edtHeight;
    EditText edtWeight;
    LinearLayout lin_bmi_cal;
    TextView txt_bmi_cal;
    TextView txt_bmi_result;
    TextView txt_result;
    TextView txt_title;

    
    @Override 
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setSoftInputMode(32);
        if (Build.VERSION.SDK_INT >= 21) {
            Window window = getWindow();
            window.addFlags(Integer.MIN_VALUE);
            window.clearFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            window.setStatusBarColor(getResources().getColor(R.color.color1));
        }
        setContentView(R.layout.bmi_calculator_activity);



        this.context = this;
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        this.animtoolbar = toolbar;
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("");
        this.animtoolbar.setTitleTextColor(-1);
        this.edtHeight = (EditText) findViewById(R.id.edtheight_bmi);
        this.edtWeight = (EditText) findViewById(R.id.edtweight_bmi);
        this.txt_bmi_result = (TextView) findViewById(R.id.txt_bmi_result);
        Typeface createFromAsset = Typeface.createFromAsset(getAssets(), "Titillium-Semibold.otf");
        this.txt_title = (TextView) findViewById(R.id.txt_title);
        this.txt_result = (TextView) findViewById(R.id.txtresult);
        this.txt_bmi_cal = (TextView) findViewById(R.id.txt_bmi_cal);
        this.txt_title.setTypeface(createFromAsset);
        this.txt_result.setTypeface(createFromAsset);
        this.txt_bmi_cal.setTypeface(createFromAsset);
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.lin_bmi_cal);
        this.lin_bmi_cal = linearLayout;
        linearLayout.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                String obj = BMI_Calculator_Activity.this.edtHeight.getText().toString();
                String obj2 = BMI_Calculator_Activity.this.edtWeight.getText().toString();
                double parseDouble = Double.parseDouble(obj) / 100.0d;
                TextView textView = BMI_Calculator_Activity.this.txt_bmi_result;
                textView.setText(String.valueOf(Math.round((Double.parseDouble(obj2) / (parseDouble * parseDouble)) * 100.0d) / 100.0d) + "BMI");
            }
        });
    }

    @Override 
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {

        int id = menuItem.getItemId();

        if (id == 16908332) { // Android's home (up) button
            onBackPressed();
            return true;

        } else if (id == R.id.privacy) {
            Intent intent2 = new Intent(this, Privacy_Policy_activity.class);
            intent2.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent2);
            return true;

        } else if (id == R.id.rate) {
            if (isOnline()) {
                Intent intent3 = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("http://play.google.com/store/apps/details?id=" + this.context.getPackageName()));
                intent3.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent3.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent3);
            } else {
                Toast makeText = Toast.makeText(getApplicationContext(), "No Internet Connection..", Toast.LENGTH_SHORT);
                makeText.setGravity(17, 0, 0);
                makeText.show();
            }
            return true;

        } else if (id == R.id.share) {
            if (isOnline()) {
                Intent intent4 = new Intent(Intent.ACTION_SEND);
                intent4.setType("text/plain");
                intent4.putExtra(Intent.EXTRA_TEXT,
                        "Hi! I'm using a great Step Counter Pedometer Free Calorie Counter application. " +
                                "Check it out: http://play.google.com/store/apps/details?id=" + this.context.getPackageName());
                intent4.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(Intent.createChooser(intent4, "Share with Friends"));
            } else {
                Toast makeText2 = Toast.makeText(getApplicationContext(), "No Internet Connection..", Toast.LENGTH_SHORT);
                makeText2.setGravity(17, 0, 0);
                makeText2.show();
            }
            return true;

        } else {
            return super.onOptionsItemSelected(menuItem);
        }
    }

    public boolean isOnline() {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE)).getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnectedOrConnecting();
    }

    @Override 
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
