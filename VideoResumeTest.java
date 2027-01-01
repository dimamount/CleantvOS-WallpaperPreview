package io.github.dimamount.wallpaper;

public class VideoResumeTest {
    public static void main(String[] args) {
        assert VideoResume.clamp(15892, 24000) == 15892;
        assert VideoResume.clamp(24000, 24000) == 23999;
        assert VideoResume.clamp(-1, 24000) == 0;
        assert VideoResume.clamp(821, -1) == 821;
        assert VideoResume.clamp(200, 1) == 0;
    }
}
