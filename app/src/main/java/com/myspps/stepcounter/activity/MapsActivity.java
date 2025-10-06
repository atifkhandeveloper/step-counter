package com.myspps.stepcounter.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import com.myspps.stepcounter.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.appbar.MaterialToolbar;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import com.myspps.stepcounter.DB.MySQLiteHelper;
import com.myspps.stepcounter.PausableChronometer;


public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {
    static final int TIME_DIFFERENCE_THRESHOLD = 60000;
    Toolbar animtoolbar;
    Button btn_pause;
    Button btn_start;
    Button btn_stop;
    Context context;
    private LatLng latLng;
    RelativeLayout layout;
    LinearLayout lin_btn;
    private LocationListener locationListener;
    private LocationManager locationManager;
    ProgressDialog mDialog;
    private GoogleMap mMap;
    private SupportMapFragment mapFragment;
    RelativeLayout map_layout;
    private Location old_location;
    private ArrayList<LatLng> points;
    private SharedPreferences prefs;
    private PausableChronometer timer;
    TextView txt_distance;
    TextView txt_distance_value;
    TextView txt_speed;
    TextView txt_speed_value;
    TextView txt_time;
    TextView txt_title;
    TextView txt_type;
    TextView txt_walk;
    String[] mPermission = {
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.INTERNET",
            "android.permission.ACCESS_NETWORK_STATE"
    };
    boolean flag = false;

    
    @Override 
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Window window = getWindow();
        window.addFlags(Integer.MIN_VALUE);
        window.clearFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        window.setStatusBarColor(getResources().getColor(R.color.color1));
        setContentView(R.layout.activity_maps);




        MaterialToolbar toolbar = (MaterialToolbar) findViewById(R.id.toolbar);
        this.animtoolbar = toolbar;
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("");
        this.animtoolbar.setTitleTextColor(-1);
        this.context = this;
        

        Typeface createFromAsset = Typeface.createFromAsset(getAssets(), "Titillium-Semibold.otf");
        TextView textView = (TextView) findViewById(R.id.txt_title);
        this.txt_title = textView;
        textView.setTypeface(createFromAsset);
        this.txt_type = (TextView) findViewById(R.id.txt_type);
        this.txt_walk = (TextView) findViewById(R.id.txt_walk);
        this.txt_time = (TextView) findViewById(R.id.txt_timer);
        this.txt_distance = (TextView) findViewById(R.id.txt_distance);
        this.txt_distance_value = (TextView) findViewById(R.id.txt_distance_val);
        this.txt_speed = (TextView) findViewById(R.id.txt_speed);
        this.txt_speed_value = (TextView) findViewById(R.id.txt_speed_val);
        this.txt_type.setTypeface(createFromAsset);
        this.txt_walk.setTypeface(createFromAsset);
        this.txt_time.setTypeface(createFromAsset);
        this.txt_distance.setTypeface(createFromAsset);
        this.txt_distance_value.setTypeface(createFromAsset);
        this.txt_speed.setTypeface(createFromAsset);
        this.txt_speed_value.setTypeface(createFromAsset);
        this.mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        this.btn_stop = (Button) findViewById(R.id.btn_stop);
        this.btn_start = (Button) findViewById(R.id.btn_start);
        this.btn_pause = (Button) findViewById(R.id.btn_pause);
        this.btn_stop.setTypeface(createFromAsset);
        this.btn_pause.setTypeface(createFromAsset);
        this.btn_start.setTypeface(createFromAsset);
        this.lin_btn = (LinearLayout) findViewById(R.id.lin_btn);
        this.points = new ArrayList<>();
        this.timer = (PausableChronometer) findViewById(R.id.timer);
        this.prefs = getSharedPreferences("Mapsdata", 0);
        this.btn_stop.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                MapsActivity.this.update_stats(true);
                MapsActivity.this.timer.stop();
                MapsActivity.this.lin_btn.setVisibility(View.GONE);
                MapsActivity.this.btn_start.setVisibility(View.VISIBLE);
            }
        });
        this.btn_start.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                MapsActivity.this.set_starts_location();
                MapsActivity.this.lin_btn.setVisibility(View.VISIBLE);
                MapsActivity.this.btn_start.setVisibility(View.GONE);
                MapsActivity.this.timer.restart();
                MapsActivity.this.txt_distance_value.setText("");
                MapsActivity.this.txt_speed_value.setText("");
            }
        });
        this.btn_pause.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                MapsActivity.this.timer.pause();
                if (!MapsActivity.this.flag) {
                    MapsActivity.this.timer.pause();
                    MapsActivity.this.flag = true;
                    MapsActivity.this.btn_pause.setText("RESUME");
                    return;
                }
                MapsActivity.this.flag = false;
                MapsActivity.this.timer.resume();
                MapsActivity.this.btn_pause.setText("PAUSE");
            }
        });
        this.mapFragment.getMapAsync(this);
        this.timer.setTypeface(createFromAsset);
    }

    @Override 
    public void onMapReady(GoogleMap googleMap) {
        this.locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        this.mMap = googleMap;
        String string = this.prefs.getString("map_type", "Normal");
        if (string.equals("Normal")) {
            this.mMap.setMapType(1);
        } else if (string.equals("Hybrid")) {
            this.mMap.setMapType(4);
        } else if (string.equals("Satellite")) {
            this.mMap.setMapType(2);
        } else if (string.equals("Terrain")) {
            this.mMap.setMapType(3);
        }
    }

    public void set_starts_location() {
        try {
            if (ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") != 0 && ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_COARSE_LOCATION") != 0) {
                ActivityCompat.requestPermissions(this, this.mPermission, 10);
            }
            load_location_on_first_permission();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializeLocationManager() {
        this.locationListener = new C17804();
        if (ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") == 0 || ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_COARSE_LOCATION") == 0) {
            this.locationManager.requestLocationUpdates("network", 5000L, 10.0f, this.locationListener);
            this.locationManager.requestLocationUpdates("gps", 5000L, 10.0f, this.locationListener);
            this.timer.setBase(SystemClock.elapsedRealtime());
            this.timer.start();
            this.timer.setOnChronometerTickListener(new C17815());
        }
    }

    void change_marker(Location location) {
        if (isBetterLocation(this.old_location, location)) {
            LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
            this.latLng = latLng;
            this.points.add(latLng);
            this.mMap.clear();
            this.mMap.addMarker(new MarkerOptions().position(this.points.get(0)).title("Starting Point"));
            this.mMap.addMarker(new MarkerOptions().position(this.latLng).title("You're Here"));
            redrawLine();
            update_stats(false);
        }
        this.old_location = location;
    }

    boolean isBetterLocation(Location location, Location location2) {
        if (location == null) {
            return true;
        }
        boolean z = location2.getTime() > location.getTime();
        boolean z2 = location2.getAccuracy() < location.getAccuracy();
        if (z2 && z) {
            return true;
        }
        return z2 && !z && location2.getTime() - location.getTime() > -60000;
    }

    private void redrawLine() {
        PolylineOptions geodesic = new PolylineOptions().width(15.0f).color(0xffff0000).geodesic(true);
        for (int i = 0; i < this.points.size(); i++) {
            geodesic.add(this.points.get(i));
        }
        this.mMap.addPolyline(geodesic);
    }

    
    @Override 
    public void onStop() {
        super.onStop();
        this.mapFragment.onStop();
        this.timer.stop();
        try {
            if (ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") == 0 || ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_COARSE_LOCATION") == 0) {
                this.locationManager.removeUpdates(this.locationListener);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    @Override 
    public void onDestroy() {
        super.onDestroy();
        try {
            if (ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") == 0 || ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_COARSE_LOCATION") == 0) {
                this.locationManager.removeUpdates(this.locationListener);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    @Override 
    public void onResume() {
        this.mapFragment.onResume();
        super.onResume();
    }

    
    @Override 
    public void onPause() {
        this.mapFragment.onPause();
        super.onPause();
    }

    public double calculate_distance() {
        double d = com.github.mikephil.charting.utils.Utils.DOUBLE_EPSILON;
        for (int i = 1; i < this.points.size(); i++) {
            Location location = new Location("start");
            int i2 = i - 1;
            location.setLatitude(this.points.get(i2).latitude);
            location.setLongitude(this.points.get(i2).longitude);
            Location location2 = new Location("end");
            location2.setLatitude(this.points.get(i).latitude);
            location2.setLongitude(this.points.get(i).longitude);
            d += location.distanceTo(location2);
        }
        return round(((float) d) / 1000.0f, 2, 4);
    }

    public String get_path() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.points.size(); i++) {
            sb.append(String.valueOf(this.points.get(i).latitude) + '!' + String.valueOf(this.points.get(i).longitude) + ',');
        }
        return sb.toString();
    }

    public static double round(double d, int i, int i2) {
        return new BigDecimal(d).setScale(i, i2).doubleValue();
    }

    public void update_stats(boolean z) {
        double calculate_distance = calculate_distance();
        String valueOf = String.valueOf(calculate_distance);
        new SimpleDateFormat("dd-MM-yy").format(Calendar.getInstance().getTime());
        long elapsedRealtime = SystemClock.elapsedRealtime() - this.timer.getBase();
        String str = (String) DateFormat.format("mm:ss", elapsedRealtime);
        String valueOf2 = String.valueOf(round(calculate_distance / ((((float) elapsedRealtime) / 1000.0f) / 3600.0f), 2, 4));
        if (z && this.points.size() > 2) {
            get_path();
            float f = this.prefs.getFloat(MySQLiteHelper.COLUMN_CALORIES, 0.0f);
            float f2 = this.prefs.getFloat("weight_lbs", -1.0f);
            this.prefs.edit().putFloat(MySQLiteHelper.COLUMN_CALORIES, f2 < 0.0f ? f + 0.0f : f + ((float) (f2 * 0.75d * calculate_distance))).apply();
            show_score_dialog(valueOf, str, valueOf2);
        } else if (z) {
            show_score_dialog(valueOf, str, valueOf2);
        }
        TextView textView = this.txt_distance_value;
        textView.setText(valueOf + " KM");
        TextView textView2 = this.txt_speed_value;
        textView2.setText(valueOf2 + " k/h");
    }

    
    public void fetch_start_location(Location location) {
        LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
        this.mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15.0f));
        this.points.add(latLng);
        this.mMap.addMarker(new MarkerOptions().position(this.points.get(0)).title("Starting Point"));
        this.old_location = location;
        this.mDialog.cancel();
        initializeLocationManager();
    }

    @Override 
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (iArr.length <= 0 || iArr[0] != 0) {
            Toast makeText = Toast.makeText(this, "We are unable to get current Location", Toast.LENGTH_SHORT);
            makeText.setGravity(17, 0, 0);
            makeText.show();
            return;
        }
        load_location_on_first_permission();
    }

    private void load_location_on_first_permission() {
        if (ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_FINE_LOCATION") == 0 || ActivityCompat.checkSelfPermission(this, "android.permission.ACCESS_COARSE_LOCATION") == 0) {
            ProgressDialog progressDialog = new ProgressDialog(this);
            this.mDialog = progressDialog;
            progressDialog.setMessage("Fetching Your Starting Location");
            this.mDialog.show();
            this.mDialog.setCanceledOnTouchOutside(false);
            this.locationManager.requestSingleUpdate("network", new C17826(), (Looper) null);
        }
    }

    private void show_score_dialog(String str, String str2, String str3) {
        TextView textView = this.txt_distance_value;
        textView.setText(str + " KM");
        TextView textView2 = this.txt_speed_value;
        textView2.setText(str3 + "k/h ");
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

    
    
    public class C17804 implements LocationListener {
        @Override 
        public void onProviderDisabled(String str) {
        }

        @Override 
        public void onProviderEnabled(String str) {
        }

        @Override 
        public void onStatusChanged(String str, int i, Bundle bundle) {
        }

        C17804() {
        }

        @Override 
        public void onLocationChanged(Location location) {
            MapsActivity.this.change_marker(location);
        }
    }

    
    
    public class C17815 implements Chronometer.OnChronometerTickListener {
        C17815() {
        }

        @Override 
        public void onChronometerTick(Chronometer chronometer) {
            TextView textView = MapsActivity.this.txt_speed_value;
            textView.setText(String.valueOf(MapsActivity.round(MapsActivity.this.calculate_distance() / ((((float) (SystemClock.elapsedRealtime() - MapsActivity.this.timer.getBase())) / 1000.0f) / 3600.0f), 2, 4)) + " k/h");
        }
    }

    
    
    public class C17826 implements LocationListener {
        @Override 
        public void onProviderDisabled(String str) {
        }

        @Override 
        public void onProviderEnabled(String str) {
        }

        @Override 
        public void onStatusChanged(String str, int i, Bundle bundle) {
        }

        C17826() {
        }

        @Override 
        public void onLocationChanged(Location location) {
            MapsActivity.this.fetch_start_location(location);
            Log.d("laa", location.getLongitude() + "");
        }
    }
}
