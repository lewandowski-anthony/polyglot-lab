
-- Development seed data
-- Reset existing development data
TRUNCATE TABLE tasks RESTART IDENTITY CASCADE;

INSERT INTO tasks (title, description, completed, priority)
VALUES ('Learn Java', 'Build the Task Manager API with Spring Boot', TRUE, 'HIGH'),
       ('Learn Go', 'Rebuild the API using Go and Gin', FALSE, 'MEDIUM'),
       ('Learn Python', 'Rebuild the API using Python and FastAPI', FALSE, 'MEDIUM'),
       ('Learn Rust', 'Rebuild the API using Rust and Axum', FALSE, 'LOW'),
       ('Setup PostgreSQL', 'Configure the shared PostgreSQL database', TRUE, 'HIGH'),
       ('Write API documentation', 'Document all Task Manager API endpoints', FALSE, 'HIGH'),
       ('Add unit tests', 'Cover services and business rules with unit tests', FALSE, 'MEDIUM'),
       ('Add integration tests', 'Test API endpoints and database integration', FALSE, 'MEDIUM');
