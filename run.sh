#!/bin/bash
cd "$(dirname "$0")"
mkdir -p out
javac -d out src/main/java/com/neonshooter/*.java
java -cp out com.neonshooter.Game
