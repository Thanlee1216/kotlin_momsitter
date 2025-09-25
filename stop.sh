#!/bin/bash
echo "Stopping Momsitter..."
echo

echo "Stopping application..."
docker stop momsitter-app
docker rm momsitter-app

echo "Stopping PostgreSQL..."
docker-compose down

echo
echo "All services stopped."