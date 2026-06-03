#!/bin/bash
echo "Compiling MotorPH Employee App..."
mkdir -p bin
javac -d bin src/*.java
if [ $? -eq 0 ]; then
    echo "Compilation successful!"
else
    echo "Compilation failed. Please check errors above."
    exit 1
fi
