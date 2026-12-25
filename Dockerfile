# Multi-stage build for GitHub Automation Android App

# Stage 1: Build environment
FROM eclipse-temurin:17-jdk-jammy AS builder

# Install Android SDK tools
RUN apt-get update && apt-get install -y \
    wget \
    unzip \
    git \
    && rm -rf /var/lib/apt/lists/*

# Set Android SDK home
ENV ANDROID_SDK_ROOT=/opt/android-sdk
ENV PATH=$PATH:$ANDROID_SDK_ROOT/cmdline-tools/latest/bin:$ANDROID_SDK_ROOT/platform-tools

# Download & install Android SDK
RUN mkdir -p $ANDROID_SDK_ROOT && \
    wget -q https://dl.google.com/android/repository/commandlinetools-linux-10406996_latest.zip -O /tmp/cmdline-tools.zip && \
    unzip -q /tmp/cmdline-tools.zip -d $ANDROID_SDK_ROOT && \
    mv $ANDROID_SDK_ROOT/cmdline-tools $ANDROID_SDK_ROOT/cmdline-tools-latest && \
    mkdir -p $ANDROID_SDK_ROOT/cmdline-tools/latest && \
    mv $ANDROID_SDK_ROOT/cmdline-tools-latest/* $ANDROID_SDK_ROOT/cmdline-tools/latest/ && \
    rm /tmp/cmdline-tools.zip

# Accept Android SDK licenses
RUN yes | sdkmanager --licenses

# Install required Android SDKs & tools
RUN sdkmanager --install \
    "platforms;android-34" \
    "build-tools;34.0.0" \
    "platform-tools"

# Copy application code
WORKDIR /app
COPY . .

# Set Gradle permissions
RUN chmod +x gradlew

# Build APK (debug)
RUN ./gradlew clean assembleDebug

# Export stage used by Docker Compose to copy the APK to the host.
FROM eclipse-temurin:17-jdk-jammy AS apk-exporter

WORKDIR /app

COPY --from=builder /app/app/build/outputs/apk/debug/app-debug.apk /app/comet-alert-debug.apk

CMD ["cp", "/app/comet-alert-debug.apk", "/output/comet-alert-debug.apk"]
