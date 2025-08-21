#!/bin/bash

echo "🚀 Setting up Liquibase POC with MySQL..."

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first."
    exit 1
fi

echo "📋 Starting MySQL and running Liquibase migrations..."

# Start the services
docker-compose up -d mysql

echo "⏳ Waiting for MySQL to be ready..."
docker-compose up liquibase

echo "✅ Database setup complete!"
echo ""
echo "📊 Database Information:"
echo "  Host: localhost"
echo "  Port: 3306"
echo "  Database: myapp_db"
echo "  Username: app_user"
echo "  Password: app_password"
echo ""
echo "🔍 To connect to the database:"
echo "  mysql -h localhost -P 3306 -u app_user -p myapp_db"
echo ""
echo "📝 To view migration status:"
echo "  docker-compose run --rm liquibase --defaults-file=/liquibase/liquibase.properties status"
echo ""
echo "🛠️  To add new migrations:"
echo "  1. Create new changelog file in liquibase/changelogs/"
echo "  2. Include it in liquibase/db.changelog-master.xml"
echo "  3. Run: docker-compose run --rm liquibase --defaults-file=/liquibase/liquibase.properties update"