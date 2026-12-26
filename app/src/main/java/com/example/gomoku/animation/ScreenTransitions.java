package com.example.gomoku.animation;

import android.app.Activity;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

public class ScreenTransitions {

    public static void fade(Activity activity) {

        activity.overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out
        );
    }

    public static void slide(Activity activity) {

        activity.overridePendingTransition(
                android.R.anim.slide_in_left,
                android.R.anim.fade_out
        );
    }
}