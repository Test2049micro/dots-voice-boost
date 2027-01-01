# Dots Voice Boost · Dots 外放增强

A small Android utility for quiet ChatGPT voice conversations on the built-in speaker. Chinese interface. No root, microphone or internet permission. Requires a one-time ADB grant of the broad Android DUMP diagnostic permission.

[Download beta APK](https://github.com/Test2049micro/dots-voice-boost/releases/tag/v1.0.0-beta.1) · [Source license](LICENSE) · [Acknowledgments](assets/NOTICE.txt)

当 ChatGPT 语音已经开到最大，手机外放仍然偏轻时，可以为当前语音会话单独增加响度。应用保留原有音频通道，不改系统音量。

## 使用方法

1. 使用 Android 12 或更高版本，从发布页下载 APK。安装前核对 SHA-256 和签名。不要与其他增强软件同时开启。
2. 使用自己信任的电脑连接 ADB。DUMP 能读取范围较广的系统诊断信息。了解并接受这一权限后，再对本应用授权。

```sh
adb shell pm grant io.github.test2049micro.dotsboost android.permission.DUMP
```

3. 打开「Dots 外放增强」，先降低手机音量，再点「启动增强」。在 ChatGPT 中使用扬声器进行语音对话。默认目标为 +4.5 dB，每次调节 0.5 dB，范围为 +0.5 到 +9 dB。如有失真或不适，请停止或降低增益。
4. 点「停止增强」可随时退出。手机重启后需手动启动。可以卸载，或停止后通过以下命令撤销授权。

```sh
adb shell pm revoke io.github.test2049micro.dotsboost android.permission.DUMP
```

## Scope and limits

The service reads Android's audio status locally and attaches a LoudnessEnhancer to a single matching ChatGPT speech session. It checks communication mode, the built-in speaker, player UID, playback state and mute state. A route change can take time to detect. Stop boosting before connecting headphones. No audio is recorded. The app cannot distinguish Dots from other matching ChatGPT voice sessions.

The effect was observed on a Pixel 8 Pro running Android 17 with a development build. The public beta uses a separate package and signing certificate. It passed 13 filter checks and APK verification. The exact release APK has not been device-tested. Audio report formats vary by device. Target gain is not a measured increase in sound pressure.

## 构建与验证

JDK 21 targeting Java 17, Android SDK Platform 34, Build Tools 34.0.0, Bash and zip. Set ANDROID_HOME to your SDK directory. Run the following to test and build an unsigned APK. Sign local builds with your own Android signing key.

```sh
bash build.sh
```

Release signing certificate SHA-256

```text
3813c95d2b6f79fa3e97cb96c788444326e64d51b7c1c577be9d28cac8a67df4
```

## Credits

Adapted from [Something Voice Boost v1.2](https://github.com/Rdeliman/something-voice-boost/tree/v1.2) under the MIT license. Thanks to the Something contributors. This independent edition adds ChatGPT-specific filtering, speaker checks and Chinese controls. Developed with AI assistance. No affiliation with or endorsement by OpenAI or the upstream project.
