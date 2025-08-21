#!/bin/bash

# Script to run Liquibase migrations
echo "🔄 Running database migrations..."

if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first."
    exit 1
fi

# Ensure MySQL is running
if ! docker-compose ps mysql | grep -q "Up"; then
    echo "🚀 Starting MySQL..."
    docker-compose up -d mysql
    echo "⏳ Waiting for MySQL to be ready..."
    sleep 10
fi

# Run migrations
docker-compose run --rm liquibase --defaults-file=/liquibase/liquibase.properties update

echo "✅ Migrations completed!"