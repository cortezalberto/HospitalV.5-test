# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Hospital Management System built with Java, JPA/Hibernate, and Lombok. It's a Gradle-based project that models hospital operations including departments, doctors (médicos), patients (pacientes), appointments (citas), and medical rooms (salas).

**Recent Enhancements** (2025-10):
- ✅ Bean Validation framework (Jakarta Validation API + Hibernate Validator)
- ✅ Logback logging with file rotation and configurable levels
- ✅ Unified exception hierarchy (`org.example.excepciones`)
- ✅ Comprehensive test suite: 77 unit and integration tests (100% passing)
- ✅ JaCoCo test coverage reporting (68% overall coverage)
- ✅ UTF-8 encoding configured for all Java compilation

## Build and Run Commands

**Note**: On Windows, use `gradlew.bat` instead of `./gradlew`

### Build the project
```bash
./gradlew build
```

### Run the application
The project doesn't have the Gradle application plugin configured. To run:
1. Build: `./gradlew build`
2. Run Main class directly from your IDE, or
3. Use: `java -cp "build/libs/*:build/classes/java/main" org.example.Main` (Unix)
4. Use: `java -cp "build\libs\*;build\classes\java\main" org.example.Main` (Windows)

### Clean and rebuild
```bash
./gradlew clean build
```

### Run tests
```bash
./gradlew test
```

### Run a single test class
```bash
./gradlew test --tests PersonaTest
./gradlew test --tests HospitalIntegrationTest
```

### Run a specific test method
```bash
./gradlew test --tests "PersonaTest.debeAceptarDNI8Digitos"
./gradlew test --tests "CitaManagerTest$ProgramacionCitasTest.debeProgramarCitaValidaCorrectamente"
```

### Generate JavaDoc
```bash
./gradlew javadoc
# Output: build/docs/javadoc/index.html
```

### Generate test coverage report
```bash
./gradlew test jacocoTestReport
# HTML report: build/reports/jacoco/test/html/index.html
# XML report: build/reports/jacoco/test/jacocoTestReport.xml
```

## Architecture

### Domain Model Hierarchy

The system uses a rich domain model with bidirectional relationships managed carefully to maintain consistency:

- **Hospital**: Root entity containing departments and patients
- **Departamento**: Represents medical departments (Cardiología, Pediatría, Traumatología), each tied to a specific `EspecialidadMedica`
- **Persona**: Abstract base class for both `Medico` and `Paciente`, containing common attributes (nombre, apellido, dni, fechaNacimiento, tipoSangre)
- **Medico**: Extends Persona, has an `EspecialidadMedica` and belongs to a `Departamento`
- **Paciente**: Extends Persona, has `HistoriaClinica`, belongs to a `Hospital`, and has a list of `Cita`
- **Sala**: Medical rooms tied to a `Departamento`, used for appointments
- **Cita**: Represents appointments linking `Paciente`, `Medico`, and `Sala` with validation rules

### Key Design Patterns

1. **Builder Pattern**: All entities use Lombok's `@Builder` or `@SuperBuilder` with custom constructors for validation
2. **Bidirectional Relationships**: Managed through helper methods (e.g., `setHospital()` in Departamento updates both sides)
3. **Service Layer**: `CitaManager` implements `CitaService` interface for appointment management
4. **Immutability**: Most entity fields are `final` with controlled mutability through specific setters

### Important Business Rules

1. **Cita Validation** (in CitaManager:62-69):
   - Appointments cannot be scheduled in the past
   - Cost must be greater than zero
   - Doctor's specialty must match the department of the assigned room
   - Doctors and rooms must be available (2-hour buffer between appointments)

2. **Relationship Consistency**:
   - When adding entities to collections, bidirectional relationships are automatically maintained
   - Use provided methods like `agregarDepartamento()`, `agregarMedico()`, `agregarPaciente()` instead of direct list manipulation

3. **Data Persistence**:
   - Citas can be persisted to/loaded from CSV files
   - CSV format: `dniPaciente,dniMedico,numeroSala,fechaHora,costo,estado,observaciones`

### Package Structure

- `org.example.entidades`: Domain entities (Hospital, Paciente, Medico, Cita, Sala, Departamento, Persona, HistoriaClinica)
- `org.example.servicio`: Service layer (CitaManager, CitaService interface)
- `org.example.excepciones`: Exception hierarchy (HospitalException with CitaException as inner class, ValidacionException, EntidadNoEncontradaException, DisponibilidadException, PersistenciaException)
- `org.example.integracion`: Integration test base classes (JPAIntegrationTest)
- `org.example.Main`: Demonstration application showing system usage

## Dependencies

### Core Dependencies
- **Lombok 1.18.38**: Reduces boilerplate with @Builder, @Getter, @ToString, @SuperBuilder
- **Jakarta Persistence API 3.1.0**: JPA specification
- **Hibernate Core 6.4.4.Final**: ORM implementation with full JPA support
- **H2 Database 2.2.224**: File-based database (stored in `./data/hospidb`)

### Validation
- **Jakarta Validation API 3.0.2**: Bean Validation specification
- **Hibernate Validator 8.0.1.Final**: Bean Validation implementation
- **Expressly 5.0.0**: EL implementation for validation messages

### Logging
- **Logback Classic 1.4.14**: Logging framework (replaces slf4j-simple)
- **SLF4J API 2.0.13**: Logging facade

### Testing
- **JUnit Jupiter 5.10.0**: Testing framework with 77 tests implemented (100% passing)
- **AssertJ 3.24.2**: Fluent assertions for tests
- **Mockito 5.7.0**: Mocking framework for unit tests
- **JaCoCo 0.8.11**: Code coverage tool (68% overall coverage)

## Working with JPA/Hibernate

The project is fully configured with JPA/Hibernate and uses an H2 file-based database:
- **Configuration file**: `src/main/resources/META-INF/persistence.xml`
- **Persistence unit name**: `hospital-persistence-unit` (used in Main.java:18)
- **Database**: File-based H2 at `./data/hospidb` (jdbc:h2:file:./data/hospidb;DB_CLOSE_ON_EXIT=FALSE)
- **Schema management**: Hibernate auto-updates schema (`hibernate.hbm2ddl.auto = update`)
- **SQL logging**: Enabled with formatting (`hibernate.show_sql = true`, `hibernate.format_sql = true`)
- All entities are explicitly registered in persistence.xml and annotated with JPA annotations
- Main.java demonstrates full CRUD operations: persist, query with JPQL, update, and statistics

## Code Conventions

- **UTF-8 encoding**: The project is configured to use UTF-8 for all Java compilation (`tasks.withType(JavaCompile) { options.encoding = 'UTF-8' }`)
- Entity validation happens in custom constructors, not Lombok-generated ones
- Collections exposed via `Collections.unmodifiableList()` to prevent external modification
- Internal mutable collections accessed through package-private `getInternal*()` methods for bidirectional relationship management
- Spanish naming for domain concepts (médico, sala, cita, paciente, etc.)
- BigDecimal used for monetary values (costo)
- LocalDate/LocalDateTime for temporal data
- Warning symbols in JavaDoc: ⚠️ IMPORTANTE, ⚠️ CRÍTICO

### Lombok Best Practices

- **Manual builders with collections**: When using manual builder classes (not Lombok's `@Builder`), DO NOT use `@Builder.Default` on collection fields. Instead, initialize collections in the constructor. Using `@Builder.Default` with manual builders causes compilation errors (`cannot find symbol: method $default$fieldName()`).
  - Example: `Sala`, `Departamento`, `Hospital`, and `HistoriaClinica` use manual builders and initialize collections in their constructors
- **@SuperBuilder with collections**: When using Lombok's `@SuperBuilder` (like `Paciente` and `Medico`), `@lombok.Builder.Default` on collection fields does NOT work with custom constructors. You MUST explicitly initialize collections in the custom constructor to avoid `NullPointerException`.
  - **CRITICAL**: Both `Paciente.java:48` and `Medico.java:47` explicitly initialize `this.citas = new ArrayList<>()` in their custom constructors, even though the field has `@lombok.Builder.Default`. Without this explicit initialization, calling `addCita()` will throw `NullPointerException`.
  - Pattern to follow:
    ```java
    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
    @lombok.Builder.Default
    private List<Cita> citas = new ArrayList<>();

    protected Paciente(PacienteBuilder<?, ?> builder) {
        super(builder);
        this.citas = new ArrayList<>();  // REQUIRED with @SuperBuilder
        // ... rest of initialization
    }
    ```
- **Custom setters**: When implementing custom setter logic for bidirectional relationships, do not use `@Setter` on the field level to avoid conflicts. Use `@Setter` only at class level or on specific fields without custom implementations

## JPA Cascade Configuration

The project uses careful cascade configuration to handle entity persistence:

- **Cita entity**: Uses `CascadeType.PERSIST` and `MERGE` on ManyToOne relationships to Paciente, Medico, and Sala. This ensures referenced entities are persisted when a Cita is persisted.
- **Sala entity**: Uses `CascadeType.PERSIST` and `MERGE` on the ManyToOne relationship to Departamento
- **Hospital entity**: Uses `CascadeType.ALL` on OneToMany relationships to Departamento and Paciente, making Hospital the root aggregate
- **Departamento entity**: Uses `CascadeType.ALL` on OneToMany relationships to Medico and Sala
- **HistoriaClinica generation**: Automatically created when a Paciente is built (see `Paciente.java:48-50`), with unique `numeroHistoria` using format `HC-{DNI}-{timestamp}`. The relationship is `@OneToOne` with `unique = true` constraint on `paciente_id` in the database.

**Important**:
- When persisting Cita entities, ensure all referenced entities (Paciente, Medico, Sala, Departamento) are either already persisted or will be persisted through cascade operations.
- **Never manually create HistoriaClinica for existing Pacientes**: Each Paciente automatically gets a HistoriaClinica in its constructor. Use `paciente.getHistoriaClinica()` to access and populate it. Creating additional HistoriaClinica instances will violate the `UNIQUE` constraint on `paciente_id`. See `Main.java:176-189` for correct usage pattern.

## Common JPQL Queries

The Main.java file demonstrates several JPQL query patterns:
- Basic entity queries: `SELECT h FROM Hospital h`
- Filtering with WHERE: `SELECT m FROM Medico m WHERE m.especialidad = :esp`
- Ordering results: `SELECT c FROM Cita c ORDER BY c.fechaHora`
- Aggregation: `SELECT COUNT(p) FROM Paciente p`
- Named parameters: Use `:paramName` syntax with `setParameter()`

## Database Management

**Resetting the database**: If you encounter constraint violations or need to start fresh, delete the H2 database file:
```bash
# Windows
del data\hospidb.mv.db

# Unix/Linux
rm data/hospidb.mv.db
```

Hibernate will recreate the schema on next run based on entity annotations.

### DNI Unique Constraint and Main.java Idempotency

**IMPORTANT**: The DNI field has a UNIQUE constraint in both `medicos` and `pacientes` tables. Since `Persona` uses `@MappedSuperclass`, each subclass table has its own DNI constraint (not a global constraint across both tables).

**Main.java is idempotent** (as of latest changes): The initialization method checks if "Hospital Central" already exists before inserting data. This prevents constraint violations when running Main.java multiple times:

```java
// Verifies if data already exists
Long hospitalCount = em.createQuery("SELECT COUNT(h) FROM Hospital h WHERE h.nombre = :nombre", Long.class)
        .setParameter("nombre", "Hospital Central")
        .getSingleResult();

if (hospitalCount > 0) {
    System.out.println("⚠️ Los datos ya existen en la base de datos. Saltando inicialización.\n");
    em.getTransaction().commit();
    return;
}
```

This means:
- **First run**: Inserts all sample data (hospital, departments, doctors, patients, appointments)
- **Subsequent runs**: Skips initialization if data exists, avoiding DNI constraint violations
- **To reset data**: Delete the database file and run again

## Documentation Resources

This project has extensive professional documentation:

### Core Documentation Files

- **README.md**: Comprehensive project documentation (~1000 lines)
  - Complete installation guide for Windows/Linux/Mac
  - Architecture diagrams (ASCII art)
  - Full domain model explanation with examples
  - 7 design patterns documented (Builder, Template Method, Strategy, etc.)
  - Database schema and JPA configuration
  - 3 complete code examples
  - Business rules and validations
  - Troubleshooting guide (6 common problems)
  - Roadmap for future improvements

- **HISTORIAS_DE_USUARIO.md**: User Stories documentation (~2000 lines)
  - 30 detailed User Stories organized in 8 Epics
  - Acceptance criteria for each story
  - Acceptance tests in Gherkin format (Given/When/Then)
  - Technical notes with code references
  - Traceability matrix linking stories to code
  - Definition of Done (DoD)

- **COMENTARIOS_APLICADOS.md**: JavaDoc guide
  - Templates for documenting all entity types
  - Best practices for professional JavaDoc
  - List of files to document following Hospital.java pattern
  - Instructions for generating JavaDoc HTML

### Example Reference Implementation

**Hospital.java** serves as the reference for code documentation standards:
- ~200 lines of professional JavaDoc comments
- Complete class-level documentation with examples
- Field documentation with JPA details
- Method documentation with @param, @return, @throws
- Inline comments explaining complex logic
- Cross-references to related classes and User Stories
- Warnings for critical patterns (⚠️ IMPORTANTE, ⚠️ CRÍTICO)

All other entities should follow the same documentation pattern.

## Critical Architecture Patterns

### Aggregate Root Pattern (DDD)

**Hospital** is the Aggregate Root:
- Controls access to Departamento and Paciente
- All modifications go through Hospital methods
- Ensures consistency of the entire aggregate
- Uses cascade operations (CascadeType.ALL) to propagate changes

### Bidirectional Relationship Management

**CRITICAL PATTERN**: All bidirectional relationships use helper methods to maintain consistency.

**⚠️ IMPORTANT**: The `agregarX()` methods should NOT add to the collection directly. Instead, they delegate to the `setX()` method which handles both sides of the relationship. This prevents duplicate entries.

**CORRECT IMPLEMENTATION** (as of latest fix):

```java
// In Hospital
public void agregarDepartamento(Departamento departamento) {
    if (departamento != null && !departamentos.contains(departamento)) {
        // setHospital() handles adding to the collection
        departamento.setHospital(this);  // ← Delegates to setter
    }
}

public void agregarPaciente(Paciente paciente) {
    if (paciente != null && !pacientes.contains(paciente)) {
        // setHospital() handles adding to the collection
        paciente.setHospital(this);  // ← Delegates to setter
    }
}

// In Departamento
public void setHospital(Hospital hospital) {
    if (this.hospital != hospital) {
        if (this.hospital != null) {
            this.hospital.getInternalDepartamentos().remove(this);
        }
        this.hospital = hospital;
        if (hospital != null) {
            hospital.getInternalDepartamentos().add(this);  // ← Adds to collection here
        }
    }
}
```

**Why this pattern?**
- Prevents duplicate entries (was causing tests to fail with duplicated departments/patients)
- Single source of truth: `setX()` method manages both sides of the relationship
- Calling `agregarX()` followed by `setX()` would previously add the entity twice

**Key points**:
- NEVER manipulate collections directly (use `agregarX()` methods)
- `agregarX()` methods should ONLY call `setX()`, not add to collections directly
- `setX()` methods handle all collection manipulation via `getInternalX()` methods
- `getInternalX()` methods are package-private for bidirectional consistency only
- Public getters return `Collections.unmodifiableList()` to prevent external modification

### Automatic HistoriaClinica Creation

**⚠️ CRITICAL**: HistoriaClinica is created automatically in Paciente constructor:

```java
// In Paciente.java:48-50
protected Paciente(PacienteBuilder<?, ?> builder) {
    super(builder);
    this.citas = new ArrayList<>();
    this.historiaClinica = HistoriaClinica.builder()  // ← AUTO-CREATED
        .paciente(this)
        .build();
}
```

**NEVER** create HistoriaClinica manually for existing patients:
```java
// ✅ CORRECT
HistoriaClinica historia = paciente.getHistoriaClinica();
historia.agregarDiagnostico("Hipertensión arterial");

// ❌ WRONG - Will cause UNIQUE constraint violation
HistoriaClinica nuevaHistoria = HistoriaClinica.builder()
    .paciente(paciente)  // ← ERROR: paciente already has one
    .build();
```

### Collection Initialization with @SuperBuilder

**⚠️ CRITICAL BUG PATTERN**: When using `@SuperBuilder` with `@Builder.Default` on collection fields and custom constructors, collections are NOT automatically initialized. You MUST initialize them explicitly:

```java
// In Paciente.java and Medico.java
@OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
@lombok.Builder.Default  // ← This alone is NOT enough!
private List<Cita> citas = new ArrayList<>();

protected Paciente(PacienteBuilder<?, ?> builder) {
    super(builder);
    this.citas = new ArrayList<>();  // ← REQUIRED! Without this = NullPointerException
    // ...
}
```

This affects: `Paciente.java:48` and `Medico.java:47`

## Exception Hierarchy

The project uses a unified exception hierarchy under `org.example.excepciones`:

```
HospitalException (RuntimeException)
├── ValidacionException - Validation errors (supports multiple error messages)
├── EntidadNoEncontradaException - Entity not found (includes entity type and identifier)
├── DisponibilidadException - Resource availability conflicts (médico/sala occupied)
├── PersistenciaException - Database/JPA errors
└── CitaException - Cita-specific business rule violations (inner class of HospitalException)
```

### Usage Examples
```java
// Validation error with multiple messages
throw new ValidacionException(Arrays.asList(
    "DNI debe tener 7-8 dígitos",
    "Nombre no puede estar vacío"
));

// Entity not found
throw new EntidadNoEncontradaException("Paciente", "12345678");

// Availability conflict
throw new DisponibilidadException("Médico", "12345678", fechaHora);

// Wrapping JPA exceptions
try {
    em.persist(entity);
} catch (PersistenceException e) {
    throw new PersistenciaException("Error al persistir entidad", e);
}
```

All custom exceptions extend `HospitalException` (RuntimeException), allowing unified error handling.

## User Stories to Code Mapping

Key User Stories (HU) and their implementations:

| HU | Description | Main Classes | Key Methods |
|----|-------------|--------------|-------------|
| HU-001 | Register Hospital | Hospital | builder(), validarString() |
| HU-003 | Associate Department | Hospital, Departamento | agregarDepartamento(), setHospital() |
| HU-007 | Register Doctor | Medico, Matricula | builder(), validarMatricula() |
| HU-010 | Register Patient | Paciente, HistoriaClinica | builder() + auto-create HC |
| HU-016 | Schedule Appointment | Cita, CitaManager | programarCita(), validarCita() |
| HU-023-025 | Clinical History | HistoriaClinica | agregarDiagnostico/Tratamiento/Alergia() |

See HISTORIAS_DE_USUARIO.md for complete traceability matrix.

## Validation Rules Reference

### DNI Validation (Persona.java:59-65)
- Must be 7 or 8 numeric digits
- Pattern: `\\d{7,8}`
- Must be unique across all Personas (Medico and Paciente)

### Matricula Validation (Matricula.java:24-30)
- Format: `MP-` followed by 4-6 digits
- Pattern: `MP-\\d{4,6}`
- Example: `MP-12345`
- Must be unique across all Medicos

### Cita Validation (CitaManager.java:62-69)
1. **Temporal**: `fechaHora` cannot be in the past
2. **Cost**: `costo` must be > 0
3. **Specialty Match**: `medico.especialidad == sala.departamento.especialidad`
4. **Doctor Availability**: No other citas within ±2 hours (uses `Duration.between()` for calculation)
5. **Room Availability**: No other citas within ±2 hours (uses `Duration.between()` for calculation)

**⚠️ IMPORTANT**: Buffer time calculation uses `java.time.Duration.between()`, NOT `LocalDateTime.compareTo()`. The `compareTo()` method returns -1/0/1, not hour differences.

### String Validation (Common Pattern)
All String fields use this pattern:
```java
private String validarString(String valor, String mensajeError) {
    Objects.requireNonNull(valor, mensajeError);
    if (valor.trim().isEmpty()) {
        throw new IllegalArgumentException(mensajeError);
    }
    return valor;
}
```

## Testing

### Test Structure
The project has comprehensive test coverage with 77+ tests across unit and integration categories:

**Unit Tests** (using JUnit 5 + AssertJ + Mockito):
- `PersonaTest`: DNI validation, nombre/apellido validation, edad calculation, tipo sangre
- `HospitalTest`: Construction, bidirectional relationships, aggregate root pattern, immutable collections
- `CitaManagerTest`: Cita scheduling, business rule validation, availability checks, parameter validation

**Integration Tests** (using H2 in-memory database):
- `JPAIntegrationTest`: Base class providing EntityManager setup and transaction helpers
- `HospitalIntegrationTest`: Persistence, cascades, JPQL queries, updates, constraint validation
- `CitaIntegrationTest`: Cita persistence with relationships, JPQL queries, aggregations

### Running Tests
```bash
# All tests
./gradlew test

# Single test class
./gradlew test --tests CitaManagerTest

# Specific nested test class
./gradlew test --tests "CitaManagerTest\$ProgramacionCitasTest"

# With detailed output
./gradlew test --info
```

### Test Configuration
- **Main persistence unit**: `hospital-persistence-unit` (file-based H2)
- **Test persistence unit**: `hospital-test-persistence-unit` (in-memory H2)
- Test database recreated on each test run (`hibernate.hbm2ddl.auto = create-drop`)
- Logging minimized during tests (see `src/test/resources/logback-test.xml`)

### Test Status (as of latest run)
- **Total tests**: 77
- **Passing**: 77 (100%) ✅
- **Failing**: 0

**All test suites passing**:
- ✅ PersonaTest: 19 tests (DNI validation, edad calculation, tipo sangre)
- ✅ HospitalTest: 19 tests (bidirectional relationships, aggregate root)
- ✅ CitaManagerTest: 16 tests (business rules, availability checks)
- ✅ HospitalIntegrationTest: 12 tests (JPA persistence, cascades, JPQL)
- ✅ CitaIntegrationTest: 11 tests (cita persistence, queries)

**Recent fixes**:
- Fixed buffer time calculation in CitaManager (now uses `Duration.between()` instead of `compareTo()`)
- Fixed DNI duplicate test to expect `JdbcSQLIntegrityConstraintViolationException` from H2
- Added database cleanup in `JPAIntegrationTest.tearDown()` to prevent DNI constraint violations between tests
- Fixed bidirectional relationship duplication in Hospital entity

## Common Pitfalls to Avoid

1. **❌ Direct collection manipulation**:
   ```java
   hospital.getDepartamentos().add(depto);  // ❌ Throws UnsupportedOperationException
   hospital.agregarDepartamento(depto);     // ✅ Correct
   ```

2. **❌ Manual HistoriaClinica creation**:
   ```java
   HistoriaClinica hc = HistoriaClinica.builder()...  // ❌ Use getHistoriaClinica()
   ```

3. **❌ Forgetting collection initialization in @SuperBuilder**:
   ```java
   protected Paciente(PacienteBuilder<?, ?> builder) {
       super(builder);
       // Missing: this.citas = new ArrayList<>();  ❌ NullPointerException!
   }
   ```

4. **❌ Using @Builder.Default with manual builders**:
   ```java
   @Builder.Default  // ❌ Causes compilation error with manual builders
   private List<Sala> salas = new ArrayList<>();
   ```

5. **❌ Not checking entity persistence before creating Citas**:
   - All referenced entities (Paciente, Medico, Sala) must be persisted first
   - Or rely on cascade operations

6. **❌ Creating Sala with piso field or using setDepartamento()**:
   ```java
   // ❌ WRONG - piso doesn't exist
   Sala sala = Sala.builder().numero("101").piso(1).build();

   // ❌ WRONG - no setDepartamento() method
   sala.setDepartamento(departamento);

   // ✅ CORRECT
   Sala sala = Sala.builder()
       .numero("101")
       .tipo("Consultorio")
       .departamento(departamento)
       .build();
   ```

7. **❌ Using non-existent EstadoCita values**:
   ```java
   // ❌ WRONG - CONFIRMADA doesn't exist
   cita.setEstado(EstadoCita.CONFIRMADA);

   // ✅ CORRECT - Available states
   cita.setEstado(EstadoCita.PROGRAMADA);    // Initial state
   cita.setEstado(EstadoCita.EN_CURSO);      // During appointment
   cita.setEstado(EstadoCita.COMPLETADA);    // Finished
   cita.setEstado(EstadoCita.CANCELADA);     // Cancelled
   cita.setEstado(EstadoCita.NO_ASISTIO);    // No-show
   ```

8. **❌ Creating Paciente without required fields telefono and direccion**:
   ```java
   // ❌ WRONG - Missing telefono and direccion
   Paciente paciente = Paciente.builder()
       .nombre("Juan")
       .apellido("Pérez")
       .dni("12345678")
       .fechaNacimiento(LocalDate.of(1980, 5, 15))
       .tipoSangre(TipoSangre.O_POSITIVO)
       .build();  // ← Will throw NullPointerException

   // ✅ CORRECT - Include all required fields
   Paciente paciente = Paciente.builder()
       .nombre("Juan")
       .apellido("Pérez")
       .dni("12345678")
       .fechaNacimiento(LocalDate.of(1980, 5, 15))
       .tipoSangre(TipoSangre.O_POSITIVO)
       .telefono("011-1234-5678")      // ← Required
       .direccion("Av. Principal 123")  // ← Required
       .build();
   ```

## Logging Configuration

The project uses **Logback** for logging (configured in `src/main/resources/logback.xml`):

- **Console appender**: Outputs to stdout with pattern `HH:mm:ss.SSS [thread] LEVEL logger - message`
- **File appender**: Rotates daily, keeps 30 days, max 1GB total in `logs/hospital-management.log`
- **Application logger**: `org.example` at INFO level
- **Hibernate SQL**: DEBUG level for `org.hibernate.SQL`, TRACE for parameter binding
- **Test logging**: Minimized in `src/test/resources/logback-test.xml` (WARN level)

### Viewing SQL Queries
SQL queries are logged at DEBUG level. To see them:
```xml
<logger name="org.hibernate.SQL" level="DEBUG"/>
<logger name="org.hibernate.type.descriptor.sql.BasicBinder" level="TRACE"/>
```

## Sala Entity Special Notes

**⚠️ IMPORTANT**: The `Sala` entity has specific construction requirements:

```java
// Sala has NO piso field, only numero and tipo
Sala sala = Sala.builder()
    .numero("101")           // String identifier (e.g., "101", "S-201")
    .tipo("Consultorio")     // Type: Consultorio, Quirófano, etc.
    .departamento(depto)     // MUST be set in builder (no setDepartamento())
    .build();
```

**Key differences from other entities**:
- No `piso` field exists in Sala
- No public `setDepartamento()` method - must be set during construction
- The `departamento` relationship is immutable after creation
- Uses manual builder (not Lombok `@Builder`)

## Test Coverage

The project uses **JaCoCo 0.8.11** for code coverage analysis.

### Overall Coverage: 68%

| Package | Coverage | Details |
|---------|----------|---------|
| **org.example.entidades** | 76% | Entities well covered (Hospital, Persona, Paciente, Medico, Cita) |
| **org.example.servicio** | 75% | CitaManager business logic thoroughly tested |
| **org.example.excepciones** | 2% | Exception classes used but not directly tested |

### Coverage Breakdown
- **Instructions**: 68% (1,085 of 1,576)
- **Branches**: 61% (69 of 112)
- **Lines**: 71% (289 of 406)
- **Methods**: 78% (94 of 121)
- **Classes**: 82% (18 of 22)

### Excluded from Coverage
The following are intentionally excluded from coverage reports:
- `Main.class` - Demo application
- `EspecialidadMedica.class` - Enum
- `EstadoCita.class` - Enum
- `TipoSangre.class` - Enum

### Generating Coverage Reports
```bash
./gradlew test jacocoTestReport
# View HTML report at: build/reports/jacoco/test/html/index.html
```

The HTML report shows line-by-line coverage with green (covered) and red (not covered) highlighting.

## Quick Reference

**Need to understand a business rule?** → Check HISTORIAS_DE_USUARIO.md
**Need code examples?** → Check README.md "Ejemplos de Código" section
**Need to document code?** → Follow Hospital.java pattern (see COMENTARIOS_APLICADOS.md)
**Need to understand JPA relationships?** → Check README.md "Base de Datos" section
**Hit a common problem?** → Check README.md "Solución de Problemas" section
**Need test coverage metrics?** → Run `./gradlew test jacocoTestReport` and open `build/reports/jacoco/test/html/index.html`