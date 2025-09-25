#!/bin/bash
echo "Starting Momsitter..."
echo

echo "Starting PostgreSQL..."
docker-compose up -d

echo "Waiting for database to be ready..."
while ! docker exec momsitter-postgres pg_isready -U momsitter -d momsitter > /dev/null 2>&1; do
    echo "Database not ready, waiting..."
    sleep 2
done
echo "Database is ready!"

echo "Building application locally..."
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/momsitter
export SPRING_DATASOURCE_USERNAME=momsitter
export SPRING_DATASOURCE_PASSWORD=momsitter123
export SPRING_JPA_HIBERNATE_DDL_AUTO=update

echo "Running tests and building..."
./gradlew clean build

if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

echo "Build completed successfully!"
echo "Creating Docker image..."
docker build -t momsitter-app .

echo "Starting application..."
docker run -d --name momsitter-app -p 8398:8398 --network momsitter_default -e SPRING_DATASOURCE_URL=jdbc:postgresql://momsitter-postgres:5432/momsitter -e SPRING_DATASOURCE_USERNAME=momsitter -e SPRING_DATASOURCE_PASSWORD=momsitter123 -e SPRING_JPA_HIBERNATE_DDL_AUTO=update momsitter-app

echo
echo "Application started in background!"
echo "API: http://localhost:8398"
echo "Swagger: http://localhost:8398/swagger-ui/index.html"
echo
echo "To stop: docker stop momsitter-app"