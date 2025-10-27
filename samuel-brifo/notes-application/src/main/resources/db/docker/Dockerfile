# Use the official PostgreSQL image as the base
FROM postgres:14


# Set environment variables for PostgreSQL
# These are crucial for setting up the initial database user and password
ENV POSTGRES_DB=postgres \
   POSTGRES_USER=postgresIsBae@CSS#24 \
   POSTGRES_PASSWORD=notes_db

   
COPY ./src/main/resources/db/docker /docker-entrypoint-initdb.d/

# Expose the default PostgreSQL port (optional, good for documentation)
EXPOSE 5444