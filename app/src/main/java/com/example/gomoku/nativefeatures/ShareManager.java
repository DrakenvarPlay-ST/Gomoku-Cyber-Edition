
package com.example.gomoku.nativefeatures;

import android.app.Activity;
import android.content.Intent;

public final class ShareManager {

    private ShareManager() {
    }

    public static void shareText(
            Activity activity,
            String title,
            String text
    ) {

        Intent sendIntent = new Intent(Intent.ACTION_SEND);

        sendIntent.setType("text/plain");

        sendIntent.putExtra(
                Intent.EXTRA_SUBJECT,
                title
        );

        sendIntent.putExtra(
                Intent.EXTRA_TEXT,
                text
        );

        Intent chooser = Intent.createChooser(
                sendIntent,
                "Share Gomoku result"
        );

        activity.startActivity(chooser);
    }
}
