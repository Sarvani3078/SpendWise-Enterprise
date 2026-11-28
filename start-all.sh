#!/usr/bin/env bash
# Builds everything and starts all six services in the right order (Mac / Linux / Git Bash).
set -e
mvn clean package -DskipTests
mkdir -p logs
start() {
  nohup java -jar "$1/target/$1-1.0.0.jar" > "logs/$1.log" 2>&1 &
  echo "Started $1 (log: logs/$1.log)"
  sleep "$2"
}
start eureka-server 20
start auth-service 10
start category-service 10
start expense-service 10
start report-service 10
start api-gateway 10
echo
echo "Done. Open http://localhost:8080   (Eureka dashboard: http://localhost:8761)"
