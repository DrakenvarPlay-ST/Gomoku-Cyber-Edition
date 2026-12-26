package com.example.gomoku.animation;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;

public class BoardAnimator {

    public void animateMove(View view) {

        view.setAlpha(0f);
        view.setScaleX(0.5f);
        view.setScaleY(0.5f);

        ObjectAnimator alpha =
                ObjectAnimator.ofFloat(view, "alpha", 0f, 1f);

        ObjectAnimator scaleX =
                ObjectAnimator.ofFloat(view, "scaleX", 0.5f, 1f);

        ObjectAnimator scaleY =
                ObjectAnimator.ofFloat(view, "scaleY", 0.5f, 1f);

        AnimatorSet set = new AnimatorSet();

        set.playTogether(alpha, scaleX, scaleY);
        set.setDuration(250);
        set.start();
    }

    public void pulse(View view) {

        ObjectAnimator pulse = ObjectAnimator.ofFloat(
                view,
                "alpha",
                1f,
                0.55f,
                1f
        );

        pulse.setDuration(700);
        pulse.setRepeatCount(2);
        pulse.start();
    }
}