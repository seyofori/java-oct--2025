package com.dexwin.notes_api.configuration;

import com.dexwin.notes_api.models.dtos.Note;
import com.dexwin.notes_api.models.dtos.User;
import com.dexwin.notes_api.repositories.NoteRepository;
import com.dexwin.notes_api.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Data seeder to populate database with sample data on application startup
 * Only runs in 'dev' profile to avoid populating production databases
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

    private final UserRepository userRepository;
    private final NoteRepository noteRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    @Profile("dev")
    public CommandLineRunner seedData() {
        return args -> {
            if (userRepository.count() > 0) {
                log.info("Data already seeded. Skipping...");
                return;
            }

            log.info("Seeding database with sample data...");

            User demoUser = new User();
            demoUser.setEmail("demo@example.com");
            demoUser.setFullName("Demo User");
            demoUser.setPassword(passwordEncoder.encode("demo123"));
            demoUser = userRepository.save(demoUser);
            log.info("Created demo user: {}", demoUser.getEmail());

            // Seed 20 sample notes
            List<String[]> sampleNotes = Arrays.asList(
                    new String[]{"Getting Started with Java", "Java is a powerful object-oriented programming language. This note covers the basics of Java programming including syntax, data types, and control structures.", "java,programming,basics"},
                    new String[]{"Spring Boot Best Practices", "Spring Boot makes it easy to create stand-alone, production-grade Spring applications. Key practices include proper exception handling, using profiles, and implementing security.", "spring,java,backend"},
                    new String[]{"Database Design Principles", "Good database design is crucial for application performance. Focus on normalization, indexing strategies, and maintaining data integrity through constraints.", "database,sql,design"},
                    new String[]{"RESTful API Guidelines", "REST APIs should follow standard HTTP methods and status codes. Use proper resource naming, versioning, and implement HATEOAS where appropriate.", "rest,api,web"},
                    new String[]{"Docker Containerization", "Docker allows you to package applications with their dependencies into containers. Benefits include consistency across environments and easy scaling.", "docker,devops,containers"},
                    new String[]{"Git Version Control", "Git is essential for modern development. Master branching strategies, commit conventions, and collaboration workflows for effective team development.", "git,vcs,collaboration"},
                    new String[]{"Testing Strategies", "Comprehensive testing includes unit tests, integration tests, and end-to-end tests. Use tools like JUnit, Mockito, and Testcontainers for robust test coverage.", "testing,quality,junit"},
                    new String[]{"Security Best Practices", "Application security involves input validation, authentication, authorization, and protection against common vulnerabilities like SQL injection and XSS.", "security,authentication,authorization"},
                    new String[]{"Microservices Architecture", "Microservices break down applications into small, independent services. Consider service discovery, API gateways, and distributed tracing.", "microservices,architecture,distributed"},
                    new String[]{"CI/CD Pipelines", "Continuous Integration and Deployment automate the software release process. Use tools like Jenkins, GitLab CI, or GitHub Actions for automated builds and deployments.", "cicd,automation,devops"},
                    new String[]{"JPA and Hibernate", "Java Persistence API simplifies database operations. Understand entity relationships, lazy loading, and query optimization for better performance.", "jpa,hibernate,orm"},
                    new String[]{"React Frontend Development", "React is a popular JavaScript library for building user interfaces. Master components, hooks, state management, and modern patterns like Context API.", "react,frontend,javascript"},
                    new String[]{"MongoDB Basics", "MongoDB is a NoSQL document database. Learn about collections, documents, indexing, and aggregation pipelines for efficient data querying.", "mongodb,nosql,database"},
                    new String[]{"Kubernetes Orchestration", "Kubernetes automates deployment, scaling, and management of containerized applications. Understand pods, services, deployments, and configmaps.", "kubernetes,orchestration,devops"},
                    new String[]{"Python Data Science", "Python is widely used in data science. Libraries like NumPy, Pandas, and Matplotlib enable powerful data analysis and visualization.", "python,datascience,analytics"},
                    new String[]{"AWS Cloud Services", "Amazon Web Services provides cloud computing platforms. Key services include EC2, S3, RDS, Lambda, and CloudFormation for infrastructure as code.", "aws,cloud,infrastructure"},
                    new String[]{"GraphQL API Design", "GraphQL provides a more efficient alternative to REST by allowing clients to request exactly the data they need. Understand schemas, resolvers, and subscriptions.", "graphql,api,web"},
                    new String[]{"Redis Caching", "Redis is an in-memory data structure store used for caching, session management, and real-time analytics. Implement caching strategies to improve application performance.", "redis,caching,performance"},
                    new String[]{"Machine Learning Basics", "Machine learning enables computers to learn from data. Understand supervised and unsupervised learning, training models, and model evaluation metrics.", "ml,ai,datascience"},
                    new String[]{"Agile Development", "Agile methodology emphasizes iterative development, collaboration, and flexibility. Practice Scrum or Kanban for effective project management.", "agile,scrum,projectmanagement"}
            );

            for (int i = 0; i < sampleNotes.size(); i++) {
                String[] noteData = sampleNotes.get(i);
                Note note = new Note();
                note.setTitle(noteData[0]);
                note.setContent(noteData[1]);
                note.setTags(Arrays.asList(noteData[2].split(",")));
                note.setUser(demoUser);
                note.setCreatedAt(LocalDateTime.now().minusDays(20 - i));
                noteRepository.save(note);
            }

            log.info("Successfully seeded 20 sample notes for user: {}", demoUser.getEmail());
            log.info("Login credentials - Email: test@example.com, Password: test123");
        };
    }
}