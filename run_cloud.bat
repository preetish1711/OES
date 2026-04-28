@echo off
echo ============================================
echo  Online Examination System - Cloud Mode
echo ============================================
echo.

:: Set your MongoDB Atlas URI here (replace with your actual Atlas connection string)
set MONGODB_URI=mongodb+srv://oes_admin:YOUR_PASSWORD@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority

echo Connecting to MongoDB Atlas...
echo.
java -cp "lib/*;build" -Dmongodb.uri="%MONGODB_URI%" com.oes.Main
pause
