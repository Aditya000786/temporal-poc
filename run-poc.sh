#!/bin/bash

echo "🚀 Starting Job Orchestration POC (Quartz + Temporal)"
echo "=================================================="

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first."
    exit 1
fi

echo "📋 Step 1: Starting infrastructure services..."
docker-compose up -d mysql temporal temporal-web

echo "⏳ Waiting for services to be ready..."
sleep 10

echo "📋 Step 2: Running database migrations..."
docker-compose up liquibase

echo "📋 Step 3: Services Status:"
echo "  🐬 MySQL:        http://localhost:3306"
echo "  🕒 Temporal:     http://localhost:7233" 
echo "  🌐 Temporal UI:  http://localhost:8088"

echo ""
echo "📋 Step 4: Starting Spring Boot Application..."
echo "💡 Run this command in a separate terminal:"
echo "   mvn spring-boot:run"
echo ""
echo "📋 Step 5: Once Spring Boot starts, test the APIs:"
echo ""
echo "🔄 QUARTZ APIs:"
echo "  📊 List jobs:     curl http://localhost:8080/api/quartz/jobs"
echo "  ▶️  Trigger job:   curl -X POST http://localhost:8080/api/quartz/trigger/simpleJob"
echo ""
echo "🌊 TEMPORAL APIs:"
echo "  🔧 Simple workflow:"
echo "     curl -X POST http://localhost:8080/api/temporal/simple-workflow \\"
echo "       -H 'Content-Type: application/json' \\"
echo "       -d '{\"input\": \"Hello Temporal\"}'"
echo ""
echo "  🛒 Order workflow:"
echo "     curl -X POST http://localhost:8080/api/temporal/order-workflow \\"
echo "       -H 'Content-Type: application/json' \\"
echo "       -d '{\"orderId\": \"ORD-001\", \"customerId\": \"CUST-123\", \"productId\": \"PROD-456\", \"quantity\": 2, \"amount\": 199.99}'"
echo ""
echo "🌐 WEB UIs:"
echo "  📊 Temporal Dashboard: http://localhost:8088"
echo ""
echo "✅ Infrastructure is ready! Start your Spring Boot app to begin testing."
echo "📖 See JOB-ORCHESTRATION-README.md for detailed documentation."