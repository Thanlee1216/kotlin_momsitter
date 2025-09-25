@echo off
echo Starting Momsitter...
echo.

echo Starting PostgreSQL...
docker-compose up -d

echo Waiting for database to be ready...
:wait_db
docker exec momsitter-postgres pg_isready -U momsitter -d momsitter > nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    timeout /t 2 /nobreak > nul
    goto wait_db
)
echo Database is ready!

echo Building application locally...
set SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/momsitter
set SPRING_DATASOURCE_USERNAME=momsitter
set SPRING_DATASOURCE_PASSWORD=momsitter123
set SPRING_JPA_HIBERNATE_DDL_AUTO=update

echo Running tests and building...
call .\gradlew clean build

if %ERRORLEVEL% NEQ 0 (
    echo Build failed!
    pause
    exit /b 1
)

echo Build completed successfully!
echo Creating Docker image...
docker build -t momsitter-app .

if %ERRORLEVEL% NEQ 0 (
    echo Docker build failed!
    pause
    exit /b 1
)

echo Starting application...
docker run -d --name momsitter-app -p 8398:8398 --network momsitter_default -e SPRING_DATASOURCE_URL=jdbc:postgresql://momsitter-postgres:5432/momsitter -e SPRING_DATASOURCE_USERNAME=momsitter -e SPRING_DATASOURCE_PASSWORD=momsitter123 -e SPRING_JPA_HIBERNATE_DDL_AUTO=update momsitter-app

if %ERRORLEVEL% NEQ 0 (
    echo Application start failed!
    pause
    exit /b 1
)

echo.
echo Application started in background!
echo API: http://localhost:8398
echo Swagger: http://localhost:8398/swagger-ui/index.html
echo.
echo To stop: docker stop momsitter-app
pause