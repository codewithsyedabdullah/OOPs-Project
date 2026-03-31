$JDK_PATH="C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot\bin\javac.exe"
$JAR_FILE="mysql-connector-j-9.6.0.jar"

Write-Host "--- 🚗 Car Rental System: Automated Setup ---" -ForegroundColor Cyan

# 1. Compile
Write-Host "Step 1: Compiling source files..."
if (!(Test-Path bin)) { New-Item -ItemType Directory -Path bin }
& $JDK_PATH -d bin -cp $JAR_FILE src/com/carrental/Main.java src/com/carrental/dao/*.java src/com/carrental/model/*.java src/com/carrental/service/*.java src/com/carrental/util/*.java

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Compilation failed. Check the errors above." -ForegroundColor Red
    exit
}

# 2. Run
Write-Host "Step 2: Starting Application... 🚀" -ForegroundColor Green
java -cp "bin;$JAR_FILE" com.carrental.Main
