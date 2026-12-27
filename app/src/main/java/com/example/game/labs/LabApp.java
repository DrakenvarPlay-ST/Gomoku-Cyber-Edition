package com.example.game.labs;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;

public class LabApp extends Application
        implements Application.ActivityLifecycleCallbacks {

    private static final String TAG = "TOMOKU_LIFE";

    @Override
    public void onCreate() {
        super.onCreate();

        registerActivityLifecycleCallbacks(this);

        Log.i(TAG, "APPLICATION STARTED");
    }

    private void event(Activity activity, String method) {

        Log.i(
                TAG,
                activity.getClass().getSimpleName()
                        + "#"
                        + Integer.toHexString(
                        System.identityHashCode(activity)
                )
                        + " " + method
                        + " rotation="
                        + activity.isChangingConfigurations()
                        + " finish="
                        + activity.isFinishing()
        );
    }

    @Override
    public void onActivityCreated(
            Activity activity,
            Bundle savedInstanceState
    ) {
        event(
                activity,
                "onCreate restored="
                        + (savedInstanceState != null)
        );
    }

    @Override
    public void onActivityStarted(Activity activity) {
        event(activity, "onStart");
    }

    @Override
    public void onActivityResumed(Activity activity) {
        event(activity, "onResume");
    }

    @Override
    public void onActivityPaused(Activity activity) {
        event(activity, "onPause");
    }

    @Override
    public void onActivityStopped(Activity activity) {
        event(activity, "onStop");
    }

    @Override
    public void onActivitySaveInstanceState(
            Activity activity,
            Bundle outState
    ) {
        event(activity, "onSaveInstanceState");
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        event(activity, "onDestroy");
    }
}