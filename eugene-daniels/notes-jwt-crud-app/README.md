# Notes API - Your Personal Note-Taking App

> A full-stack note-taking application built with Spring Boot, React, and PostgreSQL. Create, organize, and manage your notes with a beautiful UI and powerful search capabilities.

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18.3.1-blue.svg)](https://reactjs.org/)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.5.3-blue.svg)](https://www.typescriptlang.org/)

---

## What's This All About?

Ever needed a simple, clean way to jot down notes without the bloat of complex tools? That's exactly what this is. A straightforward note-taking app where you can:

- ✍️ Create and edit notes with rich text
- 🏷️ Tag notes for easy organization
- 🔍 Search through all your notes instantly
- 🗑️ Soft-delete notes (they're recoverable!)
- 🔒 Keep your notes secure with JWT authentication
- 📱 Use it on any device with a responsive UI

Think of it as your digital notepad, but better organized and way more searchable.

---

## Tech Stack (The Good Stuff)

### Backend
- **Spring Boot 3.5.6** - Modern Java framework that makes life easier
- **Java 21** - The latest and greatest from Java
- **Spring Security** - JWT-based authentication
- **Spring Data JPA** - Database interactions without the SQL headaches
- **PostgreSQL 15** - Reliable, powerful database
- **Flyway** - Database migrations that actually work
- **Lombok** - Because who likes writing getters/setters?

### Frontend
- **React 18.3.1** - The UI library everyone loves
- **TypeScript** - JavaScript, but with types (game changer!)
- **Vite** - Lightning-fast dev server
- **Tailwind CSS** - Utility-first styling that just works
- **Lucide Icons** - Beautiful icons out of the box

### Infrastructure
- **Docker & Docker Compose** - One command to rule them all
- **Maven** - Dependency management for Java
- **npm** - Package management for frontend

---

## Quick Start (Get Running in 5 Minutes)

### Prerequisites

You'll need:
- **Docker Desktop** (or Docker Engine + Docker Compose)
- That's it! No Java, no Node.js, no PostgreSQL installation needed

### Fire It Up

```bash
# Clone the repo (if you haven't already)
git clone <your-repo-url>
cd notes-api

# Start everything with Docker
docker-compose up --build

# Grab a coffee while it builds (first time takes ~2-3 minutes)
```

Once you see "Started NotesApiApplication" in the logs, you're good to go!

### Access the App

- **Frontend**: http://localhost:5173
- **Backend API**: http://localhost:8080
- **API Documentation**: http://localhost:8080/swagger-ui/index.html

### First Login

The app comes with a demo account pre-loaded:

```
Email: demo@example.com
Password: demo123
```

Or just create your own account by clicking "Sign up" - it takes 10 seconds!

---

## Running Tests

### Backend Tests (Java/Spring Boot)

We've got comprehensive tests covering controllers, services, and integration scenarios.

```bash
# Run all tests
./mvnw test

# Run with coverage report
./mvnw test jacoco:report

# Run only integration tests
./mvnw test -Dtest=*IntegrationTest

# Run only controller tests
./mvnw test -Dtest=*ControllerTest
```

**Test Coverage:**
- ✅ Controller layer tests with MockMvc
- ✅ Integration tests with Testcontainers (real PostgreSQL!)
- ✅ Service layer unit tests
- ✅ Authentication and authorization tests

### Frontend Tests (Coming Soon)

We're working on adding comprehensive frontend tests with:
- React Testing Library
- Vitest for unit tests
- Playwright for E2E tests

```bash
cd ui
npm test  # When we add them!
```

---

## Project Structure (Where Things Live)

```
notes-api/
├── src/main/java/com/dexwin/notes_api/
│   ├── controllers/          # REST endpoints
│   ├── services/             # Business logic
│   ├── repositories/         # Database access
│   ├── models/               # Entities and DTOs
│   ├── configuration/        # Security, CORS, JWT setup
│   ├── exception/            # Global error handling
│   └── helpers/              # Utility classes
├── src/main/resources/
│   ├── db/migration/         # Flyway SQL scripts
│   └── application*.yml      # Configuration files
├── src/test/                 # All the tests
├── ui/                       # React frontend
│   ├── src/
│   │   ├── components/       # React components
│   │   ├── contexts/         # State management
│   │   ├── services/         # API calls
│   │   └── types/            # TypeScript definitions
│   └── public/               # Static assets
├── docker-compose.yml        # Multi-container setup
└── Dockerfile                # Backend container definition
```

---

## Architecture Decisions (Why We Built It This Way)

### Why Spring Boot + React?

**Spring Boot** is the gold standard for enterprise Java apps. It's:
- Battle-tested in production at scale
- Has amazing security features out of the box
- Makes database operations incredibly simple
- Has a massive community and tons of libraries

**React** is the most popular frontend framework for good reason:
- Component-based architecture is clean and reusable
- Huge ecosystem of tools and libraries
- TypeScript integration is seamless
- Excellent developer experience

### Why JWT Authentication?

We chose JWT (JSON Web Tokens) over session-based auth because:
- **Stateless**: No server-side session storage needed
- **Scalable**: Works great in distributed systems
- **Mobile-friendly**: Easy to use in mobile apps
- **Self-contained**: All user info in the token

The trade-off? Tokens can't be revoked easily (we mitigate this with short expiration times).

### Why PostgreSQL?

- **Reliability**: It's rock-solid and proven
- **JSONB support**: Perfect for storing tags as arrays
- **Performance**: Handles complex queries with ease
- **Free and open-source**: No licensing headaches

### Why Soft Deletes?

Ever deleted something and immediately regretted it? Yeah, us too.

Soft deletes keep a `deleted_at` timestamp instead of actually removing data:
- **Recoverable**: Users can restore deleted notes
- **Audit trail**: See what was deleted and when
- **Safer**: No accidental permanent data loss

### Why Docker Compose?

Development environments that "work on my machine" are the worst. Docker Compose ensures:
- **Consistency**: Same environment for everyone
- **Simplicity**: One command to start everything
- **Isolation**: No conflicts with other projects
- **Production-like**: Develop in an environment similar to production

### Why Flyway for Migrations?

Database migrations need to be:
- **Version-controlled**: Track changes alongside code
- **Repeatable**: Run the same way every time
- **Safe**: Can't apply the same migration twice
- **Reversible**: Can roll back if needed

Flyway does all of this automatically.

### Why Optimistic Locking?

When multiple users edit the same note, we use optimistic locking:
- Each note has a `version` number
- When updating, we check if the version matches
- If someone else updated it first, the request fails
- User gets a clear error message

This prevents the "last write wins" problem where edits get silently overwritten.

### Why Toast Notifications?

Because users deserve feedback! Toast notifications:
- ✅ Non-intrusive (don't block the UI)
- ✅ Auto-dismiss (don't clutter the screen)
- ✅ Beautiful animations (polish matters!)
- ✅ Color-coded by type (quick visual feedback)

We built a custom toast system instead of using a library because:
- Full control over styling and behavior
- No extra dependencies to maintain
- Only ~100 lines of code
- Perfectly integrated with our Tailwind setup

---

## API Documentation

### Authentication

**Register a new user**
```http
POST /api/auth/signup
Content-Type: application/json

{
  "fullName": "John Doe",
  "email": "john@example.com",
  "password": "securepass123"
}
```

**Login**
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "securepass123"
}
```

**Response:**
```json
{
  "statusCode": 200,
  "statusMessage": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "email": "john@example.com",
    "fullName": "John Doe"
  }
}
```

### Notes Management

**Get all notes** (with pagination and search)
```http
GET /api/notes?page=0&size=10&search=keyword&tag=important
Authorization: Bearer <your-jwt-token>
```

**Create a note**
```http
POST /api/notes
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "title": "My First Note",
  "content": "This is the content",
  "tags": ["personal", "important"]
}
```

**Update a note**
```http
PUT /api/notes/{id}?version=0
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "title": "Updated Title",
  "content": "Updated content"
}
```

**Delete a note** (soft delete)
```http
DELETE /api/notes/{id}
Authorization: Bearer <your-jwt-token>
```

**Restore a deleted note**
```http
POST /api/notes/{id}/restore
Authorization: Bearer <your-jwt-token>
```

---

## Development Workflow

### Backend Development

```bash
# Run locally without Docker (requires Java 21 + PostgreSQL)
./mvnw spring-boot:run

# Run with specific profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Package the application
./mvnw clean package

# Skip tests (when you're in a hurry)
./mvnw clean package -DskipTests
```

### Frontend Development

```bash
cd ui

# Install dependencies
npm install

# Run dev server (with hot reload)
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview


# Lint
npm run lint
```

### Database Management

**Connect to the database:**
```bash
docker-compose exec postgres psql -U eugene -d notes_db
```

**Useful SQL commands:**
```sql
-- See all tables
\dt

-- View users
SELECT * FROM users;

-- View notes with their tags
SELECT n.id, n.title, n.created_at, string_agg(nt.tags, ', ') as tags
FROM notes n
LEFT JOIN note_tags nt ON n.id = nt.note_id
GROUP BY n.id;

-- Check Flyway migration history
SELECT * FROM flyway_schema_history;
```

**Reset the database:**
```bash
# Nuclear option: delete everything and start fresh
docker-compose down -v
docker-compose up -d
```

---

## Environment Configuration

### Backend Profiles

We use Spring profiles for different environments:

**application.yml** (default)
- Development settings
- H2 in-memory database for quick testing
- Debug logging enabled

**application-docker.properties**
- Docker-specific settings
- PostgreSQL connection
- Production-like configuration

**application-dev.properties**
- Local development with PostgreSQL
- More verbose logging
- DDL auto-update for quick iterations

### Frontend Environment Variables

Create a `.env` file in the `ui/` directory:

```env
VITE_API_URL=http://localhost:8080
```

---

## Common Issues & Solutions

### Port Already in Use

```bash
# Find what's using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Or just use Docker
docker-compose down
```

### Flyway Migration Errors

If you get a checksum mismatch:

```bash
# Option 1: Fresh start (loses data!)
docker-compose down -v
docker-compose up

# Option 2: Repair Flyway (advanced)
docker-compose exec api ./mvnw flyway:repair
```

### "Can't Connect to Database"

```bash
# Check if PostgreSQL is healthy
docker-compose ps

# View PostgreSQL logs
docker-compose logs postgres

# Restart everything
docker-compose restart
```

### Frontend Can't Reach API

Check these in order:
1. Is the API running? Visit http://localhost:8080/swagger-ui/index.html
2. Is CORS configured? Check `SecurityConfig.java`
3. Is the API URL correct? Check `VITE_API_URL` environment variable
4. Hard refresh your browser: `Ctrl+Shift+R` (Windows) or `Cmd+Shift+R` (Mac)

### Tests Failing

```bash
# Clean Maven cache and retry
./mvnw clean test

# If integration tests fail, make sure Docker is running
# (We use Testcontainers for integration tests)
docker ps
```

---

## Production Deployment

### Things to Change Before Going Live

1. **Change JWT Secret**
   ```yaml
   # application-prod.yml
   jwt:
     secret: <generate-a-long-random-string>
     expiration: 3600000  # 1 hour
   ```

2. **Use Environment Variables**
   ```bash
   export DB_PASSWORD=<secure-password>
   export JWT_SECRET=<secure-secret>
   ```

3. **Build Production Frontend**
   ```bash
   cd ui
   npm run build
   # Serve the dist/ folder with nginx
   ```

4. **Enable HTTPS**
   - Use nginx as reverse proxy
   - Get SSL certificates from Let's Encrypt
   - Redirect HTTP to HTTPS

5. **Set Up Database Backups**
   ```bash
   # Backup script (run daily)
   docker-compose exec postgres pg_dump -U eugene notes_db > backup_$(date +%Y%m%d).sql
   ```

6. **Configure Resource Limits**
   ```yaml
   # docker-compose.prod.yml
   services:
     api:
       deploy:
         resources:
           limits:
             cpus: '2'
             memory: 2G
   ```

---

## Performance Tips

### Backend Optimization
- Database queries use pagination by default (10 notes per page)
- Indexes on frequently queried fields (`user_id`, `created_at`, `title`)
- Connection pooling configured for high concurrency
- GZIP compression enabled for responses

### Frontend Optimization
- Lazy loading for routes (when we add more pages!)
- Debounced search to avoid excessive API calls
- Optimized re-renders with React hooks
- Tailwind's purge CSS removes unused styles

---

### Code Style

**Java:**
- Follow Google Java Style Guide
- Use Lombok to reduce boilerplate
- Write meaningful variable names
- Add comments for complex logic

**TypeScript/React:**
- Use functional components with hooks
- TypeScript strict mode enabled
- Meaningful component and variable names
- Keep components small and focused

---

## License

This project is open source and available under the MIT License.

---

## Acknowledgments

Built with:
- ☕ Lots of coffee
- 🎵 Good music
- 💻 A passion for clean code
- 🐛 More debugging than we'd like to admit

---

**Happy note-taking!** 📝