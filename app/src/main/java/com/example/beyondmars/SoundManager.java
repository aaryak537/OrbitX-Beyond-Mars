package com.example.beyondmars;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

/** Short UI/gameplay sound effects respecting the player's sound setting. */
public final class SoundManager {

    private static SoundPool soundPool;
    private static int clickSoundId;
    private static boolean loaded;

    private SoundManager() { }

    private static synchronized void prepare(Context context) {
        if (soundPool != null) return;
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(attributes)
                .build();
        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            if (sampleId == clickSoundId && status == 0) loaded = true;
        });
        clickSoundId = soundPool.load(context.getApplicationContext(), R.raw.success_click, 1);
    }

    public static void playClick(Context context) {
        if (!context.getSharedPreferences(SettingsActivity.PREF_NAME, Context.MODE_PRIVATE)
                .getBoolean("sound", true)) return;
        prepare(context);
        if (soundPool != null && loaded) {
            soundPool.play(clickSoundId, 0.65f, 0.65f, 1, 0, 1f);
        }
    }

    public static synchronized void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
            clickSoundId = 0;
            loaded = false;
        }
    }
}
