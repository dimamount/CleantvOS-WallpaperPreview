package io.github.dimamount.wallpaper;

final class VideoResume {
    private VideoResume() {}

    static long clamp(int position, int duration) {
        return Math.max(0, duration > 0 ? Math.min(position, duration - 1) : position);
    }
}
