package io.github.dimamount.wallpaper;

import android.content.Context;
import java.io.File;
import java.util.Objects;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.view.Surface;
import android.view.TextureView;

/** Keep the poster visible until the first frame arrives. */
public final class WallpaperPreview extends TextureView implements TextureView.SurfaceTextureListener {
    private boolean active;
    private MediaPlayer player;

    private File movie;
    private int resumeMs;

    public WallpaperPreview(Context context, File movie) {
        super(context);
        this.movie = Objects.requireNonNull(movie);
        setOpaque(false);
        setAlpha(0f);
        setSurfaceTextureListener(this);
    }

    /** Switch between time-aligned variants of the same loop. */
    public void setVariant(File next) {
        if (movie.equals(Objects.requireNonNull(next))) return;
        movie = next;
        releasePlayer();
        if (active && isAvailable()) startPreview(getSurfaceTexture());
    }

    public void setActive(boolean enabled) {
        active = enabled;
        if (!enabled) releasePlayer();
        else if (isAvailable()) startPreview(getSurfaceTexture());
    }

    private void startPreview(SurfaceTexture texture) {
        if (!active || player != null || texture == null) return;
        MediaPlayer mp = new MediaPlayer();
        player = mp;
        Surface surface = new Surface(texture);
        try {
            mp.setDataSource(movie.getAbsolutePath());
            mp.setLooping(true);
            mp.setVolume(0f, 0f);
            mp.setSurface(surface);
            mp.setOnPreparedListener(m -> {
                if (m != player) return;
                if (resumeMs <= 0) m.start();
                else {
                    m.setOnSeekCompleteListener(p -> { if (p == player) p.start(); });
                    m.seekTo(VideoResume.clamp(resumeMs, m.getDuration()), MediaPlayer.SEEK_CLOSEST);
                }
            });
            mp.setOnInfoListener((m, what, extra) -> {
                if (m == player && what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) setAlpha(1f);
                return false;
            });
            mp.setOnErrorListener((m, what, extra) -> {
                if (player == m) releasePlayer();
                return true;
            });
            mp.prepareAsync();
        } catch (java.io.IOException | RuntimeException e) {
            releasePlayer();
        } finally {
            surface.release();
        }
    }

    private void releasePlayer() {
        if (player != null) {
            try { if (player.isPlaying()) resumeMs = player.getCurrentPosition(); }
            catch (IllegalStateException ignored) { /* Decoder was released during setup. */ }
            player.release();
        }
        player = null;
        setAlpha(0f);
    }

    @Override public void onSurfaceTextureAvailable(SurfaceTexture s, int w, int h) { startPreview(s); }
    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture s) { releasePlayer(); return true; }
    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture s, int w, int h) {}
    @Override public void onSurfaceTextureUpdated(SurfaceTexture s) {}
}
