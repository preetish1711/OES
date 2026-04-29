#!/bin/bash
echo "Compiling the Project..."
mkdir -p build
javac -cp "lib/*" -d build src/com/oes/*.java src/com/oes/db/*.java src/com/oes/models/*.java src/com/oes/ui/admin/*.java src/com/oes/ui/auth/*.java src/com/oes/ui/student/*.java src/com/oes/utils/*.java

if [ $? -eq 0 ]; then
    echo "Compilation Successful. Run ./run.sh to start application."
else
    echo "Compilation Failed."
fi
