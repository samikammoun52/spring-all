#!/bin/bash

echo "========================================"
echo " Démarrage des Microservices"
echo "========================================"
echo

# Fonction pour démarrer un service en arrière-plan
start_service() {
    local name=$1
    local dir=$2
    echo "Démarrage de $name..."
    cd "$dir" && mvn spring-boot:run &
    cd - > /dev/null
}

# Démarrer Eureka Server en premier
echo "[1/5] Démarrage de Eureka Server..."
start_service "Eureka Server" "./eureka-server"
echo "Attente de 30 secondes pour le démarrage d'Eureka..."
sleep 30

echo
echo "[2/5] Démarrage de API Gateway..."
start_service "API Gateway" "./api-gateway"
sleep 10

echo
echo "[3/5] Démarrage de Centre Formation..."
start_service "Centre Formation" "./centre-formation"
sleep 5

echo
echo "[4/5] Démarrage de Payment Service..."
start_service "Payment Service" "./payment-service"
sleep 5

echo
echo "[5/5] Démarrage de Notification Service..."
start_service "Notification Service" "./notification-service"

echo
echo "========================================"
echo " Tous les services sont en cours de démarrage"
echo "========================================"
echo
echo "URLs:"
echo "  - Eureka Dashboard: http://localhost:8761"
echo "  - API Gateway:      http://localhost:8090"
echo "  - Centre Formation: http://localhost:8081"
echo "  - Payment Service:  http://localhost:8084"
echo "  - Notification:     http://localhost:8082"
echo
echo "Pour démarrer le frontend:"
echo "  cd frontend && npm start"
echo

wait
