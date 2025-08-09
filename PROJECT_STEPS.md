# Java CRUD + Email Project: Step-by-Step Guide

## Overview
This guide walks you through building a simple Java CRUD project using Spring Boot, PostgreSQL, and an email-sending routine. It follows best practices (MVC, Repository, Service patterns) and includes unit/integration tests.

---

## 1. Project Initialization

- Use Spring Initializr to bootstrap the project:
  ```fish
  curl https://start.spring.io/starter.zip \
    -d dependencies=web,data-jpa,postgresql,mail \
    -d type=maven-project \
    -d language=java \
    -d groupId=com.example \
    -d artifactId=crud-email-demo \
    -d name=CrudEmailDemo \
    -d packageName=com.example.crudemaildemo \
    -o crud-email-demo.zip
  unzip crud-email-demo.zip
  cd crud-email-demo
  ```

---

## 2. Configure PostgreSQL and Email

- Edit `src/main/resources/application.properties`:
  ```properties
  spring.datasource.url=jdbc:postgresql://localhost:5432/your_db
  spring.datasource.username=your_user
  spring.datasource.password=your_password
  spring.jpa.hibernate.ddl-auto=update
  spring.jpa.show-sql=true
  spring.mail.host=smtp.example.com
  spring.mail.port=587
  spring.mail.username=your_email@example.com
  spring.mail.password=your_email_password
  spring.mail.properties.mail.smtp.auth=true
  spring.mail.properties.mail.smtp.starttls.enable=true
  ```

---

## 3. Create the Entity

- Example: `Person` entity in `src/main/java/com/example/crudemaildemo/Person.java`:
  ```java
  @Entity
  public class Person {
      @Id
      @GeneratedValue(strategy = GenerationType.IDENTITY)
      private Long id;
      private String name;
      private String email;
      // getters and setters
  }
  ```

---

## 4. Repository Layer

- `PersonRepository.java`:
  ```java
  public interface PersonRepository extends JpaRepository<Person, Long> {}
  ```

---

## 5. Service Layer

- `PersonService.java`:
  ```java
  @Service
  public class PersonService {
      @Autowired
      private PersonRepository repository;
      @Autowired
      private JavaMailSender mailSender;

      public Person create(Person person) {
          Person saved = repository.save(person);
          sendEmail(saved);
          return saved;
      }
      // other CRUD methods...

      private void sendEmail(Person person) {
          SimpleMailMessage message = new SimpleMailMessage();
          message.setTo(person.getEmail());
          message.setSubject("Welcome!");
          message.setText("Hello " + person.getName());
          mailSender.send(message);
      }
  }
  ```

---

## 6. Controller Layer

- `PersonController.java`:
  ```java
  @RestController
  @RequestMapping("/api/persons")
  public class PersonController {
      @Autowired
      private PersonService service;

      @PostMapping
      public Person create(@RequestBody Person person) {
          return service.create(person);
      }
      // other CRUD endpoints...
  }
  ```

---

## 7. Unit and Integration Tests

- Add JUnit and Testcontainers dependencies if not present.
- Example test for the service:
  ```java
  @SpringBootTest
  @AutoConfigureTestDatabase
  public class PersonServiceTest {
      @Autowired
      private PersonService service;

      @Test
      public void testCreatePerson() {
          Person p = new Person();
          p.setName("Test");
          p.setEmail("test@example.com");
          Person saved = service.create(p);
          assertNotNull(saved.getId());
      }
  }
  ```
- For integration tests, use Testcontainers to spin up a PostgreSQL container.

---

## 8. Run the Application

```fish
./mvnw spring-boot:run
```

---

## 9. Test the API

- Use Postman or curl:
  ```fish
  curl -X POST http://localhost:8080/api/persons \
    -H "Content-Type: application/json" \
    -d '{"name":"John Doe","email":"john@example.com"}'
  ```

---

## 10. Next Steps

- Expand CRUD endpoints (GET, PUT, DELETE)
- Add more fields/validation as needed
- Secure endpoints if required

---

This file documents every step, command, and best practice for your Java CRUD + Email project.
