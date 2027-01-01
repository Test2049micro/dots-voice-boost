#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}}
tools="$sdk/build-tools/34.0.0"
jar="$sdk/platforms/android-34/android.jar"
out=$(mktemp -d "$PWD/build.XXXXXX")
mkdir "$out/classes"
javac -encoding UTF-8 --release 17 -parameters -cp "$jar" -d "$out/classes" src/*.java
javac -cp "$out/classes" -d "$out" Test.java
java -cp "$out:$out/classes" io.github.test2049micro.dotsboost.Test
"$tools/d8" --min-api 31 --lib "$jar" --output "$out" "$out"/classes/io/github/test2049micro/dotsboost/*.class
"$tools/aapt2" link -I "$jar" --manifest AndroidManifest.xml -A assets -o "$out/raw.apk"
(cd "$out"; zip -q raw.apk classes.dex)
"$tools/zipalign" -f 4 "$out/raw.apk" "$out/unsigned.apk"
echo "$out/unsigned.apk"
