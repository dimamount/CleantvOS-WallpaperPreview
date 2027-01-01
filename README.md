# CleantvOS Wallpaper Preview

A small Android view for previewing a local video wallpaper over a still poster.
It loops silently, reveals the video on the first rendered frame and releases
the decoder when the preview stops. Switching between synchronized color
variants preserves the playhead where the device supports seeking.

This is a standalone adaptation of the wallpaper editor preview in
[CleantvOS](https://github.com/dimamount/CleantvOS). The launcher uses its own
integrated version. This repository contains the preview component only.
No media, network access or third-party libraries are required beyond a
local clip you supply.

## Try it in an Android activity

Use Android API 26 or newer with hardware acceleration enabled. Copy the
`io` directory under `src` to `app/src/main/java/`. Place a playable H.264
MP4 in your app's files directory as `day.mp4`. In an Activity with a
FrameLayout named `poster`, add the preview above its still image.

```java
import io.github.dimamount.wallpaper.WallpaperPreview;
import java.io.File;

// Activity field
private WallpaperPreview preview;

// In onCreate after setContentView
preview = new WallpaperPreview(this, new File(getFilesDir(), "day.mp4"));
poster.addView(preview, -1, -1);
```

Call these methods on the UI thread. If an editor panel hides the preview
while the activity remains visible, also deactivate it when the panel closes.

```java
@Override protected void onStart() {
    super.onStart();
    preview.setActive(true);
}

@Override protected void onStop() {
    preview.setActive(false);
    super.onStop();
}
```

For another encode of the same timeline, call
`preview.setVariant(new File(getFilesDir(), "night.mp4"))`.
Match the view to the clip aspect ratio to avoid stretching.
A missing or unsupported clip leaves the poster visible. After replacing
a missing file, call `setActive(true)` to retry. Position lives in the view
and is lost when the view is recreated.

## Verify

With JDK 17 or 21 and Android SDK Platform 34 installed, set `ANDROID_HOME`
and run `sh check.sh`. This compiles both source files and checks five seek
boundaries on the JVM. For a device check, use two clips with matching
burned-in timestamps. Switch variants halfway through, background the
activity and return. Check that the timestamp resumes near the previous
position, audio stays silent and a missing variant reveals the poster.

Report playback issues with the Android version, video format and steps to
reproduce. Keep device identifiers and private clips out of reports.

[MIT license](LICENSE)
