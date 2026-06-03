@echo off
echo Compiling MotorPH Employee App...
if not exist bin mkdir bin
javac -d bin src\*.java
if %ERRORLEVEL% == 0 (
    echo Compilation successful!
) else (
    echo Compilation failed. Please check errors above.
)
pause
