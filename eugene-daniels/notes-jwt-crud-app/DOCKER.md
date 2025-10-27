# Docker Compose Setup for Notes API

This document explains how to run the entire Notes API application stack using Docker Compose.

## Architecture

The Docker Compose setup includes three services:

1. **PostgreSQL Database** - Stores all application data
2. **Spring Boot API** - Backend REST API (Port 8080)
3. **React Vite UI** - Frontend application (Port 5173)

## Prerequisites

- Docker Engine 20.10+
- Docker Compose 2.0+

## Services Overview

### 1. PostgreSQL (postgres)
- **Image**: postgres:15-alpine
- **Port**: 5432
- **Database**: notesdb
- **User**: notesuser
- **Password**: notespassword
- **Health Check**: Ensures database is ready before starting API

### 2. Spring Boot API (api)
- **Build**: Multi-stage build with Maven and JDK 21
- **Port**: 8080
- **Profile**: docker (automatically loads `application-docker.properties`)
- **Features**:
  - Flyway migrations run automatically
  - DataSeeder populates 20 sample notes on first run
  - JWT authentication enabled
  - CORS configured for UI access

### 3. React Vite UI (ui)
- **Build**: Node 20 Alpine with Vite dev server
- **Port**: 5173
- **Features**:
  - Hot module replacement (HMR) enabled
  - API proxy configured
  - Volume mounted for live code updates

## Quick Start

### 1. Start all services

```bash
docker-compose up --build
```

This command will:
- Build the Spring Boot API image
- Build the React UI image
- Pull the PostgreSQL image
- Start all services in the correct order
- Create and initialize the database
- Run Flyway migrations
- Seed the database with 20 sample notes

### 2. Access the application

- **UI**: http://localhost:5173
- **API**: http://localhost:8080
- **API Docs**: http://localhost:8080/swagger-ui.html

### 3. Default Credentials

```
Email: demo@example.com
Password: demo123
```

## Common Commands

### Start services in background
```bash
docker-compose up -d
```

### View logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f api
docker-compose logs -f ui
docker-compose logs -f postgres
```

### Stop services
```bash
docker-compose stop
```

### Stop and remove containers
```bash
docker-compose down
```

### Stop and remove containers + volumes (deletes database data)
```bash
docker-compose down -v
```

### Rebuild a specific service
```bash
docker-compose up --build api
```

### Restart a specific service
```bash
docker-compose restart api
```

## Troubleshooting

### Issue: Port already in use
```bash
# Check what's using the port
lsof -i :8080  # For API
lsof -i :5173  # For UI
lsof -i :5432  # For PostgreSQL

# Kill the process or stop the container
docker-compose down
```

### Issue: Database connection errors
```bash
# Check PostgreSQL health
docker-compose ps postgres

# View PostgreSQL logs
docker-compose logs postgres

# Restart PostgreSQL
docker-compose restart postgres
```

### Issue: API fails to start
```bash
# View API logs
docker-compose logs api

# Common causes:
# - Database not ready (wait for health check)
# - Flyway migration failed (check logs)
# - Port 8080 already in use
```

### Issue: UI can't connect to API
```bash
# Check API is running
curl http://localhost:8080/api/auth/login

# Check CORS configuration in SecurityConfig.java
# Verify Vite proxy configuration in vite.config.ts
```

### Fresh start (clean slate)
```bash
# Stop everything and remove volumes
docker-compose down -v

# Remove images
docker-compose down --rmi all

# Rebuild and start
docker-compose up --build
```

## Development Workflow

### Making changes to the API
1. Make changes to Java code
2. Rebuild the API service:
   ```bash
   docker-compose up --build api
   ```

### Making changes to the UI
- Changes are automatically reflected (HMR enabled)
- No rebuild needed for most changes
- If package.json changes, rebuild:
  ```bash
  docker-compose up --build ui
  ```

### Database Management

#### Connect to PostgreSQL
```bash
docker-compose exec postgres psql -U notesuser -d notesdb
```

#### View tables
```sql
\dt
```

#### View users
```sql
SELECT * FROM users;
```

#### View notes
```sql
SELECT * FROM notes;
```

#### Reset database
```bash
docker-compose down -v
docker-compose up -d
```

## Environment Variables

### API Service
- `SPRING_PROFILES_ACTIVE=docker` - Activates Docker profile
- `SPRING_DATASOURCE_URL` - PostgreSQL connection string
- `SPRING_DATASOURCE_USERNAME` - Database user
- `SPRING_DATASOURCE_PASSWORD` - Database password

### UI Service
- `VITE_API_URL` - Backend API URL (http://api:8080)

## Network Configuration

All services run on a custom bridge network `notes-network` which allows:
- Service discovery by service name (e.g., `postgres`, `api`)
- Isolated network for the application stack
- Communication between services

## Volumes

### postgres_data
Persists PostgreSQL data between container restarts.

Location: Docker managed volume

To backup:
```bash
docker-compose exec postgres pg_dump -U notesuser notesdb > backup.sql
```

To restore:
```bash
docker-compose exec -T postgres psql -U notesuser -d notesdb < backup.sql
```

## Production Considerations

For production deployment, consider:

1. **Use environment-specific profiles**
   - Create `application-prod.properties`
   - Set secure JWT secret
   - Disable debug logging

2. **Build optimized UI**
   - Use production build: `npm run build`
   - Serve with nginx instead of dev server
   - See `ui/Dockerfile.prod` (to be created)

3. **Secure database credentials**
   - Use Docker secrets or environment variables from a secure vault
   - Don't hardcode passwords

4. **Configure resource limits**
   ```yaml
   services:
     api:
       deploy:
         resources:
           limits:
             cpus: '2'
             memory: 2G
   ```

5. **Enable HTTPS**
   - Add nginx reverse proxy
   - Configure SSL certificates

6. **Database backups**
   - Set up automated backup scripts
   - Use volume snapshots

## Sample API Requests

Once the stack is running, test with:

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com",
    "password": "demo123"
  }'
```

### Get Notes (requires JWT token)
```bash
curl -X GET "http://localhost:8080/api/notes" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Search Notes
```bash
curl -X GET "http://localhost:8080/api/notes?search=Java" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Support

For issues or questions:
- Check service logs: `docker-compose logs -f`
- Verify all services are healthy: `docker-compose ps`
- Review application-docker.properties configuration
- Ensure ports 5173, 8080, and 5432 are available
