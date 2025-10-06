package com.myspps.stepcounter.activity;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.preference.PreferenceManager;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.myspps.stepcounter.R;
import com.github.mikephil.charting.charts.BarChart;
import de.hdodenhof.circleimageview.CircleImageView;
import com.myspps.stepcounter.DB.MySQLiteHelper;
import com.myspps.stepcounter.PedometerSettings;
import com.myspps.stepcounter.StepService;
import com.myspps.stepcounter.communicator;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;


public class MainActivity extends AppCompatActivity implements communicator {
    private static final int CALORIES_MSG = 5;
    private static final long DAY = 86400000;
    private static final int DISTANCE_MSG = 3;
    private static final long HOUR = 3600000;
    private static final int HOURS = 24;
    private static final int PACE_MSG = 2;
    private static final int PERMISSION_REQUEST_CODE = 1;
    private static final int SPEED_MSG = 4;
    private static final int STEPS_MSG = 1;
    private static final String TAG = "Pedometer";
    public static boolean mIsRunning;
    private Activity activity;
    Context context;
    private ProgressBar donutProgress;
    Typeface font;
    Typeface font1;
    CircleImageView img_add_photo_main;
    ImageView img_playstop;
    LinearLayout lin_back;
    LinearLayout lin_bmi;
    LinearLayout lin_calorie_chart;
    LinearLayout lin_gps;
    LinearLayout lin_history;
    LinearLayout lin_playstop;
    LinearLayout lin_setgoal;
    LinearLayout lin_setting;
    LinearLayout lin_step_chart;
    private int mCaloriesValue;
    private TextView mCaloriesValueView;
    private BarChart mChartView;

    private float mDesiredPaceOrSpeed;
    TextView mDesiredPaceView;
    private float mDistanceValue;
    private TextView mDistanceValueView;
    private TextView mDistenceValueViewDis;
    private boolean mIsMetric;
    private int mMaintain;
    private float mMaintainInc;
    private int mPaceValue;
    private TextView mPaceValueView;
    private PedometerSettings mPedometerSettings;
    private StepService mService;
    private SharedPreferences mSettings;
    private float mSpeedValue;
    private TextView mSpeedValueView;
    private int mStepValue;
    SharedPreferences pref;
    TextView txt_bmi;
    TextView txt_btn_goal;
    TextView txt_calorie;
    TextView txt_counter;
    TextView txt_goal;
    TextView txt_goal_hint;
    TextView txt_gps;
    TextView txt_height;
    TextView txt_history;
    TextView txt_name;
    TextView txt_progress;
    TextView txt_step;
    TextView txt_target;
    TextView txt_title;
    TextView txt_weight;
    int forThishorsSteps = 0;
    boolean isBound = false;
    private final int itemcount = 24;
    private StepService.ICallback mCallback = new C08696();
    private ServiceConnection mConnection = new C04985();
    private Handler mHandler = new C04997();
    private boolean mQuitting = false;
    private Handler progressHandler = new Handler();

    private static final String INTERSTITIAL_ID = "Interstitial_Android";


    @Override 
    public void respond(String str) {
    }

    
    @Override 
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_main);
        loadAd();




        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP, Intent.FLAG_ACTIVITY_CLEAR_TOP);
        }


        this.pref = PreferenceManager.getDefaultSharedPreferences(this);
        this.font = Typeface.createFromAsset(getAssets(), "Titillium-Semibold.otf");
        this.font1 = Typeface.createFromAsset(getAssets(), "Titillium-Regular.otf");
        this.context = this;
        this.activity = this;
        if (Build.VERSION.SDK_INT > 21 && !checkPermission()) {
            requestPermission();
        }
        this.lin_setgoal = (LinearLayout) findViewById(R.id.lin_setgoal);
        this.lin_playstop = (LinearLayout) findViewById(R.id.lin_playstop);
        this.lin_step_chart = (LinearLayout) findViewById(R.id.lin_step_chart);
        this.lin_calorie_chart = (LinearLayout) findViewById(R.id.lin_calorie_chart);
        this.lin_bmi = (LinearLayout) findViewById(R.id.lin_bmi);
        this.lin_history = (LinearLayout) findViewById(R.id.lin_history);
        this.lin_gps = (LinearLayout) findViewById(R.id.lin_gps);
        this.img_playstop = (ImageView) findViewById(R.id.img_playstop);
        this.img_add_photo_main = (CircleImageView) findViewById(R.id.img_add_photo_main);
        this.lin_back = (LinearLayout) findViewById(R.id.lin_back);
        this.lin_setting = (LinearLayout) findViewById(R.id.lin_setting);
        this.lin_back.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                MainActivity.this.finish();
            }
        });
        this.lin_setting.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                showAd();
                Intent intent = new Intent(MainActivity.this, Settings.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity.this.startActivity(intent);
            }
        });
        this.img_add_photo_main.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                showAd();
                Intent intent = new Intent(MainActivity.this, Set_Profile_Activity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity.this.startActivity(intent);
            }
        });
        this.lin_setgoal.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                showAd();
                Intent intent = new Intent(MainActivity.this, Set_Goal_Activity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity.this.startActivity(intent);
            }
        });
        this.lin_step_chart.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                showAd();
                Intent intent = new Intent(MainActivity.this, Chart_Step_Activity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity.this.startActivity(intent);
            }
        });
        this.lin_calorie_chart.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                showAd();
                Intent intent = new Intent(MainActivity.this, Chart_Calorie_Activity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity.this.startActivity(intent);
            }
        });
        this.lin_bmi.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                showAd();
                Intent intent = new Intent(MainActivity.this, BMI_Calculator_Activity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity.this.startActivity(intent);
            }
        });
        this.lin_history.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                showAd();
                Intent intent = new Intent(MainActivity.this, History_Activity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity.this.startActivity(intent);
            }
        });
        this.lin_playstop.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                showAd();
                if (MainActivity.mIsRunning) {
                    MainActivity.this.unbindStepService();
                    MainActivity.this.stopStepService();
                    MainActivity.this.img_playstop.setImageResource(R.drawable.btn_play);
                    MainActivity.this.txt_counter.setText("Play Counter");
                    return;
                }
                MainActivity.this.startStepService();
                MainActivity.this.bindStepService();
                MainActivity.this.img_playstop.setImageResource(R.drawable.stop_icon);
                MainActivity.this.txt_counter.setText("Stop Counter");
            }
        });
        this.lin_gps.setOnClickListener(new View.OnClickListener() { 
            @Override 
            public void onClick(View view) {
                showAd();
                Intent intent = new Intent(MainActivity.this, MapsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MainActivity.this.startActivity(intent);
            }
        });
        this.txt_name = (TextView) findViewById(R.id.txt_main_name);
        this.txt_progress = (TextView) findViewById(R.id.txt_main_progress);
        this.txt_goal = (TextView) findViewById(R.id.txt_main_goal);
        this.txt_weight = (TextView) findViewById(R.id.txt_main_weight);
        this.txt_height = (TextView) findViewById(R.id.txt_main_height);
        this.txt_step = (TextView) findViewById(R.id.txt_step);
        this.txt_calorie = (TextView) findViewById(R.id.txt_calorie);
        this.txt_bmi = (TextView) findViewById(R.id.txt_bmi);
        this.txt_history = (TextView) findViewById(R.id.txt_history);
        this.txt_goal_hint = (TextView) findViewById(R.id.txt_goal_hint);
        this.txt_counter = (TextView) findViewById(R.id.txt_counter);
        this.txt_gps = (TextView) findViewById(R.id.txt_gps);
        this.txt_title = (TextView) findViewById(R.id.txt_title);
        this.txt_btn_goal = (TextView) findViewById(R.id.txt_btn_goal);
        this.txt_target = (TextView) findViewById(R.id.txttarget);
        this.txt_step.setTypeface(this.font);
        this.txt_calorie.setTypeface(this.font);
        this.txt_bmi.setTypeface(this.font);
        this.txt_history.setTypeface(this.font);
        this.txt_goal_hint.setTypeface(this.font);
        this.txt_counter.setTypeface(this.font);
        this.txt_name.setTypeface(this.font);
        this.txt_title.setTypeface(this.font);
        this.txt_btn_goal.setTypeface(this.font);
        this.txt_gps.setTypeface(this.font);
        this.txt_height.setTypeface(this.font1);
        this.txt_weight.setTypeface(this.font1);
        this.txt_goal.setTypeface(this.font1);
        this.txt_progress.setTypeface(this.font1);
        this.txt_target.setTypeface(this.font1);
        String string = this.pref.getString("img_photo", "");
        if (string.equalsIgnoreCase("")) {
            this.img_add_photo_main.setImageResource(R.drawable.add_img);
        } else {
            this.img_add_photo_main.setImageBitmap(decodeBase64(string));
        }
        String string2 = this.pref.getString("Name", "");
        if (string2.isEmpty()) {
            this.txt_name.setText("");
        } else {
            this.txt_name.setText(string2);
        }
        float f = this.pref.getFloat("Weight", 0.0f);
        if (f == 0.0f) {
            this.txt_weight.setText("");
        } else {
            TextView textView = this.txt_weight;
            textView.setText("Weight :" + String.valueOf(f) + "kg");
        }
        float f2 = this.pref.getFloat("Height", 0.0f);
        if (f2 == 0.0f) {
            this.txt_height.setText("");
        } else {
            TextView textView2 = this.txt_height;
            textView2.setText("Height :" + String.valueOf(f2) + "ft");
        }
        this.forThishorsSteps = 0;
        this.donutProgress = (ProgressBar) findViewById(R.id.lin_progress);
        this.mPaceValueView = (TextView) findViewById(R.id.pace_value);
        this.mDistanceValueView = (TextView) findViewById(R.id.distance_value);
        this.mSpeedValueView = (TextView) findViewById(R.id.speed_value);
        this.mCaloriesValueView = (TextView) findViewById(R.id.calories_value);
        this.mDistenceValueViewDis = (TextView) findViewById(R.id.disdis);
        this.mSettings = PreferenceManager.getDefaultSharedPreferences(this);
        this.mPedometerSettings = new PedometerSettings(this.mSettings);
        this.mSettings = PreferenceManager.getDefaultSharedPreferences(this);
        this.mPedometerSettings = new PedometerSettings(this.mSettings);
        int round = Math.round(Float.parseFloat(this.mSettings.getString("Goal", "1000").trim()));
        mIsRunning = this.mPedometerSettings.isServiceRunning();
        this.mIsMetric = this.mPedometerSettings.isMetric();
        this.donutProgress.setMax(round);
        TextView textView3 = this.txt_goal;
        textView3.setText("/" + round + "");
        TextView textView4 = this.txt_progress;
        textView4.setText(this.donutProgress.getProgress() + "");
        if (mIsRunning) {
            startStepService();
            bindStepService();
        } else {
            SharedPreferences sharedPreferences = getSharedPreferences("state", 0);
            TextView textView5 = this.mPaceValueView;
            textView5.setText(sharedPreferences.getInt("pace", 0) + " pace");
            TextView textView6 = this.mDistanceValueView;
            textView6.setText(sharedPreferences.getFloat("distance", 0.0f) + " km");
            TextView textView7 = this.mSpeedValueView;
            textView7.setText(sharedPreferences.getFloat("speed", 0.0f) + " km/h");
            TextView textView8 = this.mCaloriesValueView;
            textView8.setText(sharedPreferences.getFloat(MySQLiteHelper.COLUMN_CALORIES, 0.0f) + " kcal");
            this.donutProgress.setProgress(sharedPreferences.getInt(MySQLiteHelper.COLUMN_STEPS, 0));
        }
        Log.i("oncreateView", "oncreateVIEW");
        this.mSettings = PreferenceManager.getDefaultSharedPreferences(this);
        PedometerSettings pedometerSettings = new PedometerSettings(this.mSettings);
        this.mPedometerSettings = pedometerSettings;
        this.mIsMetric = pedometerSettings.isMetric();
        this.forThishorsSteps = 0;
        this.mPaceValueView.setTypeface(this.font);
        this.mDistanceValueView.setTypeface(this.font);
        this.mSpeedValueView.setTypeface(this.font);
        this.mCaloriesValueView.setTypeface(this.font);
        mIsRunning = this.mPedometerSettings.isServiceRunning();
        int maintainOption = this.mPedometerSettings.getMaintainOption();
        this.mMaintain = maintainOption;
        if (maintainOption == PedometerSettings.M_PACE) {
            this.mMaintainInc = 5.0f;
            this.mDesiredPaceOrSpeed = this.mPedometerSettings.getDesiredPace();
        } else if (this.mMaintain == PedometerSettings.M_SPEED) {
            this.mDesiredPaceOrSpeed = this.mPedometerSettings.getDesiredSpeed();
            this.mMaintainInc = 0.1f;
        }
    }

    public static Bitmap decodeBase64(String str) {
        byte[] decode = Base64.decode(str, 0);
        return BitmapFactory.decodeByteArray(decode, 0, decode.length);
    }

    
    class C04985 implements ServiceConnection {
        C04985() {
        }

        @Override 
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            MainActivity.this.mService = ((StepService.StepBinder) iBinder).getService();
            MainActivity.this.mService.registerCallback(MainActivity.this.mCallback);
            MainActivity.this.mService.reloadSettings();
        }

        @Override 
        public void onServiceDisconnected(ComponentName componentName) {
            MainActivity.this.mService = null;
        }
    }

    
    class C04997 extends Handler {
        C04997() {
        }

        @Override 
        public void handleMessage(Message message) {
            try {
                MainActivity.this.getSharedPreferences("state", 0);
                int i = message.what;
                if (i == 1) {
                    MainActivity.this.mStepValue = message.arg1;
                    MainActivity.this.donutProgress.setProgress(MainActivity.this.mStepValue);
                    TextView textView = MainActivity.this.txt_progress;
                    textView.setText(MainActivity.this.mStepValue + "");
                    MainActivity mainActivity = MainActivity.this;
                    mainActivity.respond("steps are " + MainActivity.this.mStepValue + "increased");
                } else if (i == 2) {
                    MainActivity.this.mPaceValue = message.arg1;
                    if (MainActivity.this.mPaceValue <= 0) {
                        MainActivity.this.mPaceValueView.setText("0 pace");
                        return;
                    }
                    TextView textView2 = MainActivity.this.mPaceValueView;
                    textView2.setText("" + MainActivity.this.mPaceValue + " pace");
                } else if (i == 3) {
                    MainActivity.this.mDistanceValue = message.arg1 / 1000.0f;
                    float f = MainActivity.this.mDistanceValue;
                    int i2 = R.string.kilometers;
                    if (f <= 0.0f) {
                        TextView textView3 = MainActivity.this.mDistanceValueView;
                        StringBuilder sb = new StringBuilder();
                        sb.append("0 ");
                        Resources resources = MainActivity.this.getResources();
                        if (!MainActivity.this.mIsMetric) {
                            i2 = R.string.miles;
                        }
                        sb.append(resources.getString(i2));
                        textView3.setText(sb.toString());
                        return;
                    }
                    TextView textView4 = MainActivity.this.mDistanceValueView;
                    StringBuilder sb2 = new StringBuilder();
                    sb2.append(("" + (MainActivity.this.mDistanceValue + 1.0E-6f)).substring(0, 5));
                    sb2.append(" ");
                    Resources resources2 = MainActivity.this.getResources();
                    if (!MainActivity.this.mIsMetric) {
                        i2 = R.string.miles;
                    }
                    sb2.append(resources2.getString(i2));
                    textView4.setText(sb2.toString());
                } else if (i != 4) {
                    if (i == 5) {
                        MainActivity.this.mCaloriesValue = message.arg1;
                        if (MainActivity.this.mCaloriesValue <= 0) {
                            TextView textView5 = MainActivity.this.mCaloriesValueView;
                            textView5.setText("0 " + MainActivity.this.getResources().getString(R.string.calories_burned));
                            return;
                        }
                        TextView textView6 = MainActivity.this.mCaloriesValueView;
                        textView6.setText("" + MainActivity.this.mCaloriesValue + " " + MainActivity.this.getResources().getString(R.string.calories_burned));
                        return;
                    }
                    super.handleMessage(message);
                } else {
                    MainActivity.this.mSpeedValue = message.arg1 / 1000.0f;
                    float f2 = MainActivity.this.mSpeedValue;
                    int i3 = R.string.kilometers_per_hour;
                    if (f2 <= 0.0f) {
                        TextView textView7 = MainActivity.this.mSpeedValueView;
                        StringBuilder sb3 = new StringBuilder();
                        sb3.append("0 ");
                        Resources resources3 = MainActivity.this.getResources();
                        if (!MainActivity.this.mIsMetric) {
                            i3 = R.string.miles_per_hour;
                        }
                        sb3.append(resources3.getString(i3));
                        textView7.setText(sb3.toString());
                        return;
                    }
                    TextView textView8 = MainActivity.this.mSpeedValueView;
                    StringBuilder sb4 = new StringBuilder();
                    sb4.append(("" + (MainActivity.this.mSpeedValue + 1.0E-6f)).substring(0, 4));
                    sb4.append(" ");
                    Resources resources4 = MainActivity.this.getResources();
                    if (!MainActivity.this.mIsMetric) {
                        i3 = R.string.miles_per_hour;
                    }
                    sb4.append(resources4.getString(i3));
                    textView8.setText(sb4.toString());
                }
            } catch (Exception unused) {
            }
        }
    }

    
    class C08696 implements StepService.ICallback {
        C08696() {
        }

        @Override 
        public void stepsChanged(int i) {
            MainActivity.this.mHandler.sendMessage(MainActivity.this.mHandler.obtainMessage(1, i, 0));
        }

        @Override 
        public void paceChanged(int i) {
            MainActivity.this.mHandler.sendMessage(MainActivity.this.mHandler.obtainMessage(2, i, 0));
        }

        @Override 
        public void distanceChanged(float f) {
            MainActivity.this.mHandler.sendMessage(MainActivity.this.mHandler.obtainMessage(3, (int) (f * 1000.0f), 0));
        }

        @Override 
        public void speedChanged(float f) {
            MainActivity.this.mHandler.sendMessage(MainActivity.this.mHandler.obtainMessage(4, (int) (f * 1000.0f), 0));
        }

        @Override 
        public void caloriesChanged(float f) {
            MainActivity.this.mHandler.sendMessage(MainActivity.this.mHandler.obtainMessage(5, (int) f, 0));
        }
    }

    private void savePaceSetting() {
        this.mPedometerSettings.savePaceOrSpeedSetting(this.mMaintain, this.mDesiredPaceOrSpeed);
    }

    
    public void startStepService() {
        if (mIsRunning) {
            return;
        }
        Log.i(TAG, "[SERVICE] Start");
        this.mSettings = PreferenceManager.getDefaultSharedPreferences(this);
        this.mPedometerSettings = new PedometerSettings(this.mSettings);
        this.mSettings.edit().putBoolean("service_running", true).commit();
        mIsRunning = true;
        startService(new Intent(this, StepService.class));
    }

    
    public void bindStepService() {
        Log.i(TAG, "[SERVICE] Bind");
        this.isBound = true;
        bindService(new Intent(this, StepService.class), this.mConnection, 3);
    }

    
    public void unbindStepService() {
        Log.i(TAG, "[SERVICE] Unbind");
        if (this.isBound) {
            unbindService(this.mConnection);
        }
        this.isBound = false;
    }

    
    public void stopStepService() {
        Log.i(TAG, "[SERVICE] Stop");
        if (this.mService != null) {
            Log.i(TAG, "[SERVICE] stopService");
            stopService(new Intent(this, StepService.class));
        }
        this.mSettings = PreferenceManager.getDefaultSharedPreferences(this);
        this.mPedometerSettings = new PedometerSettings(this.mSettings);
        this.mSettings.edit().putBoolean("service_running", false).commit();
        mIsRunning = false;
    }

    public void resetValues(boolean z) {
        StepService stepService = this.mService;
        if (stepService == null || !mIsRunning) {
            this.mPaceValueView.setText("0");
            this.mDistanceValueView.setText("0");
            this.mSpeedValueView.setText("0");
            this.mCaloriesValueView.setText("0");
            SharedPreferences.Editor edit = getSharedPreferences("state", 0).edit();
            if (z) {
                edit.putInt(MySQLiteHelper.COLUMN_STEPS, 0);
                edit.putInt("pace", 0);
                edit.putFloat("distance", 0.0f);
                edit.putFloat("speed", 0.0f);
                edit.putFloat(MySQLiteHelper.COLUMN_CALORIES, 0.0f);
                edit.commit();
                return;
            }
            return;
        }
        stepService.resetValues();
    }

    
    @Override 
    public void onResume() {
        super.onResume();
    }

    @Override 
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    private boolean checkPermission() {
        return ContextCompat.checkSelfPermission(this.context, "android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(this.activity, new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 1);
    }

    @Override 
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 1 && iArr.length > 0) {
            int i2 = iArr[0];
        }
    }

    public void loadAd() {
        UnityAds.load(INTERSTITIAL_ID, new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String placementId) {
                Log.d("UnityAds", "Ad loaded: " + placementId);
//                showAd(); // You can show right away or later
            }

            @Override
            public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {
                Log.e("UnityAds", "Failed to load: " + placementId + " - " + error + " - " + message);
            }
        });
    }

    public void showAd() {
        UnityAds.show(this, INTERSTITIAL_ID, new IUnityAdsShowListener() {
            @Override
            public void onUnityAdsShowStart(String placementId) {
                Log.d("UnityAds", "Ad started: " + placementId);
            }

            @Override
            public void onUnityAdsShowClick(String placementId) {
                Log.d("UnityAds", "Ad clicked: " + placementId);
            }

            @Override
            public void onUnityAdsShowComplete(String placementId, UnityAds.UnityAdsShowCompletionState state) {
                Log.d("UnityAds", "Ad completed: " + placementId + " - " + state);
                loadAd();


            }

            @Override
            public void onUnityAdsShowFailure(String placementId, UnityAds.UnityAdsShowError error, String message) {
                Log.e("UnityAds", "Ad failed: " + placementId + " - " + error + " - " + message);
                loadAd();

            }
        });
    }
}

