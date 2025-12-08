#!/bin/bash

# Agri-Connect Setup Script
# This script helps set up the Agri-Connect project

set -e

echo "🌾 Welcome to Agri-Connect Setup"
echo "================================"

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker first."
    echo "   Visit: https://docs.docker.com/get-docker/"
    exit 1
fi

echo "✅ Docker is installed"

# Check if Docker Compose is installed
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose is not installed. Please install Docker Compose first."
    echo "   Visit: https://docs.docker.com/compose/install/"
    exit 1
fi

echo "✅ Docker Compose is installed"

# Create .env file if it doesn't exist
if [ ! -f .env ]; then
    echo "📝 Creating .env file..."
    cp .env.example .env
    echo "⚠️  Please edit .env file and add your Twilio credentials"
else
    echo "✅ .env file already exists"
fi

# Build backend
echo "🔨 Building backend..."
docker-compose build backend

# Build frontend
echo "🔨 Building frontend..."
docker-compose build frontend

# Start services
echo "🚀 Starting services..."
docker-compose up -d

# Wait for services to be ready
echo "⏳ Waiting for services to be ready..."
sleep 30

# Check if services are running
if docker-compose ps | grep -q "healthy\|running"; then
    echo "✅ Services are running successfully!"
    echo ""
    echo "📱 Access the application:"
    echo "   Frontend: http://localhost:4200"
    echo "   Backend:  http://localhost:8080/api"
    echo "   API Docs: http://localhost:8080/api/swagger-ui.html"
    echo ""
    echo "📊 View logs:"
    echo "   docker-compose logs -f"
    echo ""
    echo "🛑 Stop services:"
    echo "   docker-compose down"
else
    echo "❌ Some services failed to start. Check logs:"
    docker-compose logs
    exit 1
fi
