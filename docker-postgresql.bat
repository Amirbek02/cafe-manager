@echo off
REM Docker command to run PostgreSQL for Cafe Manager (Windows)

docker run --name cafe-postgres ^
  -e POSTGRES_DB=cafe_db ^
  -e POSTGRES_USER=postgres ^
  -e POSTGRES_PASSWORD=postgres ^
  -p 5432:5432 ^
  -d postgres:15

echo PostgreSQL container started!
echo Database: cafe_db
echo User: postgres
echo Password: postgres
echo Port: 5432

pause
