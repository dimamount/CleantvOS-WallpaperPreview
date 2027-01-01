#!/bin/sh
set -eu
cd "$(dirname "$0")"
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
javac --release 8 -classpath "${ANDROID_HOME:?Set ANDROID_HOME}/platforms/android-34/android.jar" -d "$classes" src/io/github/dimamount/wallpaper/*.java VideoResumeTest.java
java -ea -cp "$classes" io.github.dimamount.wallpaper.VideoResumeTest
