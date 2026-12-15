#!/bin/bash

# Precision Time Widget - Build Script

echo "🔨 Building Precision Time Widget..."

# Check if gradlew exists
if [ ! -f "gradlew" ]; then
    echo "⚠️  gradlew not found. Creating wrapper..."
    gradle wrapper
fi

# Make gradlew executable
chmod +x gradlew

# Clean and build
echo "🧹 Cleaning..."
./gradlew clean

echo "📦 Building debug APK..."
./gradlew assembleDebug

if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
    echo ""
    echo "📱 APK location:"
    echo "   app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    echo "📋 To install:"
    echo "   adb install app/build/outputs/apk/debug/app-debug.apk"
else
    echo "❌ Build failed!"
    exit 1
fi
