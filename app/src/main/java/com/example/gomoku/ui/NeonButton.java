package com.example.gomoku.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;

public class NeonButton extends Button {

    public NeonButton(Context context) {
        super(context);

        setAllCaps(false);
        setTextSize(15);
        setTextColor(Color.WHITE);
        setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        GradientDrawable background =
                new GradientDrawable(
                        GradientDrawable.Orientation.LEFT_RIGHT,
                        new int[]{
                                Color.rgb(8, 145, 178),
                                Color.rgb(124, 58, 237)
                        }
                );

        background.setCornerRadius(dp(context, 14));

        background.setStroke(
                dp(context, 1),
                Color.rgb(34, 211, 238)
        );

        setBackground(background);

        setElevation(dp(context, 4));

        setPadding(
                dp(context, 16),
                dp(context, 8),
                dp(context, 16),
                dp(context, 8)
        );
    }

    private int dp(Context context, int value) {
        return Math.round(
                value * context.getResources()
                        .getDisplayMetrics().density
        );
    }
}