#!/bin/bash
echo "============================================"
echo " Online Examination System - Cloud Mode"
echo "============================================"
echo ""

# Set your MongoDB Atlas URI here (replace with your actual Atlas connection string)
export MONGODB_URI="mongodb://admin:admin_password_123@16.170.224.69:27017/?authSource=admin"

echo "Connecting to MongoDB Atlas..."
echo ""
java -cp "lib/*:build" -Dmongodb.uri="$MONGODB_URI" com.oes.Main
