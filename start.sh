#!/bin/bash

# Course Data Batch Processor - Docker Compose Startup Script

set -e

echo "🚀 Starting Course Data Batch Processor..."

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

# Check if Docker Compose is available
if ! command -v docker-compose > /dev/null 2>&1; then
    if ! docker compose version > /dev/null 2>&1; then
        echo "❌ Docker Compose is not available. Please install Docker Compose and try again."
        exit 1
    fi
    COMPOSE_CMD="docker compose"
else
    COMPOSE_CMD="docker-compose"
fi

# Parse command line arguments
ENVIRONMENT="development"
BUILD_FLAG=""

while [[ $# -gt 0 ]]; do
    case $1 in
        --prod|--production)
            ENVIRONMENT="production"
            shift
            ;;
        --build)
            BUILD_FLAG="--build"
            shift
            ;;
        --help|-h)
            echo "Usage: $0 [--prod|--production] [--build] [--help]"
            echo ""
            echo "Options:"
            echo "  --prod, --production    Run in production mode (no development overrides)"
            echo "  --build                 Force rebuild of Docker images"
            echo "  --help, -h             Show this help message"
            exit 0
            ;;
        *)
            echo "Unknown option: $1"
            echo "Use --help for usage information"
            exit 1
            ;;
    esac
done

echo "📋 Environment: $ENVIRONMENT"

# Set up environment-specific configurations
if [ "$ENVIRONMENT" = "production" ]; then
    echo "🏭 Starting in production mode..."
    COMPOSE_FILES="-f docker-compose.yml"
else
    echo "💻 Starting in development mode..."
    COMPOSE_FILES="-f docker-compose.yml -f docker-compose.override.yml"
fi

# Create required directories
echo "📁 Creating required directories..."
mkdir -p docker/wiremock/mappings
mkdir -p docker/wiremock/__files
mkdir -p docker/prometheus
mkdir -p docker/grafana/provisioning/datasources

# Start services
echo "🏗️  Building and starting services..."
$COMPOSE_CMD $COMPOSE_FILES up $BUILD_FLAG -d

# Wait for services to be ready
echo "⏳ Waiting for services to be ready..."
sleep 10

# Check service health
echo "🔍 Checking service health..."

# Check PostgreSQL
if $COMPOSE_CMD $COMPOSE_FILES exec -T postgres pg_isready -U course_user -d course_db > /dev/null 2>&1; then
    echo "✅ PostgreSQL is ready"
else
    echo "⚠️  PostgreSQL is not ready yet"
fi

# Check Mock API
if curl -f http://localhost:8090/__admin/health > /dev/null 2>&1; then
    echo "✅ Mock API is ready"
else
    echo "⚠️  Mock API is not ready yet"
fi

# Check Application
if curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo "✅ Course Batch Processor is ready"
else
    echo "⚠️  Course Batch Processor is not ready yet (this may take a few more moments)"
fi

echo ""
echo "🎉 Course Data Batch Processor started successfully!"
echo ""
echo "📋 Service URLs:"
echo "   Application:      http://localhost:8080"
echo "   Health Check:     http://localhost:8080/actuator/health"
echo "   PgAdmin:          http://localhost:5050 (admin@course-app.com / admin123)"
echo "   Mock API:         http://localhost:8090"
echo "   Prometheus:       http://localhost:9090"
echo "   Grafana:          http://localhost:3000 (admin / admin123)"
echo ""
echo "🔧 Useful commands:"
echo "   View logs:        $COMPOSE_CMD $COMPOSE_FILES logs -f"
echo "   Stop services:    $COMPOSE_CMD $COMPOSE_FILES down"
echo "   Restart app:      $COMPOSE_CMD $COMPOSE_FILES restart course-batch-app"
echo ""
echo "📊 To trigger a batch job:"
echo "   curl -X POST http://localhost:8080/api/batch/courses/import"
echo ""
echo "Happy coding! 🚀"