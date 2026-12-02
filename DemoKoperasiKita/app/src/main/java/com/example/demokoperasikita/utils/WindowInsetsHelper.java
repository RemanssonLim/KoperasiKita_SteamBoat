package com.example.demokoperasikita.utils;

import android.app.Activity;
import android.view.View;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public final class WindowInsetsHelper {

    private WindowInsetsHelper() {
    }

    // =====================================
    // SAFE AREA ACTIVITY
    // =====================================

    public static void apply(
            Activity activity,
            int backgroundColor,
            boolean bottomNavigationHandlesInsets,
            boolean lightNavigationBar
    ) {

        WindowCompat.setDecorFitsSystemWindows(
                activity.getWindow(),
                false
        );

        View rootView =
                activity.findViewById(android.R.id.content);

        rootView.setBackgroundColor(
                ContextCompat.getColor(
                        activity,
                        backgroundColor
                )
        );

        final int initialLeft = rootView.getPaddingLeft();
        final int initialTop = rootView.getPaddingTop();
        final int initialRight = rootView.getPaddingRight();
        final int initialBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(
                rootView,
                (view, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );

                    Insets keyboard = insets.getInsets(
                            WindowInsetsCompat.Type.ime()
                    );

                    int bottomPadding;

                    if (bottomNavigationHandlesInsets) {

                        bottomPadding = 0;

                    } else {

                        bottomPadding = Math.max(
                                bars.bottom,
                                keyboard.bottom
                        );
                    }

                    view.setPadding(
                            initialLeft + bars.left,
                            initialTop + bars.top,
                            initialRight + bars.right,
                            initialBottom + bottomPadding
                    );

                    if (bottomNavigationHandlesInsets) {

                        return new WindowInsetsCompat.Builder(insets)
                                .setInsets(
                                        WindowInsetsCompat.Type.statusBars(),
                                        Insets.NONE
                                )
                                .setInsets(
                                        WindowInsetsCompat.Type.displayCutout(),
                                        Insets.NONE
                                )
                                .setInsets(
                                        WindowInsetsCompat.Type.navigationBars(),
                                        Insets.of(0, 0, 0, bars.bottom)
                                )
                                .build();
                    }

                    return WindowInsetsCompat.CONSUMED;
                }
        );

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(
                        activity.getWindow(),
                        activity.getWindow().getDecorView()
                );

        // Ikon status bar putih
        controller.setAppearanceLightStatusBars(false);

        // Warna ikon navigation bar
        controller.setAppearanceLightNavigationBars(
                lightNavigationBar
        );

        ViewCompat.requestApplyInsets(rootView);
    }
}