@echo off
echo Compiling...
if exist build rmdir /s /q build
mkdir build
dir /s /b src\*.java > sources.txt
javac -d build @sources.txt
if errorlevel 1 goto :error

echo Packaging jar...
(
echo Main-Class: com.foodapp.Main
echo Class-Path: lib/mysql-connector-j.jar
) > manifest.txt

cd build
jar cfm ..\FoodExpress.jar ..\manifest.txt .
cd ..
del sources.txt manifest.txt
echo Done! Run with: run.bat
goto :eof

:error
echo Build failed. Check the errors above.
pause
