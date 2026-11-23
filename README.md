# Spring Boot Microservices

A Spring Boot 3.3.5 and Spring Cloud 2023.0.3 project for managing employees, departments, and organizations. It uses Java 17, Maven, MySQL for persistence, and Redis for caching.

## Architecture

```mermaid
flowchart LR
    Client -->|Request a token| Auth[OAuth2 Auth Server]
    Client -->|Send the bearer token| Gateway[API Gateway]
    Gateway --> Employee[Employee Service]
    Gateway --> Department[Department Service]
    Gateway --> Organization[Organization Service]
    Employee -->|OpenFeign| Department
    Employee -->|OpenFeign| Organization
```

The gateway uses Eureka to find the three domain services and hosts their combined Swagger UI. Each domain service owns its MySQL schema. Employees reference departments and organizations by code, and Employee Service resolves those codes when building an employee response. See the [entity relationship diagram](images/ER-diagram.png).

| Module | Local port | Role |
| --- | --- | --- |
| [service-registry](service-registry/) | 8761 | Eureka service registration and discovery |
| [config-server](config-server/) | 8888 | Shared and service-specific Spring configuration |
| [auth-server](auth-server/) | 9000 | OAuth2 client credentials and signed JWTs |
| [api-gateway](api-gateway/) | 9191 | Load-balanced API routes and Swagger UI |
| [employee-service](employee-service/) | 8081 | Employee CRUD and combined employee, department, and organization responses |
| [department-service](department-service/) | 8082 | Department CRUD keyed by department code |
| [organization-service](organization-service/) | 8083 | Organization CRUD keyed by organization code |

The domain service ports in the table come from the local setup below. The checked-in Config Server settings point to a separate [Git configuration repository](https://github.com/imsupriyo/config-server).

## Run locally

Use JDK 17, Maven, MySQL on port `3306`, and Redis on port `6379`. The API examples use `curl` and `jq`. Run the Maven commands from the repository root in separate terminals.

### 1. Create the MySQL schemas

Run the following in a MySQL session. The account used by the services needs access to these schemas and permission to create and update tables.

```sql
CREATE DATABASE IF NOT EXISTS auth_db;
CREATE DATABASE IF NOT EXISTS department_db;
CREATE DATABASE IF NOT EXISTS employee_db;
CREATE DATABASE IF NOT EXISTS organization_db;
```

### 2. Start Eureka and Config Server

```sh
mvn -f service-registry/pom.xml spring-boot:run
```

In a second terminal, create local configuration for the three domain services and serve it with Config Server's native profile.

```sh
config_dir="$(mktemp -d)"

cat > "$config_dir/application.properties" <<'PROPERTIES'
spring.jpa.hibernate.ddl-auto=update
spring.boot.message=Local configuration is active
spring.cloud.bus.enabled=false
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
PROPERTIES

cat > "$config_dir/EMPLOYEE-SERVICE.properties" <<'PROPERTIES'
server.port=8081
spring.datasource.url=jdbc:mysql://localhost:3306/employee_db
PROPERTIES

cat > "$config_dir/department-service.properties" <<'PROPERTIES'
server.port=8082
spring.datasource.url=jdbc:mysql://localhost:3306/department_db
PROPERTIES

cat > "$config_dir/organization-service.properties" <<'PROPERTIES'
server.port=8083
spring.datasource.url=jdbc:mysql://localhost:3306/organization_db
PROPERTIES

SPRING_PROFILES_ACTIVE=native \
SPRING_CLOUD_CONFIG_SERVER_NATIVE_SEARCH_LOCATIONS="file:${config_dir}/" \
mvn -f config-server/pom.xml spring-boot:run
```

### 3. Start the remaining services

Set the credentials for your local MySQL account in each terminal used for Auth Server and the three domain services.

```sh
export SPRING_DATASOURCE_USERNAME='your-local-mysql-user'
export SPRING_DATASOURCE_PASSWORD='your-local-mysql-password'
```

Run each command in its own terminal, starting Auth Server first and the gateway last.

```sh
mvn -f auth-server/pom.xml spring-boot:run
mvn -f department-service/pom.xml spring-boot:run
mvn -f organization-service/pom.xml spring-boot:run
mvn -f employee-service/pom.xml spring-boot:run
mvn -f api-gateway/pom.xml spring-boot:run
```

Check that the three domain services are registered in the [Eureka dashboard](http://localhost:8761/) before calling their APIs through the gateway.

## Call the API

### Get an access token

Auth Server registers the `employee-client` OAuth2 client. When `curl` prompts for a password, enter the local client secret configured in [Auth Server's SecurityConfig](auth-server/src/main/java/com/example/auth_server/config/SecurityConfig.java).

```sh
TOKEN=$(curl -fsS --user employee-client \
  --data 'grant_type=client_credentials' \
  --data-urlencode 'scope=employee.read employee.write department.read department.write organization.read organization.write' \
  http://localhost:9000/oauth2/token | jq -er '.access_token')
```

Each service requires its `*.read` scope for GET and its `*.write` scope for POST, PUT, PATCH, and DELETE. Employee GET also needs `department.read` and `organization.read` to retrieve both related records. Its Feign clients forward the caller's bearer token. Tokens expire after 15 minutes. Request a new token after restarting Auth Server because it generates a signing key on startup.

### Create and read an employee

Create the department and organization first. Use fresh codes if you repeat the example.

```sh
GATEWAY=http://localhost:9191

api() {
  curl -fsS -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' "$@"
}

api "$GATEWAY/api/departments" --data '{
  "departmentName": "Engineering",
  "departmentDescription": "Product development",
  "departmentCode": "ENG-01"
}'

api "$GATEWAY/api/organizations" --data '{
  "organizationName": "Example Co",
  "organizationDescription": "Demo organization",
  "organizationCode": "ORG-01"
}'

EMPLOYEE_ID=$(api "$GATEWAY/api/employees" --data '{
  "firstName": "Avery",
  "lastName": "Lee",
  "email": "avery@example.com",
  "departmentCode": "ENG-01",
  "organizationCode": "ORG-01"
}' | jq -er '.id')

api "$GATEWAY/api/employees/$EMPLOYEE_ID" | jq .
```

The final response contains `employee`, `department`, and `organization` objects.

### Routes and Swagger

| Resource | Create with POST | Read, update, or delete with GET, PUT, PATCH, or DELETE |
| --- | --- | --- |
| Employee | `/api/employees` | `/api/employees/{employeeId}` |
| Department | `/api/departments` | `/api/departments/{departmentCode}` |
| Organization | `/api/organizations` | `/api/organizations/{organizationCode}` |

POST returns `201 Created`. The item operations return `200 OK` on success, with a plain-text confirmation for DELETE. Send all editable fields with PUT. For PATCH, send a JSON object with the non-null fields you want to update. When the requested record is missing, the domain service returns `404 Not Found` with a JSON body containing `timestamp`, `message`, and `details`.

Open [Swagger UI](http://localhost:9191/swagger-ui.html), select a service, and enter the JWT in **Authorize**. The gateway also serves the OpenAPI documents for [Employee](http://localhost:9191/employee/v3/api-docs), [Department](http://localhost:9191/department/v3/api-docs), and [Organization](http://localhost:9191/organization/v3/api-docs).

## Caching, retries, and tracing

- The domain services cache responses in Redis with a 10-minute TTL. An employee response includes a snapshot of its related department and organization, so those fields can lag behind changes to the source records.
- Employee Service uses Resilience4j to retry department and organization requests and return fallback data on failure. The gateway also retries GET requests to Organization Service.
- RabbitMQ supports Spring Cloud Bus configuration refresh. The local Config Server example disables Cloud Bus. To use it, start RabbitMQ on port `5672` and set `spring.cloud.bus.enabled=true` in the shared configuration.
- Micrometer and Brave report traces to Zipkin on port `9411`. Run Zipkin to view [service dependencies](images/zipkin-dependencies.png), or set `MANAGEMENT_TRACING_ENABLED=false` for the gateway and domain services when running without Zipkin.

## Build and test

Each module has its own Maven POM. For example, run the Employee Service tests with its local configuration and dependencies available.

```sh
mvn -f employee-service/pom.xml test
```

The domain modules' `@SpringBootTest` tests load the full application context and require a configured datasource.
