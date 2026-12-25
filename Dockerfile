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

# Build APK (release)
RUN ./gradlew clean assembleRelease

# Stage 2: Runtime environment
FROM eclipse-temurin:17-jdk-jammy

# Install Android platform tools for ADB
RUN apt-get update && apt-get install -y \
    android-tools-adb \
    android-tools-fastboot \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy built APK from builder stage
COPY --from=builder /app/app/build/outputs/apk/release/app-release.apk /app/github-automation.apk

# Copy source for reference
COPY --from=builder /app /app/source

# Expose port for ADB daemon
EXPOSE 5037

# Default command - display APK location
CMD ["sh", "-c", "echo 'GitHub Automation Android APK ready at: /app/github-automation.apk' && tail -f /dev/null"]
