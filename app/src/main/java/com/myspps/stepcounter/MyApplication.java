package com.myspps.stepcounter;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;


import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.UnityAds;

import java.util.Date;

public class MyApplication extends Application {



    public static Context context1;

    private static final String UNITY_GAME_ID = "5937712"; // from Unity Dashboard
    private static final boolean TEST_MODE = false;



    @Override
    public void onCreate() {
        super.onCreate();

        context1 = getApplicationContext();

        UnityAds.initialize(this, UNITY_GAME_ID, TEST_MODE, new IUnityAdsInitializationListener() {
            @Override
            public void onInitializationComplete() {
                Log.d("UnityAds", "Initialization complete.");
            }

            @Override
            public void onInitializationFailed(UnityAds.UnityAdsInitializationError error, String message) {
                Log.e("UnityAds", "Initialization failed: " + error + " - " + message);
            }
        });

    }

}