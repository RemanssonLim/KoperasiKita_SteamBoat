package com.example.demokoperasikita.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import com.example.demokoperasikita.network.ApiClient;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pemuat gambar ringan untuk foto produk.
 * Hasil disimpan di cache memori agar daftar tidak mengunduh berulang.
 */
public final class ImageLoader {

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(40);

    private ImageLoader() {
    }

    public static void load(ImageView target, String path) {
        if (target == null || path == null || path.trim().isEmpty()) {
            return;
        }

        String url = path.startsWith("http")
                ? path
                : ApiClient.BASE_URL + path;

        target.setTag(url);
        Bitmap cached = CACHE.get(url);

        if (cached != null) {
            target.setImageBitmap(cached);
            return;
        }

        target.setImageDrawable(null);

        EXECUTOR.execute(() -> {
            Bitmap bitmap = download(url);

            if (bitmap == null) {
                return;
            }

            CACHE.put(url, bitmap);

            MAIN.post(() -> {
                if (url.equals(target.getTag())) {
                    target.setImageBitmap(bitmap);
                }
            });
        });
    }

    private static Bitmap download(String url) {
        HttpURLConnection connection = null;

        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(10000);

            try (InputStream input = connection.getInputStream()) {
                return BitmapFactory.decodeStream(input);
            }
        } catch (Exception error) {
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
