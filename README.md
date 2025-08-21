# Liquibase POC

This project demonstrates how to use Liquibase with MySQL to manage database schema migrations automatically.

## Quick Start

1. **Prerequisites**
   - Docker and Docker Compose installed
   - Git (to clone this repository)

2. **Setup Database**
   ```bash
   ./setup.sh
   ```
   This will:
   - Start MySQL container
   - Run all Liquibase migrations
   - Create the initial schema with sample data

3. **Connect to Database**
   ```bash
   mysql -h localhost -P 3306 -u app_user -p myapp_db
   # Password: app_password
   ```

## Project Structure

```
├── docker-compose.yml          # Docker services definition
├── setup.sh                   # Initial setup script
├── migrate.sh                 # Migration runner script
└── liquibase/
    ├── liquibase.properties   # Liquibase configuration
    ├── db.changelog-master.xml # Master changelog file
    └── changelogs/
        ├── 001-initial-schema.xml # Initial tables
        └── 002-sample-data.xml    # Sample data
```

## Database Schema

The POC creates the following tables:
- `users` - User accounts
- `products` - Product catalog
- `orders` - Customer orders
- `order_items` - Order line items

## Adding New Migrations

1. Create a new changelog file in `liquibase/changelogs/`
2. Add the file reference to `liquibase/db.changelog-master.xml`
3. Run migrations:
   ```bash
   ./migrate.sh
   ```

## Useful Commands

- **Check migration status:**
  ```bash
  docker-compose run --rm liquibase --defaults-file=/liquibase/liquibase.properties status
  ```

- **Rollback last changeset:**
  ```bash
  docker-compose run --rm liquibase --defaults-file=/liquibase/liquibase.properties rollbackCount 1
  ```

- **Generate SQL without executing:**
  ```bash
  docker-compose run --rm liquibase --defaults-file=/liquibase/liquibase.properties updateSQL
  ```

## How It Works

When a new developer checks out this project:

1. They run `./setup.sh`
2. Docker Compose starts MySQL container
3. Liquibase automatically applies all migrations in order
4. Database is ready with current schema and sample data

The Liquibase changelog tracks which migrations have been applied, ensuring each migration runs exactly once across all environments.