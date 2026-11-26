package com.x.aim;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;

public class OverlayService extends Service {

    private WindowManager windowManager;
    private Button overlayButton;
    private boolean aimEnabled = false;
    private Handler handler = new Handler(Looper.getMainLooper());

    // Simple center-based strong lock simulation for demo
    // (Full color detection needs OpenCV + MediaProjection - heavy for C11)
    private final Runnable aimRunnable = new Runnable() {
        @Override
        public void run() {
            if (aimEnabled && AimService.instance != null) {
                // This is a placeholder strong-lock call.
                // Real red detection requires MediaProjection + OpenCV.
                // For now it prepares the injection path.
            }
            if (aimEnabled) {
                handler.postDelayed(this, 50); // strong lock speed
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        startForegroundNotification();
        showOverlayButton();
    }

    private void startForegroundNotification() {
        String channelId = "xaim_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "X Aim", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("X Aim Running")
                .setContentText("Tap floating button to toggle")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();
        startForeground(1, notification);
    }

    private void showOverlayButton() {
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        overlayButton = new Button(this);
        overlayButton.setText("OFF");
        overlayButton.setTextColor(Color.WHITE);
        overlayButton.setBackgroundColor(Color.parseColor("#CC000000"));
        overlayButton.setPadding(30, 20, 30, 20);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                        WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 30;
        params.y = 200;

        overlayButton.setOnClickListener(v -> {
            aimEnabled = !aimEnabled;
            overlayButton.setText(aimEnabled ? "ON" : "OFF");
            overlayButton.setBackgroundColor(aimEnabled ?
                    Color.parseColor("#CC00C853") : Color.parseColor("#CC000000"));

            if (aimEnabled) {
                if (AimService.instance == null) {
                    Toast.makeText(this, "Enable Accessibility Service first!", Toast.LENGTH_LONG).show();
                    aimEnabled = false;
                    overlayButton.setText("OFF");
                    return;
                }
                handler.post(aimRunnable);
                Toast.makeText(this, "Aim ON - Strong Lock", Toast.LENGTH_SHORT).show();
            } else {
                handler.removeCallbacks(aimRunnable);
                Toast.makeText(this, "Aim OFF", Toast.LENGTH_SHORT).show();
            }
        });

        windowManager.addView(overlayButton, params);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(aimRunnable);
        if (overlayButton != null && windowManager != null) {
            windowManager.removeView(overlayButton);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
