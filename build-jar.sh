#!/usr/bin/env bash
set -euo pipefail
echo "Checking Java 21 & Maven..."
java -version
mvn -version
mvn clean package
echo "Built: target/TuronCraftNewYear-1.0.0.jar"
