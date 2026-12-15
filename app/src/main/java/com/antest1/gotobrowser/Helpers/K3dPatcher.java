package com.antest1.gotobrowser.Helpers;

import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.Log;
import android.webkit.JavascriptInterface;

import com.antest1.gotobrowser.R;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import okhttp3.ResponseBody;
import retrofit2.Response;

import static android.content.Context.SENSOR_SERVICE;
import static android.hardware.Sensor.TYPE_GYROSCOPE;
import static android.view.Surface.ROTATION_0;
import static android.view.Surface.ROTATION_180;
import static android.view.Surface.ROTATION_270;
import static android.view.Surface.ROTATION_90;
import static com.antest1.gotobrowser.Constants.PREF_LEGACY_RENDERER;
import static com.antest1.gotobrowser.Constants.PREF_MOD_KANTAI3D;
import static com.antest1.gotobrowser.Helpers.KcUtils.getRetrofitAdapter;
import static com.antest1.gotobrowser.Helpers.KcUtils.getStringFromException;

public class K3dPatcher implements SensorEventListener {
    private SensorManager mSensorManager;
    private Sensor mGyroscope;

    private float gyroX = 0f;
    private float gyroY = 0f;

    private static boolean isPatcherEnabled = false;

    private long oldTime = 0;
    private volatile int rotation = ROTATION_0;

    public void setRotation(int rotation) {
        if (this.rotation != rotation) {
            this.rotation = rotation;
            gyroX = 0f;
            gyroY = 0f;
            lastEventTimestamp = 0L;
        }
    }

    @JavascriptInterface
    public float getX(){
        decayTiltAngle();
        float sign = Math.signum(gyroX);
        double num = Math.abs(gyroX) * 0.000002;
        double gotX = Math.sqrt(1.0 + num) - 1.0;
        return (float)gotX * sign ;
    }

    @JavascriptInterface
    public float getY(){
        float sign = Math.signum(gyroY);
        double num = Math.abs(gyroY) * 0.000002;
        double gotY = Math.sqrt(1.0 + num) - 1.0;
        return (float)gotY * sign ;
    }

    @JavascriptInterface
    public void notifyError(String newImageUrl){
        // No longer used
    }

    @JavascriptInterface
    public void notifyLoaded(String newImageUrl){
        // No longer used
    }

    private void decayTiltAngle() {
        // Slowly rebound the tile angle until it becomes centre
        long newTime = System.currentTimeMillis();
        if (oldTime != 0) {
            // The angle becomes 99.8% after every 10ms
            float decay = (float) Math.pow(0.998f, (newTime - oldTime));
            gyroX *= decay;
            gyroY *= decay;
        }
        oldTime = newTime;
    }

    public void prepare(Context context) {
        // Called on browser start and again before each page refresh
        SharedPreferences sharedPref = context.getSharedPreferences(
                context.getString(R.string.preference_key), Context.MODE_PRIVATE);

        // Kantai3D is disabled if using a legacy renderer
        isPatcherEnabled = sharedPref.getBoolean(PREF_MOD_KANTAI3D, false) &&
                !sharedPref.getBoolean(PREF_LEGACY_RENDERER, false);

        if (isPatcherEnabled && mSensorManager == null) {
            mSensorManager = (SensorManager)context.getSystemService(SENSOR_SERVICE);
            if (mSensorManager != null) {
                mGyroscope = mSensorManager.getDefaultSensor(TYPE_GYROSCOPE);
            }
        }
    }

    public void pause() {
        // Unregister regardless of the current state, as it may have been disabled since resume()
        if (mSensorManager != null) {
            mSensorManager.unregisterListener(this);
        }
        lastEventTimestamp = 0L;
    }

    public void resume() {
        if (isPatcherEnabled && mSensorManager != null) {
            mSensorManager.registerListener(this, mGyroscope, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    long lastEventTimestamp = 0L;

    public void onSensorChanged(SensorEvent sensorEvent) {
        if (lastEventTimestamp != 0 && sensorEvent.timestamp != lastEventTimestamp) {
            switch (rotation) {
                case ROTATION_90:
                    gyroX -= sensorEvent.values[0] * (sensorEvent.timestamp - lastEventTimestamp) / 1000;
                    gyroY -= sensorEvent.values[1] * (sensorEvent.timestamp - lastEventTimestamp) / 1000;
                    break;
                case ROTATION_180:
                    gyroX += sensorEvent.values[1] * (sensorEvent.timestamp - lastEventTimestamp) / 1000;
                    gyroY -= sensorEvent.values[0] * (sensorEvent.timestamp - lastEventTimestamp) / 1000;
                    break;
                case ROTATION_270:
                    gyroX += sensorEvent.values[0] * (sensorEvent.timestamp - lastEventTimestamp) / 1000;
                    gyroY += sensorEvent.values[1] * (sensorEvent.timestamp - lastEventTimestamp) / 1000;
                    break;
                case ROTATION_0:
                default:
                    gyroX -= sensorEvent.values[1] * (sensorEvent.timestamp - lastEventTimestamp) / 1000;
                    gyroY += sensorEvent.values[0] * (sensorEvent.timestamp - lastEventTimestamp) / 1000;
                    break;
            }
        }

        lastEventTimestamp = sensorEvent.timestamp;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private static final Pattern FENCE_BLOCK = Pattern.compile("(?m)^(`{3,})(regex|js)[ \\t]*\\n([\\s\\S]*?)\\n\\1[ \\t]*$");
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{(\\d+)\\}\\}");

    public static String applyMetadataPatches(String mainJs, String metadataMd) {
        String contents = mainJs;
        StringBuilder append = new StringBuilder();
        int patchCount = 0;

        String normalized = metadataMd.replace("\r\n", "\n").replace("\r", "\n");
        for (String section : normalized.split("(?im)^(?=## (?:patch:|append\\b))")) {
            boolean isPatch = section.regionMatches(true, 0, "## patch:", 0, 9);
            boolean isAppend = !isPatch && section.regionMatches(true, 0, "## append", 0, 9);
            if (!isPatch && !isAppend) continue;

            String pattern = null, replacement = null;
            Matcher block = FENCE_BLOCK.matcher(section);
            while (block.find()) {
                if (isAppend && "js".equals(block.group(2))) {
                    if (append.length() > 0) append.append('\n');
                    append.append(block.group(3));
                } else if ("regex".equals(block.group(2)) && pattern == null) {
                    pattern = block.group(3);
                } else if ("js".equals(block.group(2)) && replacement == null) {
                    replacement = block.group(3);
                }
            }
            if (!isPatch || pattern == null || replacement == null) continue;

            patchCount++;
            Matcher match;
            try {
                match = Pattern.compile(pattern).matcher(contents);
            } catch (PatternSyntaxException e) {
                return null;
            }
            if (!match.find()) return null;

            StringBuilder resolved = new StringBuilder(replacement.length());
            Matcher ph = PLACEHOLDER.matcher(replacement);
            int last = 0;
            while (ph.find()) {
                resolved.append(replacement, last, ph.start());
                int idx = Integer.parseInt(ph.group(1));
                if (idx <= match.groupCount() && match.group(idx) != null) {
                    resolved.append(match.group(idx));
                }
                last = ph.end();
            }
            resolved.append(replacement, last, replacement.length());
            contents = contents.substring(0, match.start()) + resolved + contents.substring(match.end());
        }

        if (patchCount == 0) return null;
        return append.length() > 0 ? contents + "\n" + append : contents;
    }

    public static String patchKantai3d(Context context, String main_js) {
        if (!isPatcherEnabled) {
            return main_js;
        }

        K3dMetadataApi downloader = getRetrofitAdapter(context, "https://cdn.jsdelivr.net/").create(K3dMetadataApi.class);
        try {
            Response<ResponseBody> response = downloader.getMetadata().execute();
            if (!response.isSuccessful() || response.body() == null) {
                Log.w("GOTO", "Kantai3D metadata2.md HTTP " + response.code());
                return main_js;
            }
            try (ResponseBody body = response.body()) {
                String patched = applyMetadataPatches(main_js, body.string());
                return patched != null ? patched : main_js;
            }
        } catch (IOException e) {
            Log.e("GOTO", getStringFromException(e));
            return main_js;
        }
    }
}
