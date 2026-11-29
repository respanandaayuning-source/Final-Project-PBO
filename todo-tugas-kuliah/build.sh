#!/bin/bash
# Aplikasi memakai JavaFX, jadi build lewat Maven.
set -e
mvn -q package
echo "Jalankan: mvn javafx:run"
