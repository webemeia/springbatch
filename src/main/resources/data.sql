-- Sample data for testing (PostgreSQL)
-- This file contains sample course data for development and testing

INSERT INTO courses (id, title, description, start_date, end_date) VALUES
(1, 'Spring Boot Fundamentals', 'Learn the basics of Spring Boot development with hands-on examples', '2024-01-15', '2024-03-15'),
(2, 'Advanced Java Programming', 'Deep dive into advanced Java concepts including concurrency and design patterns', '2024-02-01', '2024-04-30'),
(3, 'Database Design and Optimization', 'Master database design principles and query optimization techniques', '2024-03-01', '2024-05-31'),
(4, 'Microservices Architecture', 'Build scalable microservices using Spring Boot and Spring Cloud', '2024-04-15', '2024-07-15'),
(5, 'RESTful API Development', 'Create robust REST APIs with proper authentication and documentation', '2024-05-01', '2024-07-31')
ON CONFLICT (id) DO NOTHING;