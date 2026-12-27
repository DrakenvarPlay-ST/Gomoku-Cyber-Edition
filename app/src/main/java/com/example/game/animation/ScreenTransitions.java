package com.example.game.animation;

import android.app.Activity;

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