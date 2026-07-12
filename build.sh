#!/bin/bash
# Recompiles the project from source and rebuilds FoodExpress.jar
# Use this if you modify any .java file in src/
set -e
echo "Compiling..."
rm -rf build
mkdir build
find src -name "*.java" > sources.txt
javac -d build @sources.txt
echo "Packaging jar..."
cat > manifest.txt << 'EOF'
Main-Class: com.foodapp.Main
Class-Path: lib/mysql-connector-j.jar
EOF
cd build
jar cfm ../FoodExpress.jar ../manifest.txt .
cd ..
rm -f sources.txt manifest.txt
echo "Done! Run with: java -jar FoodExpress.jar   (or ./run.sh)"
