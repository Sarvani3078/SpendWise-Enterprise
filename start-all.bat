@echo off
REM Builds everything and starts all six services in the right order (Windows).
call mvn clean package -DskipTests
if errorlevel 1 exit /b 1
if not exist logs mkdir logs
start "eureka-server"    /min cmd /c "java -jar eureka-server\target\eureka-server-1.0.0.jar"
timeout /t 20 /nobreak >nul
start "auth-service"     /min cmd /c "java -jar auth-service\target\auth-service-1.0.0.jar"
timeout /t 10 /nobreak >nul
start "category-service" /min cmd /c "java -jar category-service\target\category-service-1.0.0.jar"
timeout /t 10 /nobreak >nul
start "expense-service"  /min cmd /c "java -jar expense-service\target\expense-service-1.0.0.jar"
timeout /t 10 /nobreak >nul
start "report-service"   /min cmd /c "java -jar report-service\target\report-service-1.0.0.jar"
timeout /t 10 /nobreak >nul
start "api-gateway"      /min cmd /c "java -jar api-gateway\target\api-gateway-1.0.0.jar"
echo.
echo Done. Open http://localhost:8080   (Eureka dashboard: http://localhost:8761)
echo To stop everything, run stop-all.bat
