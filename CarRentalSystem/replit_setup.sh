#!/bin/bash

# Define database details
DB_NAME="car_rental_system"
DB_USER="root"
MYSQL_DATA_DIR="$HOME/.mysql_data"
MYSQL_UNIX_PORT="$HOME/.mysql_data/mysql.sock"

# 1. Initialize MariaDB data directory if it doesn't exist
if [ ! -d "$MYSQL_DATA_DIR" ]; then
    echo "Initializing MariaDB data directory..."
    mkdir -p "$MYSQL_DATA_DIR"
    mysql_install_db --datadir="$MYSQL_DATA_DIR" --user=$(whoami)
fi

# 2. Start MariaDB server if not running
if ! pgrep -x "mariadbd" > /dev/null; then
    echo "Starting MariaDB server..."
    mariadbd --datadir="$MYSQL_DATA_DIR" --socket="$MYSQL_UNIX_PORT" --bind-address=127.0.0.1 &
    # Wait for the server to start
    for i in {1..30}; do
        if [ -S "$MYSQL_UNIX_PORT" ]; then
            break
        fi
        sleep 1
    done
fi

# 3. Create Database & Tables (Silently if they already exist)
echo "Setting up database '$DB_NAME'..."
mysql --socket="$MYSQL_UNIX_PORT" -u "$DB_USER" -e "CREATE DATABASE IF NOT EXISTS $DB_NAME;"
mysql --socket="$MYSQL_UNIX_PORT" -u "$DB_USER" "$DB_NAME" < sql/schema.sql

# 4. Compile Java Application
echo "Compiling Java application..."
mkdir -p bin
# Find all .java files and compile them
find src -name "*.java" > sources.txt
javac -d bin -cp ".:mysql-connector-j-9.6.0.jar" @sources.txt
rm sources.txt

echo "--------------------------------------------------------"
echo "✅ Car Rental System is PRE-COMPILED and READY!"
echo "--------------------------------------------------------"
