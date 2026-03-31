#!/bin/bash
# 1. Start MySQL
sudo /etc/init.d/mysql start

# 2. Setup the Database
mysql -u root -e "CREATE DATABASE IF NOT EXISTS car_rental_system;"
mysql -u root car_rental_system < sql/schema.sql

# 3. Clean and Compile
mkdir -p bin
javac -d bin src/com/carrental/**/*.java src/com/carrental/*.java

echo "--------------------------------------------------------"
echo "✅ Car Rental System is PRE-COMPILED and READY to run!"
echo "👉 TYPE 'java -cp \"bin;mysql-connector-j-9.6.0.jar\" com.carrental.Main' to start."
echo "--------------------------------------------------------"
