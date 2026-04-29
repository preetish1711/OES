@echo off
echo ==========================================
echo  Building OES Desktop Application Installer
echo ==========================================

echo [1/3] Compiling Java code...
if not exist build mkdir build
javac -cp "lib/*" -d build src/com/oes/*.java src/com/oes/db/*.java src/com/oes/models/*.java src/com/oes/ui/admin/*.java src/com/oes/ui/auth/*.java src/com/oes/ui/student/*.java src/com/oes/utils/*.java

echo [2/3] Creating JAR file...
if not exist app_jars mkdir app_jars
:: Copy dependencies so jpackage can bundle them
copy lib\*.jar app_jars\ > nul
echo Main-Class: com.oes.Main > manifest.txt
jar cvfm app_jars\OES_App.jar manifest.txt -C build . > nul
del manifest.txt

echo [3/3] Creating Windows Executable (This may take a minute)...
if exist installers\OnlineExamSystem rmdir /s /q installers\OnlineExamSystem
if not exist installers mkdir installers
:: The --java-options hardcodes the cloud database connection so students don't need run_cloud.bat
jpackage --type app-image --input app_jars --dest installers --name "OnlineExamSystem" --main-jar OES_App.jar --main-class com.oes.Main --java-options "-Dmongodb.uri=mongodb://admin:admin_password_123@16.170.224.69:27017/?authSource=admin"

echo.
echo SUCCESS! Your downloadable application is ready.
echo You can zip the "installers\OnlineExamSystem" folder and send it to students!
pause
