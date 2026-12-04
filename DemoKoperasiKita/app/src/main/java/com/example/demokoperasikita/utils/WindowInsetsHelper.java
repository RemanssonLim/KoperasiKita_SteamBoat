package com.example.demokoperasikita.utils;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
    // SAFE AREA DEFAULT
    // KOMPATIBEL DENGAN ACTIVITY SEBELUMNYA
    // =====================================

    public static void apply(
            Activity activity,
            int backgroundColor,
            boolean bottomNavigationHandlesInsets,
            boolean lightNavigationBar
    ) {

        apply(
                activity,
                backgroundColor,
                backgroundColor,
                bottomNavigationHandlesInsets,
                lightNavigationBar
        );
    }

    // =====================================
    // SAFE AREA DENGAN WARNA ATAS DAN BAWAH
    // =====================================

    public static void apply(
            Activity activity,
            int topBackgroundColor,
            int bottomBackgroundColor,
            boolean bottomNavigationHandlesInsets,
            boolean lightNavigationBar
    ) {

        WindowCompat.setDecorFitsSystemWindows(
                activity.getWindow(),
                false
        );

        View rootView =
                activity.findViewById(android.R.id.content);

        int topColor = ContextCompat.getColor(
                activity,
                topBackgroundColor
        );

        int bottomColor = ContextCompat.getColor(
                activity,
                bottomBackgroundColor
        );

        final int[] bottomInset = {0};

        // =====================================
        // BACKGROUND SAFE AREA
        // =====================================

        rootView.setBackground(new Drawable() {

            private final Paint paint =
                    new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            public void draw(@NonNull Canvas canvas) {

                paint.setColor(topColor);

                canvas.drawRect(
                        getBounds().left,
                        getBounds().top,
                        getBounds().right,
                        getBounds().bottom,
                        paint
                );

                if (bottomInset[0] > 0) {

                    paint.setColor(bottomColor);

                    canvas.drawRect(
                            getBounds().left,
                            getBounds().bottom - bottomInset[0],
                            getBounds().right,
                            getBounds().bottom,
                            paint
                    );
                }
            }

            @Override
            public void setAlpha(int alpha) {
                paint.setAlpha(alpha);
                invalidateSelf();
            }

            @Override
            public void setColorFilter(
                    @Nullable ColorFilter colorFilter
            ) {
                paint.setColorFilter(colorFilter);
                invalidateSelf();
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        });

        final int initialLeft = rootView.getPaddingLeft();
        final int initialTop = rootView.getPaddingTop();
        final int initialRight = rootView.getPaddingRight();
        final int initialBottom = rootView.getPaddingBottom();

        // =====================================
        // WINDOW INSETS
        // =====================================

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
                        bottomInset[0] = 0;

                    } else {

                        bottomPadding = Math.max(
                                bars.bottom,
                                keyboard.bottom
                        );

                        bottomInset[0] = bottomPadding;
                    }

                    view.setPadding(
                            initialLeft + bars.left,
                            initialTop + bars.top,
                            initialRight + bars.right,
                            initialBottom + bottomPadding
                    );

                    if (view.getBackground() != null) {

                        view.getBackground().invalidateSelf();
                    }

                    view.invalidate();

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
                                        Insets.of(
                                                0,
                                                0,
                                                0,
                                                bars.bottom
                                        )
                                )

                                .build();
                    }

                    return WindowInsetsCompat.CONSUMED;
                }
        );

        // =====================================
        // WARNA SYSTEM BAR
        // =====================================

        activity.getWindow().setStatusBarColor(
                android.graphics.Color.TRANSPARENT
        );

        activity.getWindow().setNavigationBarColor(
                android.graphics.Color.TRANSPARENT
        );

        if (android.os.Build.VERSION.SDK_INT >= 29) {

            activity.getWindow()
                    .setNavigationBarContrastEnforced(false);
        }

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(
                        activity.getWindow(),
                        activity.getWindow().getDecorView()
                );

        // IKON STATUS BAR PUTIH

        controller.setAppearanceLightStatusBars(false);

        // WARNA IKON NAVIGATION BAR

        controller.setAppearanceLightNavigationBars(
                lightNavigationBar
        );

        ViewCompat.requestApplyInsets(rootView);
    }
}