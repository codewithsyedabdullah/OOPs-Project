@echo off
set JAR_NAME=mysql-connector-j-9.6.0.jar
echo [1/3] Cleaning old build...
if exist bin (rmdir /s /q bin)
mkdir bin

echo [2/3] Compiling all source files...
javac -d bin src/com/carrental/model/*.java src/com/carrental/dao/*.java src/com/carrental/service/*.java src/com/carrental/util/*.java src/com/carrental/*.java
if %errorlevel% neq 0 (
    echo Compilation failed! Please check errors above.
    pause
    exit /b %errorlevel%
)

echo [3/3] Running Car Rental System...
java -cp "bin;%JAR_NAME%" com.carrental.Main
pause
