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
import android.view.Window;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.formatter.ValueFormatter;
import com.myspps.stepcounter.R;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import com.myspps.stepcounter.DB.DataSource;
import com.myspps.stepcounter.DB.SingleRow;


public class Chart_Calorie_Activity extends AppCompatActivity {
    private Toolbar animtoolbar;
    Context context;
    RelativeLayout layout;
    private BarChart mBarCharViewMonthly;
    private BarChart mBarCharViewWeek;
    LineChart mChartView;
    TextView txt_title;
    Calendar cal = Calendar.getInstance();
    private final int itemcount = 24;

    
    @Override 
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (Build.VERSION.SDK_INT >= 21) {
            Window window = getWindow();
            window.addFlags(Integer.MIN_VALUE);
            window.clearFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            window.setStatusBarColor(getResources().getColor(R.color.color1));
        }
        setContentView(R.layout.chart_calorie_activity);








        this.context = this;
        
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        this.animtoolbar = toolbar;
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("");
        Typeface createFromAsset = Typeface.createFromAsset(getAssets(), "Titillium-Semibold.otf");
        TextView textView = (TextView) findViewById(R.id.txt_title);
        this.txt_title = textView;
        textView.setTypeface(createFromAsset);
        this.mBarCharViewWeek = (BarChart) findViewById(R.id.chart1_week);
        this.mBarCharViewMonthly = (BarChart) findViewById(R.id.chart1_month);
        this.mChartView = (LineChart) findViewById(R.id.chart1_daily);
        DailyChart();
        weekChart();
        MontlyChart();
    }

    protected void weekChart() {
        DataSource dataSource = new DataSource(this);
        dataSource.open();
        Calendar calendar = Calendar.getInstance();
        float[] fArr = new float[7];
        List<SingleRow> allRecordsForWeek = dataSource.getAllRecordsForWeek(calendar.get(7), calendar.get(3), calendar.get(2), calendar.get(1));
        for (int i = 0; i < allRecordsForWeek.size(); i++) {
            if (allRecordsForWeek.get(i) != null) {
                fArr[allRecordsForWeek.get(i).getDaysOfWeek() - 1] = allRecordsForWeek.get(i).getCaloriesBurn();
            } else {
                fArr[allRecordsForWeek.get(i).getHours()] = 0.0f;
            }
        }
        Description description = new Description();
        description.setText("");
        this.mBarCharViewWeek.setDescription(description);
        this.mBarCharViewWeek.setDrawGridBackground(false);
        this.mBarCharViewWeek.setDrawBarShadow(false);
        this.mBarCharViewWeek.getAxisLeft().setEnabled(true);
        this.mBarCharViewWeek.getAxisRight().setEnabled(true);
        XAxis xAxis = this.mBarCharViewWeek.getXAxis();
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1.0f);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new C08771());
        ArrayList arrayList = new ArrayList();
        for (int i2 = 0; i2 < 7; i2++) {
            arrayList.add(new BarEntry(i2, fArr[i2]));
        }
        Calendar.getInstance();
        BarDataSet barDataSet = new BarDataSet(arrayList, getResources().getString(R.string.weekly));
        barDataSet.setColor(ContextCompat.getColor(this, R.color.chart));
        barDataSet.setValueTextColor(ContextCompat.getColor(this, R.color.chart));
        barDataSet.setValueTextSize(0.0f);
        ArrayList arrayList2 = new ArrayList();
        arrayList2.add(barDataSet);
        this.mBarCharViewWeek.setData(new BarData(arrayList2));
        this.mBarCharViewWeek.setFitBars(true);
        this.mBarCharViewWeek.invalidate();
    }

    protected void MontlyChart() {
        DataSource dataSource = new DataSource(this);
        dataSource.open();
        Calendar calendar = Calendar.getInstance();
        float[] fArr = new float[31];
        List<SingleRow> allRecordsForMonth = dataSource.getAllRecordsForMonth(calendar.get(7), calendar.get(2), calendar.get(1));
        for (int i = 0; i < allRecordsForMonth.size(); i++) {
            if (allRecordsForMonth.get(i) != null) {
                fArr[allRecordsForMonth.get(i).getDaysOfMonth() - 1] = allRecordsForMonth.get(i).getCaloriesBurn();
            } else {
                fArr[allRecordsForMonth.get(i).getHours()] = 0.0f;
            }
        }
        Description description = new Description();
        description.setText("");
        this.mBarCharViewMonthly.setDescription(description);
        this.mBarCharViewMonthly.setDrawGridBackground(false);
        this.mBarCharViewMonthly.setDrawBarShadow(false);
        this.mBarCharViewMonthly.getAxisLeft().setEnabled(true);
        this.mBarCharViewMonthly.getAxisRight().setEnabled(true);
        XAxis xAxis = this.mBarCharViewMonthly.getXAxis();
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1.0f);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new C08782());
        ArrayList arrayList = new ArrayList();
        for (int i2 = 0; i2 < 31; i2++) {
            arrayList.add(new BarEntry(i2, fArr[i2]));
        }
        BarDataSet barDataSet = new BarDataSet(arrayList, getResources().getString(R.string.monthly) + Calendar.getInstance().getDisplayName(2, 2, Locale.getDefault()));
        barDataSet.setColor(ContextCompat.getColor(this, R.color.chart));
        barDataSet.setValueTextColor(ContextCompat.getColor(this, R.color.chart));
        barDataSet.setValueTextSize(0.0f);
        ArrayList arrayList2 = new ArrayList();
        arrayList2.add(barDataSet);
        this.mBarCharViewMonthly.setData(new BarData(arrayList2));
        this.mBarCharViewMonthly.setFitBars(true);
        this.mBarCharViewMonthly.invalidate();
    }

    protected void DailyChart() {
        float[] fArr = new float[24];
        DataSource dataSource = new DataSource(this);
        dataSource.open();
        Calendar calendar = Calendar.getInstance();
        List<SingleRow> allRecordsForDay = dataSource.getAllRecordsForDay(calendar.get(7), calendar.get(2), calendar.get(1));
        for (int i = 0; i < allRecordsForDay.size(); i++) {
            if (allRecordsForDay.get(i) != null) {
                fArr[allRecordsForDay.get(i).getHours()] = allRecordsForDay.get(i).getCaloriesBurn();
            } else {
                fArr[allRecordsForDay.get(i).getHours()] = 0.0f;
            }
        }
        Description description = new Description();
        description.setText("");
        this.mChartView.setDescription(description);
        this.mChartView.setDrawGridBackground(false);
        this.mChartView.getAxisLeft().setEnabled(true);
        this.mChartView.getAxisRight().setEnabled(true);
        XAxis xAxis = this.mChartView.getXAxis();
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1.0f);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new C08793());
        ArrayList arrayList = new ArrayList();
        for (int i2 = 0; i2 < 24; i2++) {
            arrayList.add(new Entry(i2, fArr[i2]));
        }
        LineDataSet lineDataSet = new LineDataSet(arrayList, getResources().getString(R.string.daily));
        lineDataSet.setColor(ContextCompat.getColor(this, R.color.chart));
        lineDataSet.setValueTextColor(ContextCompat.getColor(this, R.color.chart));
        lineDataSet.setValueTextSize(0.0f);
        ArrayList arrayList2 = new ArrayList();
        arrayList2.add(lineDataSet);
        this.mChartView.setData(new LineData(arrayList2));
        this.mChartView.invalidate();
    }

    
    
    public class C08771 extends ValueFormatter implements IAxisValueFormatter {
        C08771() {
        }

        @Override 
        public String getFormattedValue(float f, AxisBase axisBase) {
            switch ((int) f) {
                case 0:
                    Chart_Calorie_Activity.this.cal.set(7, 0);
                    return Chart_Calorie_Activity.this.cal.getDisplayName(7, 1, Locale.getDefault());
                case 1:
                    Chart_Calorie_Activity.this.cal.set(7, 1);
                    return Chart_Calorie_Activity.this.cal.getDisplayName(7, 1, Locale.getDefault());
                case 2:
                    Chart_Calorie_Activity.this.cal.set(7, 2);
                    return Chart_Calorie_Activity.this.cal.getDisplayName(7, 1, Locale.getDefault());
                case 3:
                    Chart_Calorie_Activity.this.cal.set(7, 3);
                    return Chart_Calorie_Activity.this.cal.getDisplayName(7, 1, Locale.getDefault());
                case 4:
                    Chart_Calorie_Activity.this.cal.set(7, 4);
                    return Chart_Calorie_Activity.this.cal.getDisplayName(7, 1, Locale.getDefault());
                case 5:
                    Chart_Calorie_Activity.this.cal.set(7, 5);
                    return Chart_Calorie_Activity.this.cal.getDisplayName(7, 1, Locale.getDefault());
                case 6:
                    Chart_Calorie_Activity.this.cal.set(7, 6);
                    return Chart_Calorie_Activity.this.cal.getDisplayName(7, 1, Locale.getDefault());
                default:
                    Chart_Calorie_Activity.this.cal.set(7, 0);
                    return Chart_Calorie_Activity.this.cal.getDisplayName(7, 1, Locale.getDefault());
            }
        }
    }

    
    
    public class C08782 extends ValueFormatter implements IAxisValueFormatter {
        C08782() {
        }

        @Override 
        public String getFormattedValue(float f, AxisBase axisBase) {
            return (((int) f) + 1) + "";
        }
    }

    
    
    public class C08793 extends ValueFormatter implements IAxisValueFormatter {
        C08793() {
        }

        @Override 
        public String getFormattedValue(float f, AxisBase axisBase) {
            if (f == 0.0f) {
                return "12 AM";
            }
            if (f < 12.0f) {
                return ((int) f) + " AM";
            } else if (f == 12.0f) {
                return "12 PM";
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append(((int) f) - 12);
                sb.append(" PM");
                return sb.toString();
            }
        }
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
