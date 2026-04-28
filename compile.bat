@echo off
echo Compiling the Project...
if not exist build mkdir build
javac -cp "lib/*" -d build src/com/oes/*.java src/com/oes/db/*.java src/com/oes/models/*.java src/com/oes/ui/admin/*.java src/com/oes/ui/auth/*.java src/com/oes/ui/student/*.java src/com/oes/utils/*.java
if %ERRORLEVEL% equ 0 (
    echo Compilation Successful. Run run.bat to start application.
) else (
    echo Compilation Failed.
)
pause
