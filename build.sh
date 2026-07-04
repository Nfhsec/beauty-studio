#!/bin/bash
# Simple build script for BeautyGlow
# Usage: ./build.sh

set -e

SRC_DIR="src/main/java"
BUILD_DIR="build"
PACKAGE_BASE="com/beautyglow"

echo "=== BeautyGlow Build Script ==="

# Clean build directory
rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR"

# Find all java files and compile
echo "Compiling..."
find "$SRC_DIR" -name "*.java" > sources.txt

javac -d "$BUILD_DIR" @sources.txt

echo "Compilation successful!"
echo ""
echo "To run the application:"
echo "  java -cp build com.beautyglow.Main"
