package com.example.beyondmars;

import android.content.Context;
import android.media.MediaPlayer;

/**
 * Safe music controller. A background music asset is not currently bundled,
 * so start() intentionally does nothing instead of dereferencing a null player.
 * This keeps the Settings toggle safe until a dedicated music track is added.
 */
public final class MusicManager {

    private static MediaPlayer player;

    private MusicManager() { }

    public static void start(Context context) {
        // No background_music resource is bundled in the current hackathon build.
        // Never call player.setLooping() while player is null.
    }

    public static void stop() {
        if (player != null) {
            try {
                player.stop();
            } catch (IllegalStateException ignored) { }
            player.release();
            player = null;
        }
    }
}
