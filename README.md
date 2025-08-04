# Course Data Batch Processor

A Spring Boot application with Spring Batch that reads Course data from an external API and stores it in a PostgreSQL database. The application uses H2 database for Spring Batch metadata, separate from the main PostgreSQL database.

## Features

- **Dual Database Configuration**: PostgreSQL for business data, H2 for batch metadata
- **API Integration**: RESTful API client with retry mechanism and error handling  
- **Batch Processing**: Configurable chunk-based processing with validation
- **REST API**: Endpoints to trigger and monitor batch jobs
- **Environment Support**: Development, test, and production configurations
- **Monitoring**: Actuator endpoints for health checks and metrics

## Architecture

```
External API → CourseItemReader → CourseItemProcessor → CourseItemWriter → PostgreSQL
                     ↓
              Spring Batch Metadata (H2)
```

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.6+
- PostgreSQL 12+
- Docker (optional)

### Environment Variables

```bash
# Database Configuration
DB_USERNAME=course_user
DB_PASSWORD=course_password
DB_HOST=localhost
DB_PORT=5432
DB_NAME=course_db

# API Configuration  
COURSE_API_URL=https://api.example.com
COURSE_API_KEY=your_api_key_here
```

### Running the Application

1. **Clone and build:**
   ```bash
   git clone <repository-url>
   cd course-data-batch-processor
   mvn clean install
   ```

2. **Start PostgreSQL:**
   ```bash
   # Using Docker
   docker run --name postgres-course -e POSTGRES_DB=course_db \
     -e POSTGRES_USER=course_user -e POSTGRES_PASSWORD=course_password \
     -p 5432:5432 -d postgres:13
   ```

3. **Run the application:**
   ```bash
   # Development
   mvn spring-boot:run -Dspring-boot.run.profiles=dev
   
   # Production
   java -jar target/course-data-batch-processor-1.0.0.jar --spring.profiles.active=prod
   ```

## API Endpoints

### Batch Job Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/batch/courses/import` | Launch basic course import job |
| POST | `/api/batch/courses/import/date-range?startDate=2024-01-01&endDate=2024-12-31` | Import courses by date range |
| POST | `/api/batch/courses/import/batch-size/50` | Import with custom batch size |
| POST | `/api/batch/courses/import/force-refresh` | Force refresh (ignore duplicates) |
| GET | `/api/batch/jobs/{jobId}/status` | Get job execution status |
| GET | `/api/batch/jobs/running` | Check if any job is running |

### Health & Monitoring

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/actuator/health` | Application health status |
| GET | `/actuator/metrics` | Application metrics |
| GET | `/actuator/batch` | Batch job information |

## Configuration

### Profiles

- **dev**: Development environment with H2 for both databases
- **test**: Test environment for automated testing
- **prod**: Production environment with PostgreSQL

### Job Parameters

- `startDate`: Filter courses by start date (ISO format: 2024-01-01)
- `endDate`: Filter courses by end date (ISO format: 2024-12-31)
- `batchSize`: Chunk size for processing (default: 100)
- `forceRefresh`: Skip duplicate checking (default: false)

### External API Contract

Expected JSON response format:
```json
{
  "data": [
    {
      "id": 12345,
      "title": "Spring Boot Fundamentals",
      "description": "Learn Spring Boot basics",
      "startDate": "2024-01-15",
      "endDate": "2024-03-15"
    }
  ],
  "pagination": {
    "page": 1,
    "size": 100,
    "totalElements": 1250,
    "totalPages": 13,
    "hasNext": true
  }
}
```

## Database Schema

```sql
CREATE TABLE courses (
    id BIGINT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Testing

```bash
# Run all tests  
mvn test

# Run with specific profile
mvn test -Dspring.profiles.active=test

# Run integration tests
mvn test -Dtest=*IntegrationTest
```

## Deployment

### Docker

```dockerfile
FROM openjdk:17-jre-slim
COPY target/course-data-batch-processor-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Build and Deploy

```bash
# Build Docker image
docker build -t course-batch-processor .

# Run with environment variables
docker run -p 8080:8080 \
  -e DB_USERNAME=course_user \
  -e DB_PASSWORD=course_password \
  -e COURSE_API_URL=https://api.example.com \
  -e COURSE_API_KEY=your_key \
  course-batch-processor
```

## Monitoring

The application provides several monitoring capabilities:

- **Job Execution Metrics**: Track success/failure rates, processing times
- **API Health Checks**: Monitor external API connectivity  
- **Database Health**: Check database connection status
- **Custom Metrics**: Course processing rates, error counts

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Check PostgreSQL is running
   - Verify connection credentials
   - Ensure database exists

2. **API Connection Timeout**
   - Verify external API URL and credentials
   - Check network connectivity
   - Review retry configuration

3. **Job Execution Failed**
   - Check application logs for specific errors
   - Verify job parameters are valid
   - Ensure no conflicting job instances

### Logs

```bash
# View application logs
tail -f logs/application.log

# Debug batch processing
tail -f logs/application.log | grep "CourseItem"
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make changes with tests
4. Submit a pull request

## License

This project is licensed under the MIT License.