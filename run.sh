#!/bin/sh
# Compiles and starts BankDesk on macOS / Linux.
set -e
mkdir -p out
javac --release 17 -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")
java --enable-native-access=ALL-UNNAMED -cp "out:lib/*" bankdesk.Main
