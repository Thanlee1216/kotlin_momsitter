@echo off
echo Starting PostgreSQL container...
docker run --name momsitter-postgres ^
  -v %cd%\data\postgresql:/var/lib/postgresql/data ^
  -v %cd%\data\postgresql.conf:/etc/postgresql/postgresql.conf ^
  -e POSTGRES_DB=momsitter ^
  -e POSTGRES_USER=momsitter ^
  -e POSTGRES_PASSWORD=momsitter123 ^
  -e TZ=Asia/Seoul ^
  -e PGTZ=Asia/Seoul ^
  -d -p 5432:5432 ^
  --restart unless-stopped ^
  postgres:15

echo PostgreSQL container started successfully!
echo Connection info:
echo   Host: localhost
echo   Port: 5432
echo   Database: momsitter
echo   Username: momsitter
echo   Password: momsitter123