@echo off
echo ========================================
echo  Demarrage des Microservices
echo ========================================
echo.

echo [1/5] Demarrage de Eureka Server...
start "Eureka Server" cmd /c "cd /d %~dp0eureka-server && mvn spring-boot:run"
echo Attente de 30 secondes pour le demarrage d'Eureka...
timeout /t 30 /nobreak

echo.
echo [2/5] Demarrage de API Gateway...
start "API Gateway" cmd /c "cd /d %~dp0api-gateway && mvn spring-boot:run"
timeout /t 10 /nobreak

echo.
echo [3/5] Demarrage de Centre Formation...
start "Centre Formation" cmd /c "cd /d %~dp0centre-formation && mvn spring-boot:run"
timeout /t 5 /nobreak

echo.
echo [4/5] Demarrage de Payment Service...
start "Payment Service" cmd /c "cd /d %~dp0payment-service && mvn spring-boot:run"
timeout /t 5 /nobreak

echo.
echo [5/5] Demarrage de Notification Service...
start "Notification Service" cmd /c "cd /d %~dp0notification-service && mvn spring-boot:run"

echo.
echo ========================================
echo  Tous les services sont en cours de demarrage
echo ========================================
echo.
echo URLs:
echo   - Eureka Dashboard: http://localhost:8761
echo   - API Gateway:      http://localhost:8090
echo   - Centre Formation: http://localhost:8081
echo   - Payment Service:  http://localhost:8084
echo   - Notification:     http://localhost:8082
echo.
echo Pour demarrer le frontend:
echo   cd frontend ^&^& npm start
echo.
pause
