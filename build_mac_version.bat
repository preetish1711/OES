@echo off
echo ==========================================
echo  Building Mac / Universal Java Version
echo ==========================================

:: Compile the code
echo [1/3] Compiling Java code...
if not exist build mkdir build
javac -cp "lib/*" -d build src/com/oes/*.java src/com/oes/db/*.java src/com/oes/models/*.java src/com/oes/ui/admin/*.java src/com/oes/ui/auth/*.java src/com/oes/ui/student/*.java src/com/oes/utils/*.java

:: Create the initial app jar
echo [2/3] Creating Universal JAR file...
jar cfe OES_App.jar com.oes.Main -C build .

:: Create a Fat Jar (combining all dependencies into one file)
echo [3/3] Packing dependencies for Mac...
if exist temp_fat rmdir /s /q temp_fat
mkdir temp_fat
cd temp_fat

:: Extract dependencies
jar xf ..\lib\mongo-java-driver-3.12.14.jar
jar xf ..\lib\flatlaf-3.4.jar
jar xf ..\OES_App.jar

:: Remove duplicate signatures that prevent running
if exist META-INF\MANIFEST.MF del META-INF\MANIFEST.MF
if exist META-INF\*.SF del META-INF\*.SF
if exist META-INF\*.DSA del META-INF\*.DSA
if exist META-INF\*.RSA del META-INF\*.RSA

:: Create new manifest
echo Main-Class: com.oes.Main > manifest.txt

:: Build the final Fat Jar
jar cvfm ..\OnlineExamSystem_Mac.jar manifest.txt * > nul

cd ..
rmdir /s /q temp_fat

echo.
echo SUCCESS! Your Mac-compatible file is ready!
echo Send the "OnlineExamSystem_Mac.jar" file to your friend.
pause
