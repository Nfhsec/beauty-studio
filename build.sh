#!/bin/bash
# Simple build script for BeautyGlow
# Usage: ./build.sh

set -e

SRC_DIR="src/main/java"
RES_DIR="src/main/resources"
BUILD_DIR="build"
PACKAGE_BASE="com/beautyglow"

echo "=== BeautyGlow Build Script ==="

# Clean build directory
rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR"

# Copy resources to build directory
if [ -d "$RES_DIR" ]; then
    echo "Copying resources..."
    cp -r "$RES_DIR" "$BUILD_DIR/"
fi

# Find all java files and compile
echo "Compiling..."
find "$SRC_DIR" -name "*.java" > sources.txt

javac -d "$BUILD_DIR" @sources.txt

echo "Compilation successful!"
echo ""
echo "To run the application (in-memory mode):"
echo "  java -cp build com.beautyglow.Main"
echo ""
echo "To run with MySQL database:"
echo "  1. Set AppConfig.USE_DATABASE = true"
echo "  2. Download mysql-connector-j.jar"
echo "  3. java -cp \"build:/mysql-connector-j.jar\" com.beautyglow.Main"
