#!/bin/bash
echo "Starting OES Web Portal..."
cd OES_Web || exit 1
npm install
node server.js
