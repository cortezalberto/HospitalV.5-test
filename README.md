# 🏥 Sistema de Gestión Hospitalaria con JPA/Hibernate

[![Java](https://img.shields.io/badge/Java-17+-blue.svg)](https://www.oracle.com/java/)
[![Hibernate](https://img.shields.io/badge/Hibernate-6.4.4-green.svg)](https://hibernate.org/)
[![Lombok](https://img.shields.io/badge/Lombok-1.18.38-red.svg)](https://projectlombok.org/)
[![JPA](https://img.shields.io/badge/JPA-3.1.0-orange.svg)](https://jakarta.ee/specifications/persistence/)
[![Bean Validation](https://img.shields.io/badge/Bean%20Validation-3.0.2-brightgreen.svg)](https://beanvalidation.org/)
[![Logback](https://img.shields.io/badge/Logback-1.4.14-purple.svg)](https://logback.qos.ch/)
[![Tests](https://img.shields.io/badge/Tests-77%2F77%20passing-success.svg)](src/test/java)
[![Coverage](https://img.shields.io/badge/Coverage-68%25-yellow.svg)](build/reports/jacoco/test/html/index.html)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Sistema de gestión hospitalaria completo construido con **Java**, **JPA/Hibernate** y **Lombok**, implementando un modelo de dominio rico con relaciones bidireccionales, validaciones robustas, manejo unificado de excepciones, logging profesional y persistencia mediante ORM (Object-Relational Mapping).

**🆕 Actualizado con mejoras de producción** (Octubre 2025): Bean Validation, Logback, jerarquía de excepciones, suite de tests completa (100% pasando), y cobertura de código JaCoCo (68%).

---

## 📋 Tabla de Contenidos

- [Características](#-características)
- [Arquitectura del Sistema](#-arquitectura-del-sistema)
- [Tecnologías y Dependencias](#-tecnologías-y-dependencias)
- [Instalación y Configuración](#-instalación-y-configuración)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Modelo de Dominio](#-modelo-de-dominio)
- [Patrones de Diseño](#-patrones-de-diseño)
- [Base de Datos](#-base-de-datos)
- [Uso del Sistema](#-uso-del-sistema)
- [Ejemplos de Código](#-ejemplos-de-código)
- [Reglas de Negocio](#-reglas-de-negocio)
- [Testing y Cobertura](#-testing-y-cobertura)
- [Solución de Problemas](#-solución-de-problemas)
- [Mejoras Futuras](#-mejoras-futuras)
- [Contribución](#-contribución)
- [Licencia](#-licencia)

---

## 🚀 Características

### Funcionalidades Principales

✅ **Gestión de Hospitales**: Administración completa de instituciones hospitalarias con múltiples departamentos
✅ **Gestión de Departamentos**: Organización por especialidades médicas (Cardiología, Pediatría, Traumatología, etc.)
✅ **Gestión de Médicos**: Registro de profesionales con especialidades, matrículas y asignación a departamentos
✅ **Gestión de Pacientes**: Administración de pacientes con historias clínicas automáticas
✅ **Gestión de Salas**: Control de consultorios, quirófanos y salas de emergencia
✅ **Sistema de Citas**: Programación de citas médicas con validaciones de disponibilidad
✅ **Historias Clínicas**: Generación automática con diagnósticos, tratamientos y alergias
✅ **Persistencia en Base de Datos**: Almacenamiento completo usando JPA/Hibernate
✅ **Exportación/Importación CSV**: Funcionalidad para persistir citas en formato CSV

### Características Técnicas

🔧 **ORM Completo**: Mapeo objeto-relacional usando JPA 3.1 y Hibernate 6.4.4
🔧 **Bean Validation**: Framework de validación Jakarta Validation API 3.0.2 + Hibernate Validator 8.0.1
🔧 **Validaciones Robustas**: Validación de datos en constructores personalizados + anotaciones Bean Validation
🔧 **Manejo de Excepciones**: Jerarquía unificada de excepciones custom (`HospitalException` y subclases)
🔧 **Logging Profesional**: Logback con rotación de archivos, múltiples niveles y appenders configurables
🔧 **Testing Completo**: 77 tests unitarios e integración con JUnit 5, AssertJ y Mockito (100% pasando)
🔧 **Cobertura de Código**: JaCoCo configurado con 68% de cobertura (76% entidades, 75% servicios)
🔧 **Relaciones Bidireccionales**: Gestión automática de relaciones entre entidades
🔧 **Patrón Builder**: Construcción fluida de objetos con Lombok
🔧 **Inmutabilidad Controlada**: Colecciones expuestas mediante `unmodifiableList()`
🔧 **Cascade Operations**: Configuración cuidadosa de operaciones en cascada
🔧 **Lazy Loading**: Carga diferida de relaciones para optimizar rendimiento
🔧 **Base de Datos H2**: Base de datos embebida para desarrollo y testing (file-based + in-memory)

---

## 🏗️ Arquitectura del Sistema

### Diagrama de Arquitectura

```
┌─────────────────────────────────────────────────────────────┐
│                     Capa de Presentación                     │
│                        (Main.java)                           │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                    Capa de Servicio                          │
│         CitaService (interface) / CitaManager (impl)         │
│                   + Exception Hierarchy                      │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                   Capa de Dominio                            │
│  Hospital → Departamento → {Médico, Sala} → Cita            │
│  Hospital → Paciente → {Cita, HistoriaClinica}              │
│                  + Bean Validation                           │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                 Capa de Persistencia                         │
│           JPA/Hibernate + EntityManager                      │
│                  + Logback Logging                           │
└─────────────────────┬───────────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                   Base de Datos H2                           │
│   ./data/hospidb.mv.db (prod) | mem:testdb (tests)         │
└─────────────────────────────────────────────────────────────┘

                  ┌──────────────────────┐
                  │  Infraestructura     │
                  ├──────────────────────┤
                  │ • Logging (Logback)  │
                  │ • Exceptions (custom)│
                  │ • Validation (Bean)  │
                  │ • Testing (JUnit 5)  │
                  └──────────────────────┘
```

### Jerarquía del Modelo de Dominio

```
Hospital (root aggregate)
├── Departamento
│   ├── EspecialidadMedica (enum)
│   ├── Medico[]
│   │   ├── Persona (abstract base class)
│   │   ├── Matricula (@Embeddable)
│   │   └── Cita[]
│   └── Sala[]
│       └── Cita[]
└── Paciente[]
    ├── Persona (abstract base class)
    ├── HistoriaClinica (one-to-one)
    │   ├── diagnosticos[]
    │   ├── tratamientos[]
    │   └── alergias[]
    └── Cita[]
```

---

## 🛠️ Tecnologías y Dependencias

### Stack Tecnológico

| Categoría | Tecnología | Versión | Propósito |
|-----------|-----------|---------|-----------|
| **Core** | Java | 17+ | Lenguaje de programación |
| **Build** | Gradle | 8.x | Sistema de construcción |
| **ORM** | Jakarta Persistence API | 3.1.0 | Especificación JPA |
| **ORM** | Hibernate Core | 6.4.4.Final | Implementación ORM |
| **Database** | H2 Database | 2.2.224 | Base de datos embebida |
| **Utility** | Lombok | 1.18.38 | Reducción de boilerplate |
| **Validation** | Jakarta Validation API | 3.0.2 | Especificación Bean Validation |
| **Validation** | Hibernate Validator | 8.0.1.Final | Implementación Bean Validation |
| **Validation** | Expressly | 5.0.0 | EL para mensajes de validación |
| **Logging** | Logback Classic | 1.4.14 | Framework de logging |
| **Logging** | SLF4J API | 2.0.13 | Abstracción de logging |
| **Testing** | JUnit Jupiter | 5.10.0 | Framework de testing |
| **Testing** | AssertJ | 3.24.2 | Assertions fluidas |
| **Testing** | Mockito | 5.7.0 | Framework de mocking |
| **Testing** | JaCoCo | 0.8.11 | Cobertura de código |

### Dependencias Principales

```gradle
dependencies {
    // Lombok
    compileOnly 'org.projectlombok:lombok:1.18.38'
    annotationProcessor 'org.projectlombok:lombok:1.18.38'

    // JPA/Hibernate
    implementation 'jakarta.persistence:jakarta.persistence-api:3.1.0'
    implementation 'org.hibernate.orm:hibernate-core:6.4.4.Final'

    // Bean Validation
    implementation 'jakarta.validation:jakarta.validation-api:3.0.2'
    implementation 'org.hibernate.validator:hibernate-validator:8.0.1.Final'
    implementation 'org.glassfish.expressly:expressly:5.0.0'

    // Logging
    implementation 'ch.qos.logback:logback-classic:1.4.14'
    implementation 'org.slf4j:slf4j-api:2.0.13'

    // Database
    implementation 'com.h2database:h2:2.2.224'

    // Testing
    testImplementation platform('org.junit:junit-bom:5.10.0')
    testImplementation 'org.junit.jupiter:junit-jupiter'
    testImplementation 'org.assertj:assertj-core:3.24.2'
    testImplementation 'org.mockito:mockito-core:5.7.0'
    testImplementation 'org.mockito:mockito-junit-jupiter:5.7.0'
}
```

---

## 📦 Instalación y Configuración

### Requisitos Previos

- **Java JDK 17 o superior** ([Descargar](https://adoptium.net/))
- **Gradle 8.x** (incluido con wrapper)
- **IDE recomendado**: IntelliJ IDEA, Eclipse, VS Code con Extension Pack for Java

### Pasos de Instalación

#### 1. Clonar/Descargar el Proyecto

```bash
# Si está en un repositorio Git
git clone <repository-url>
cd Itegadorjpa

# O simplemente extraer el archivo ZIP descargado
```

#### 2. Verificar Java

```bash
java -version
# Debe mostrar versión 17 o superior
```

#### 3. Compilar el Proyecto

**En Windows:**
```cmd
gradlew.bat clean build
```

**En Linux/Mac:**
```bash
./gradlew clean build
```

#### 4. Ejecutar la Aplicación

**Opción A - Usando Gradle:**
```bash
# En el IDE, ejecutar Main.java directamente

# O desde línea de comandos:
```

**En Windows:**
```cmd
java -cp "build\libs\*;build\classes\java\main" org.example.Main
```

**En Linux/Mac:**
```bash
java -cp "build/libs/*:build/classes/java/main" org.example.Main
```

**Opción B - Desde el IDE:**
1. Abrir el proyecto en IntelliJ IDEA/Eclipse
2. Localizar `src/main/java/org/example/Main.java`
3. Click derecho → Run 'Main.main()'

---

## 📁 Estructura del Proyecto

```
Itegadorjpa/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/
│   │   │       └── example/
│   │   │           ├── entidades/          # Entidades del dominio
│   │   │           │   ├── Persona.java              (abstract base class)
│   │   │           │   ├── Paciente.java             (@Entity, @SuperBuilder)
│   │   │           │   ├── Medico.java               (@Entity, @SuperBuilder)
│   │   │           │   ├── Hospital.java             (@Entity, root aggregate)
│   │   │           │   ├── Departamento.java         (@Entity)
│   │   │           │   ├── Sala.java                 (@Entity)
│   │   │           │   ├── Cita.java                 (@Entity)
│   │   │           │   ├── HistoriaClinica.java      (@Entity)
│   │   │           │   ├── Matricula.java            (@Embeddable)
│   │   │           │   ├── EspecialidadMedica.java   (enum)
│   │   │           │   ├── TipoSangre.java           (enum)
│   │   │           │   └── EstadoCita.java           (enum)
│   │   │           ├── servicio/           # Capa de servicio
│   │   │           │   ├── CitaService.java          (interface)
│   │   │           │   └── CitaManager.java          (implementation)
│   │   │           ├── excepciones/        # Jerarquía de excepciones
│   │   │           │   ├── HospitalException.java    (base + CitaException inner class)
│   │   │           │   ├── ValidacionException.java
│   │   │           │   ├── EntidadNoEncontradaException.java
│   │   │           │   ├── DisponibilidadException.java
│   │   │           │   └── PersistenciaException.java
│   │   │           └── Main.java           # Punto de entrada
│   │   └── resources/
│   │       ├── META-INF/
│   │       │   └── persistence.xml         # Configuración JPA
│   │       └── logback.xml                 # Configuración Logback
│   └── test/
│       ├── java/
│       │   └── org/
│       │       └── example/
│       │           ├── entidades/          # Tests unitarios de entidades
│       │           │   ├── PersonaTest.java
│       │           │   └── HospitalTest.java
│       │           ├── servicio/           # Tests unitarios de servicios
│       │           │   └── CitaManagerTest.java
│       │           └── integracion/        # Tests de integración JPA
│       │               ├── JPAIntegrationTest.java      (base class)
│       │               ├── HospitalIntegrationTest.java
│       │               └── CitaIntegrationTest.java
│       └── resources/
│           ├── META-INF/
│           │   └── persistence.xml         # Configuración JPA para tests
│           └── logback-test.xml            # Configuración Logback para tests
├── data/                                   # Base de datos H2 (generada)
│   └── hospidb.mv.db
├── logs/                                   # Logs de aplicación (generados)
│   └── hospital-management.log             # Log rotable
├── build.gradle                            # Configuración Gradle
├── settings.gradle
├── gradlew / gradlew.bat                   # Gradle Wrapper
├── CLAUDE.md                               # Documentación para IA
└── README.md                               # Este archivo
```

---

## 🎯 Modelo de Dominio

### Entidades Principales

#### 1. **Hospital** (Agregado Raíz)

Representa la institución hospitalaria que contiene todos los departamentos y pacientes.

**Atributos:**
- `id` (Long, PK, auto-generated)
- `nombre` (String, required, max 200)
- `direccion` (String, required, max 300)
- `telefono` (String, required, max 20)

**Relaciones:**
- `departamentos` (OneToMany → Departamento, cascade ALL, orphanRemoval)
- `pacientes` (OneToMany → Paciente, cascade ALL, orphanRemoval)

**Métodos Clave:**
- `agregarDepartamento(Departamento)`: Añade departamento manteniendo bidireccionalidad
- `agregarPaciente(Paciente)`: Añade paciente manteniendo bidireccionalidad

#### 2. **Departamento**

Representa áreas especializadas del hospital (Cardiología, Pediatría, etc.).

**Atributos:**
- `id` (Long, PK, auto-generated)
- `nombre` (String, required, max 150)
- `especialidad` (EspecialidadMedica, enum, required)

**Relaciones:**
- `hospital` (ManyToOne → Hospital, lazy)
- `medicos` (OneToMany → Medico, cascade ALL, orphanRemoval)
- `salas` (OneToMany → Sala, cascade ALL, orphanRemoval)

**Métodos Clave:**
- `agregarMedico(Medico)`: Añade médico al departamento
- `crearSala(String numero, String tipo)`: Factory method para crear salas

#### 3. **Persona** (Clase Abstracta)

Clase base para `Medico` y `Paciente` con atributos comunes.

**Atributos:**
- `nombre` (String, required, max 100)
- `apellido` (String, required, max 100)
- `dni` (String, required, unique, pattern: 7-8 dígitos)
- `fechaNacimiento` (LocalDate, required)
- `tipoSangre` (TipoSangre, enum, required)

**Métodos:**
- `getNombreCompleto()`: Retorna "nombre apellido"
- `getEdad()`: Calcula edad basada en fechaNacimiento

**Validaciones:**
- DNI debe tener 7 u 8 dígitos numéricos
- Todos los campos son obligatorios

#### 4. **Medico** (extends Persona)

Profesional médico del hospital.

**Atributos Adicionales:**
- `id` (Long, PK, auto-generated)
- `matricula` (Matricula, @Embeddable, required)
- `especialidad` (EspecialidadMedica, required)

**Relaciones:**
- `departamento` (ManyToOne → Departamento, lazy)
- `citas` (OneToMany → Cita, cascade ALL, orphanRemoval)

**Validación de Matrícula:**
- Formato: `MP-XXXXX` (4-6 dígitos)
- Ejemplo válido: `MP-12345`

#### 5. **Paciente** (extends Persona)

Paciente del hospital con historia clínica.

**Atributos Adicionales:**
- `id` (Long, PK, auto-generated)
- `telefono` (String, required, max 20)
- `direccion` (String, required, max 300)

**Relaciones:**
- `hospital` (ManyToOne → Hospital, lazy)
- `historiaClinica` (OneToOne → HistoriaClinica, cascade ALL, **auto-generada**)
- `citas` (OneToMany → Cita, cascade ALL, orphanRemoval)

**⚠️ IMPORTANTE:** La HistoriaClinica se crea **automáticamente** en el constructor del Paciente. **Nunca** crear una manualmente para un paciente existente.

#### 6. **HistoriaClinica**

Historia clínica del paciente con información médica.

**Atributos:**
- `id` (Long, PK, auto-generated)
- `numeroHistoria` (String, unique, auto-generado: `HC-{DNI}-{timestamp}`)
- `fechaCreacion` (LocalDateTime, default: now)
- `diagnosticos` (List<String>, @ElementCollection)
- `tratamientos` (List<String>, @ElementCollection)
- `alergias` (List<String>, @ElementCollection)

**Relaciones:**
- `paciente` (OneToOne → Paciente, unique constraint)

**Métodos:**
- `agregarDiagnostico(String)`: Añade diagnóstico si no es vacío
- `agregarTratamiento(String)`: Añade tratamiento si no es vacío
- `agregarAlergia(String)`: Añade alergia si no es vacía

#### 7. **Sala**

Sala médica (consultorio, quirófano, emergencias).

**Atributos:**
- `id` (Long, PK, auto-generated)
- `numero` (String, unique, required, max 20)
- `tipo` (String, required, max 100)

**Relaciones:**
- `departamento` (ManyToOne → Departamento, cascade PERSIST/MERGE)
- `citas` (OneToMany → Cita, cascade ALL, orphanRemoval)

**Tipos Comunes:**
- Consultorio
- Quirófano
- Emergencias
- Sala de Observación

#### 8. **Cita**

Cita médica programada.

**Atributos:**
- `id` (Long, PK, auto-generated)
- `fechaHora` (LocalDateTime, required)
- `costo` (BigDecimal, required, precision 10, scale 2)
- `estado` (EstadoCita, default: PROGRAMADA)
- `observaciones` (String, max 1000)

**Relaciones:**
- `paciente` (ManyToOne → Paciente, cascade PERSIST/MERGE)
- `medico` (ManyToOne → Medico, cascade PERSIST/MERGE)
- `sala` (ManyToOne → Sala, cascade PERSIST/MERGE)

**Métodos:**
- `toCsvString()`: Exporta cita a formato CSV
- `fromCsvString(...)`: Importa cita desde CSV

#### 9. **Matricula** (@Embeddable)

Valor objeto para matrícula profesional del médico.

**Atributos:**
- `numero` (String, unique, required, pattern: `MP-\\d{4,6}`)

**Validación:**
- Debe seguir formato `MP-` seguido de 4-6 dígitos

### Enums del Sistema

#### **EspecialidadMedica**

```java
CARDIOLOGIA, NEUROLOGIA, PEDIATRIA, TRAUMATOLOGIA,
GINECOLOGIA, UROLOGIA, OFTALMOLOGIA, DERMATOLOGIA,
PSIQUIATRIA, MEDICINA_GENERAL, CIRUGIA_GENERAL, ANESTESIOLOGIA
```

#### **TipoSangre**

```java
A_POSITIVO("A+"), A_NEGATIVO("A-"),
B_POSITIVO("B+"), B_NEGATIVO("B-"),
AB_POSITIVO("AB+"), AB_NEGATIVO("AB-"),
O_POSITIVO("O+"), O_NEGATIVO("O-")
```

#### **EstadoCita**

```java
PROGRAMADA, EN_CURSO, COMPLETADA, CANCELADA, NO_ASISTIO
```

---

## 🎨 Patrones de Diseño

### 1. **Builder Pattern (con Lombok)**

Todas las entidades utilizan el patrón Builder para construcción fluida.

**Implementaciones:**
- **Manual Builders**: Hospital, Departamento, Sala, HistoriaClinica, Cita
- **@SuperBuilder**: Persona (base), Medico, Paciente (herencia)

**Ejemplo:**
```java
Hospital hospital = Hospital.builder()
    .nombre("Hospital Central")
    .direccion("Av. Libertador 1234")
    .telefono("011-4567-8901")
    .build();
```

### 2. **Template Method Pattern**

Persona como clase abstracta con métodos comunes implementados.

```java
public abstract class Persona {
    protected Persona(PersonaBuilder<?, ?> builder) {
        // Validaciones comunes
    }

    public String getNombreCompleto() { /* implementación común */ }
    public int getEdad() { /* implementación común */ }
}
```

### 3. **Strategy Pattern**

CitaService como interfaz con CitaManager como implementación concreta.

```java
public interface CitaService {
    Cita programarCita(...) throws CitaException;
    // ... otros métodos
}

public class CitaManager implements CitaService {
    // Implementación concreta
}
```

### 4. **Value Object Pattern**

Matricula como objeto embebido inmutable.

```java
@Embeddable
public class Matricula {
    private String numero;
    // Constructor con validación
}
```

### 5. **Repository Pattern (Implícito con JPA)**

EntityManager actúa como repositorio genérico:

```java
EntityManager em = emf.createEntityManager();
em.persist(hospital);
em.find(Paciente.class, id);
em.createQuery("SELECT p FROM Paciente p", Paciente.class).getResultList();
```

### 6. **Aggregate Pattern (DDD)**

Hospital como raíz de agregado que gestiona Departamentos y Pacientes.

### 7. **Factory Method**

Departamento tiene factory method para crear Salas:

```java
public Sala crearSala(String numero, String tipo) {
    Sala sala = Sala.builder()
        .numero(numero)
        .tipo(tipo)
        .departamento(this)
        .build();
    salas.add(sala);
    return sala;
}
```

---

## 💾 Base de Datos

### Configuración (persistence.xml)

```xml
<persistence-unit name="hospital-persistence-unit">
    <provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>

    <!-- Todas las entidades registradas -->
    <class>org.example.entidades.Persona</class>
    <class>org.example.entidades.Paciente</class>
    <!-- ... más entidades -->

    <properties>
        <!-- Base de datos H2 file-based -->
        <property name="jakarta.persistence.jdbc.url"
                  value="jdbc:h2:file:./data/hospidb;DB_CLOSE_ON_EXIT=FALSE"/>
        <property name="jakarta.persistence.jdbc.driver" value="org.h2.Driver"/>
        <property name="jakarta.persistence.jdbc.user" value="sa"/>
        <property name="jakarta.persistence.jdbc.password" value=""/>

        <!-- Configuración Hibernate -->
        <property name="hibernate.dialect" value="org.hibernate.dialect.H2Dialect"/>
        <property name="hibernate.hbm2ddl.auto" value="update"/>
        <property name="hibernate.show_sql" value="true"/>
        <property name="hibernate.format_sql" value="true"/>
    </properties>
</persistence-unit>
```

### Esquema de Base de Datos

El esquema se genera automáticamente con Hibernate (`hbm2ddl.auto = update`):

#### Tablas Principales

| Tabla | Descripción | Columnas Principales |
|-------|-------------|---------------------|
| `hospitales` | Hospitales del sistema | id, nombre, direccion, telefono |
| `departamentos` | Departamentos hospitalarios | id, nombre, especialidad, hospital_id |
| `medicos` | Médicos | id, nombre, apellido, dni, numero_matricula, especialidad, departamento_id |
| `pacientes` | Pacientes | id, nombre, apellido, dni, telefono, direccion, hospital_id |
| `salas` | Salas médicas | id, numero (unique), tipo, departamento_id |
| `citas` | Citas médicas | id, fecha_hora, costo, estado, paciente_id, medico_id, sala_id |
| `historias_clinicas` | Historias clínicas | id, numero_historia (unique), paciente_id (unique), fecha_creacion |

#### Tablas de Colecciones (@ElementCollection)

| Tabla | Descripción |
|-------|-------------|
| `diagnosticos` | Diagnósticos de historias clínicas |
| `tratamientos` | Tratamientos de historias clínicas |
| `alergias` | Alergias de historias clínicas |

### Operaciones CRUD con JPA

#### **Crear (Persist)**

```java
EntityManager em = emf.createEntityManager();
em.getTransaction().begin();

Hospital hospital = Hospital.builder()
    .nombre("Hospital Central")
    .build();

em.persist(hospital);
em.getTransaction().commit();
```

#### **Leer (Find)**

```java
// Por ID
Hospital hospital = em.find(Hospital.class, 1L);

// Con JPQL
TypedQuery<Paciente> query = em.createQuery(
    "SELECT p FROM Paciente p WHERE p.dni = :dni",
    Paciente.class
);
query.setParameter("dni", "12345678");
Paciente paciente = query.getSingleResult();
```

#### **Actualizar (Merge)**

```java
em.getTransaction().begin();
Cita cita = em.find(Cita.class, citaId);
cita.setEstado(EstadoCita.COMPLETADA);
em.merge(cita);
em.getTransaction().commit();
```

#### **Eliminar (Remove)**

```java
em.getTransaction().begin();
Paciente paciente = em.find(Paciente.class, pacienteId);
em.remove(paciente);
em.getTransaction().commit();
```

### Consultas JPQL Avanzadas

```java
// Contar por especialidad
Long count = em.createQuery(
    "SELECT COUNT(m) FROM Medico m WHERE m.especialidad = :esp",
    Long.class
)
.setParameter("esp", EspecialidadMedica.CARDIOLOGIA)
.getSingleResult();

// Ordenar por fecha
List<Cita> citas = em.createQuery(
    "SELECT c FROM Cita c ORDER BY c.fechaHora DESC",
    Cita.class
)
.getResultList();

// Join fetch para evitar N+1
List<Paciente> pacientes = em.createQuery(
    "SELECT DISTINCT p FROM Paciente p " +
    "LEFT JOIN FETCH p.citas " +
    "LEFT JOIN FETCH p.historiaClinica",
    Paciente.class
)
.getResultList();
```

### Resetear Base de Datos

Si necesitas empezar de cero:

**Windows:**
```cmd
del data\hospidb.mv.db
```

**Linux/Mac:**
```bash
rm data/hospidb.mv.db
```

Hibernate recreará el esquema en el próximo arranque.

---

## 🖥️ Uso del Sistema

### Flujo Principal (Main.java)

El archivo `Main.java` demuestra el flujo completo del sistema:

#### **1. Inicialización de EntityManager**

```java
EntityManagerFactory emf = Persistence.createEntityManagerFactory(
    "hospital-persistence-unit"
);
EntityManager em = emf.createEntityManager();
```

#### **2. Creación del Hospital y Departamentos**

```java
Hospital hospital = Hospital.builder()
    .nombre("Hospital Central")
    .direccion("Av. Libertador 1234")
    .telefono("011-4567-8901")
    .build();

Departamento cardiologia = Departamento.builder()
    .nombre("Cardiología")
    .especialidad(EspecialidadMedica.CARDIOLOGIA)
    .build();

hospital.agregarDepartamento(cardiologia);
```

#### **3. Creación de Salas**

```java
Sala salaCard101 = Sala.builder()
    .numero("CARD-101")
    .tipo("Consultorio")
    .departamento(cardiologia)
    .build();
```

#### **4. Creación de Médicos**

```java
Medico cardiologo = Medico.builder()
    .nombre("Carlos")
    .apellido("González")
    .dni("12345678")
    .fechaNacimiento(LocalDate.of(1975, 5, 15))
    .tipoSangre(TipoSangre.A_POSITIVO)
    .numeroMatricula("MP-12345")
    .especialidad(EspecialidadMedica.CARDIOLOGIA)
    .build();

cardiologia.agregarMedico(cardiologo);
```

#### **5. Creación de Pacientes**

```java
Paciente paciente = Paciente.builder()
    .nombre("María")
    .apellido("López")
    .dni("11111111")
    .fechaNacimiento(LocalDate.of(1985, 12, 5))
    .tipoSangre(TipoSangre.A_POSITIVO)
    .telefono("011-1111-1111")
    .direccion("Calle Falsa 123")
    .build();

hospital.agregarPaciente(paciente);

// Historia clínica ya está creada automáticamente
HistoriaClinica historia = paciente.getHistoriaClinica();
historia.agregarDiagnostico("Hipertensión arterial");
historia.agregarTratamiento("Enalapril 10mg");
historia.agregarAlergia("Penicilina");
```

#### **6. Programación de Citas**

```java
LocalDateTime fechaBase = LocalDateTime.now().plusDays(1);

Cita cita = Cita.builder()
    .paciente(paciente)
    .medico(cardiologo)
    .sala(salaCard101)
    .fechaHora(fechaBase.withHour(10).withMinute(0))
    .costo(new BigDecimal("150000.00"))
    .estado(EstadoCita.PROGRAMADA)
    .observaciones("Paciente con antecedentes de hipertensión")
    .build();

// Mantener relaciones bidireccionales
paciente.addCita(cita);
cardiologo.addCita(cita);
salaCard101.addCita(cita);
```

#### **7. Persistencia**

```java
em.getTransaction().begin();

em.persist(hospital);
em.persist(salaCard101);
em.persist(cardiologo);
em.persist(historia);
em.persist(cita);

em.getTransaction().commit();
```

#### **8. Consultas**

```java
// Consultar todos los hospitales
List<Hospital> hospitales = em.createQuery(
    "SELECT h FROM Hospital h",
    Hospital.class
).getResultList();

// Consultar médicos por especialidad
List<Medico> cardiologos = em.createQuery(
    "SELECT m FROM Medico m WHERE m.especialidad = :esp",
    Medico.class
)
.setParameter("esp", EspecialidadMedica.CARDIOLOGIA)
.getResultList();
```

#### **9. Actualizar Estado de Cita**

```java
em.getTransaction().begin();
Cita citaExistente = em.find(Cita.class, citaId);
citaExistente.setEstado(EstadoCita.COMPLETADA);
em.merge(citaExistente);
em.getTransaction().commit();
```

#### **10. Cerrar Recursos**

```java
em.close();
emf.close();
```

### Servicio de Gestión de Citas (CitaManager)

Para validaciones avanzadas:

```java
CitaService citaService = new CitaManager();

try {
    Cita cita = citaService.programarCita(
        paciente,
        medico,
        sala,
        fechaHora,
        costo
    );
} catch (CitaException e) {
    System.err.println("Error: " + e.getMessage());
}

// Exportar citas a CSV
citaService.guardarCitas("citas.csv");

// Importar citas desde CSV
citaService.cargarCitas("citas.csv", pacientesMap, medicosMap, salasMap);
```

---

## 📝 Ejemplos de Código

### Ejemplo 1: Crear Hospital Completo

```java
// 1. Crear hospital
Hospital hospital = Hospital.builder()
    .nombre("Hospital San José")
    .direccion("Calle Principal 100")
    .telefono("011-5555-0000")
    .build();

// 2. Crear departamento de pediatría
Departamento pediatria = Departamento.builder()
    .nombre("Pediatría")
    .especialidad(EspecialidadMedica.PEDIATRIA)
    .build();

hospital.agregarDepartamento(pediatria);

// 3. Crear sala pediátrica
Sala salaPed = pediatria.crearSala("PED-101", "Consultorio");

// 4. Crear pediatra
Medico pediatra = Medico.builder()
    .nombre("Ana")
    .apellido("Martínez")
    .dni("23456789")
    .fechaNacimiento(LocalDate.of(1980, 8, 22))
    .tipoSangre(TipoSangre.O_NEGATIVO)
    .numeroMatricula("MP-23456")
    .especialidad(EspecialidadMedica.PEDIATRIA)
    .build();

pediatria.agregarMedico(pediatra);

// 5. Crear paciente pediátrico
Paciente niño = Paciente.builder()
    .nombre("Pedro")
    .apellido("García")
    .dni("44444444")
    .fechaNacimiento(LocalDate.of(2015, 6, 15))
    .tipoSangre(TipoSangre.O_POSITIVO)
    .telefono("011-2222-2222")
    .direccion("Av. Siempreviva 456")
    .build();

hospital.agregarPaciente(niño);

// 6. Añadir información a historia clínica
niño.getHistoriaClinica().agregarDiagnostico("Vacunación pendiente");
niño.getHistoriaClinica().agregarTratamiento("Esquema de vacunación completo");

// 7. Programar cita
Cita citaPediatrica = Cita.builder()
    .paciente(niño)
    .medico(pediatra)
    .sala(salaPed)
    .fechaHora(LocalDateTime.now().plusDays(3).withHour(14).withMinute(0))
    .costo(new BigDecimal("50000.00"))
    .estado(EstadoCita.PROGRAMADA)
    .observaciones("Control de rutina")
    .build();

niño.addCita(citaPediatrica);
pediatra.addCita(citaPediatrica);
salaPed.addCita(citaPediatrica);

// 8. Persistir todo
EntityManager em = emf.createEntityManager();
em.getTransaction().begin();
em.persist(hospital);
em.persist(salaPed);
em.persist(pediatra);
em.persist(niño.getHistoriaClinica());
em.persist(citaPediatrica);
em.getTransaction().commit();
```

### Ejemplo 2: Consultas JPQL

```java
// Obtener todos los pacientes de un hospital
List<Paciente> pacientesHospital = em.createQuery(
    "SELECT p FROM Paciente p WHERE p.hospital.id = :hospitalId",
    Paciente.class
)
.setParameter("hospitalId", 1L)
.getResultList();

// Obtener citas de un médico en un rango de fechas
List<Cita> citasMedico = em.createQuery(
    "SELECT c FROM Cita c " +
    "WHERE c.medico.dni = :dni " +
    "AND c.fechaHora BETWEEN :inicio AND :fin",
    Cita.class
)
.setParameter("dni", "12345678")
.setParameter("inicio", LocalDateTime.now())
.setParameter("fin", LocalDateTime.now().plusDays(7))
.getResultList();

// Contar pacientes por tipo de sangre
Map<TipoSangre, Long> estadisticas = new HashMap<>();
for (TipoSangre tipo : TipoSangre.values()) {
    Long count = em.createQuery(
        "SELECT COUNT(p) FROM Paciente p WHERE p.tipoSangre = :tipo",
        Long.class
    )
    .setParameter("tipo", tipo)
    .getSingleResult();
    estadisticas.put(tipo, count);
}

// Obtener salas disponibles de un departamento
List<Sala> salasDisponibles = em.createQuery(
    "SELECT s FROM Sala s " +
    "WHERE s.departamento.id = :deptId " +
    "AND s.id NOT IN (" +
    "  SELECT c.sala.id FROM Cita c " +
    "  WHERE c.fechaHora BETWEEN :inicio AND :fin " +
    "  AND c.estado != 'CANCELADA'" +
    ")",
    Sala.class
)
.setParameter("deptId", departamentoId)
.setParameter("inicio", fecha.minusHours(2))
.setParameter("fin", fecha.plusHours(2))
.getResultList();
```

### Ejemplo 3: Actualización en Batch

```java
em.getTransaction().begin();

// Cancelar todas las citas de un día específico
int updated = em.createQuery(
    "UPDATE Cita c " +
    "SET c.estado = :nuevoEstado " +
    "WHERE DATE(c.fechaHora) = :fecha " +
    "AND c.estado = :estadoActual"
)
.setParameter("nuevoEstado", EstadoCita.CANCELADA)
.setParameter("fecha", LocalDate.of(2025, 10, 15))
.setParameter("estadoActual", EstadoCita.PROGRAMADA)
.executeUpdate();

em.getTransaction().commit();

System.out.println("Citas canceladas: " + updated);
```

---

## ⚖️ Reglas de Negocio

### Validaciones de Citas

El `CitaManager` implementa las siguientes reglas:

#### 1. **Validación Temporal**
```java
if (fechaHora.isBefore(LocalDateTime.now())) {
    throw new CitaException("No se puede programar una cita en el pasado.");
}
```

#### 2. **Validación de Costo**
```java
if (costo.compareTo(BigDecimal.ZERO) <= 0) {
    throw new CitaException("El costo debe ser mayor que cero.");
}
```

#### 3. **Compatibilidad Especialidad-Departamento**
```java
if (!medico.getEspecialidad().equals(sala.getDepartamento().getEspecialidad())) {
    throw new CitaException(
        "La especialidad del médico no coincide con el departamento de la sala."
    );
}
```

#### 4. **Disponibilidad del Médico**
- Buffer de 2 horas entre citas
- Un médico no puede tener dos citas con menos de 2 horas de diferencia

```java
private boolean esMedicoDisponible(Medico medico, LocalDateTime fechaHora) {
    List<Cita> citasExistentes = citasPorMedico.get(medico);
    if (citasExistentes != null) {
        for (Cita citaExistente : citasExistentes) {
            if (Math.abs(citaExistente.getFechaHora().compareTo(fechaHora)) < 2) {
                return false;
            }
        }
    }
    return true;
}
```

#### 5. **Disponibilidad de la Sala**
- Misma lógica que médicos: buffer de 2 horas

### Validaciones de Entidades

#### **DNI**
- Debe tener 7 u 8 dígitos numéricos
- Único en el sistema

#### **Matrícula Médica**
- Formato: `MP-XXXXX` (4-6 dígitos después del guion)
- Única en el sistema

#### **Número de Historia Clínica**
- Auto-generado: `HC-{DNI}-{timestamp}`
- Único en el sistema

#### **Relaciones Bidireccionales**
- Al agregar un Departamento a un Hospital, automáticamente se establece `departamento.hospital`
- Al agregar un Paciente a un Hospital, automáticamente se establece `paciente.hospital`
- Similar para todas las relaciones bidireccionales

---

## 🚨 Manejo de Excepciones

### Jerarquía de Excepciones Custom

El proyecto implementa una jerarquía unificada de excepciones bajo `org.example.excepciones`:

```
HospitalException (RuntimeException)
├── ValidacionException
│   └── Errores de validación (soporta múltiples mensajes)
├── EntidadNoEncontradaException
│   └── Entidad no encontrada (incluye tipo e identificador)
├── DisponibilidadException
│   └── Conflictos de disponibilidad (médico/sala ocupados)
├── PersistenciaException
│   └── Errores de base de datos/JPA
└── CitaException
    └── Violaciones de reglas de negocio de citas
```

### Uso de Excepciones

#### **ValidacionException** - Errores de Validación

```java
// Un solo error
throw new ValidacionException("DNI debe tener 7-8 dígitos");

// Múltiples errores
List<String> errores = Arrays.asList(
    "DNI debe tener 7-8 dígitos",
    "Nombre no puede estar vacío",
    "Fecha de nacimiento es obligatoria"
);
throw new ValidacionException(errores);

// Acceder a errores
catch (ValidacionException e) {
    List<String> errores = e.getErroresValidacion();
    errores.forEach(System.out::println);
}
```

#### **EntidadNoEncontradaException** - Búsquedas Fallidas

```java
// Al no encontrar una entidad
String dni = "12345678";
Paciente paciente = buscarPorDNI(dni);
if (paciente == null) {
    throw new EntidadNoEncontradaException("Paciente", dni);
}

// El mensaje generado será:
// "Paciente con identificador '12345678' no encontrado"

// Acceder a información
catch (EntidadNoEncontradaException e) {
    String tipo = e.getTipoEntidad();      // "Paciente"
    Object id = e.getIdentificador();      // "12345678"
}
```

#### **DisponibilidadException** - Conflictos de Recursos

```java
// Cuando un médico no está disponible
throw new DisponibilidadException(
    "Médico",                          // Tipo de recurso
    medico.getDni(),                   // Identificador
    fechaHora                          // Fecha/hora del conflicto
);

// Mensaje personalizado
throw new DisponibilidadException(
    "La sala CARD-101 está ocupada el 2025-10-15 a las 10:00"
);
```

#### **PersistenciaException** - Errores de Base de Datos

```java
try {
    em.persist(entidad);
    em.getTransaction().commit();
} catch (PersistenceException e) {
    throw new PersistenciaException(
        "Error al persistir " + entidad.getClass().getSimpleName(),
        e
    );
}
```

#### **CitaException** - Reglas de Negocio de Citas

```java
// Fecha en el pasado
if (fechaHora.isBefore(LocalDateTime.now())) {
    throw new CitaException("No se puede programar una cita en el pasado");
}

// Costo inválido
if (costo.compareTo(BigDecimal.ZERO) <= 0) {
    throw new CitaException("El costo debe ser mayor que cero");
}

// Especialidad incompatible
if (!medico.getEspecialidad().equals(sala.getDepartamento().getEspecialidad())) {
    throw new CitaException(
        "La especialidad del médico no coincide con el departamento de la sala"
    );
}
```

### Manejo Global de Excepciones

```java
try {
    // Operaciones del sistema
    citaManager.programarCita(paciente, medico, sala, fecha, costo);

} catch (ValidacionException e) {
    // Errores de validación de datos
    System.err.println("Errores de validación:");
    e.getErroresValidacion().forEach(error ->
        System.err.println("  - " + error)
    );

} catch (EntidadNoEncontradaException e) {
    // Entidad no existe
    System.err.printf("No se encontró %s con ID: %s%n",
        e.getTipoEntidad(), e.getIdentificador());

} catch (DisponibilidadException e) {
    // Recurso no disponible
    System.err.println("Recurso no disponible: " + e.getMessage());

} catch (PersistenciaException e) {
    // Error de base de datos
    System.err.println("Error de persistencia: " + e.getMessage());
    logger.error("Error de BD", e.getCause());

} catch (HospitalException e) {
    // Cualquier otra excepción del sistema
    System.err.println("Error del sistema: " + e.getMessage());
}
```

---

## 📝 Logging con Logback

### Configuración

El proyecto usa **Logback** como framework de logging profesional, configurado en `src/main/resources/logback.xml`:

#### **Appenders Configurados**

1. **Console Appender**
   - Salida a stdout
   - Patrón: `HH:mm:ss.SSS [thread] LEVEL logger - message`
   - Usado en desarrollo

2. **File Appender (Rolling)**
   - Archivo: `logs/hospital-management.log`
   - Rotación diaria automática
   - Retención: 30 días
   - Tamaño máximo total: 1GB
   - Patrón: `yyyy-MM-dd HH:mm:ss.SSS [thread] LEVEL logger - message`

#### **Niveles de Log Configurados**

```xml
<!-- Configuración en logback.xml -->

<!-- Aplicación -->
<logger name="org.example" level="INFO"/>

<!-- Hibernate SQL (queries) -->
<logger name="org.hibernate.SQL" level="DEBUG"/>

<!-- Hibernate Parameter Binding -->
<logger name="org.hibernate.type.descriptor.sql.BasicBinder" level="TRACE"/>

<!-- Hibernate General -->
<logger name="org.hibernate" level="WARN"/>

<!-- Root Logger -->
<root level="INFO">
    <appender-ref ref="CONSOLE"/>
    <appender-ref ref="FILE"/>
</root>
```

### Uso en Código

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CitaManager implements CitaService {
    private static final Logger logger = LoggerFactory.getLogger(CitaManager.class);

    @Override
    public Cita programarCita(Paciente paciente, Medico medico, Sala sala,
                             LocalDateTime fechaHora, BigDecimal costo)
                             throws CitaException {
        logger.info("Programando cita para paciente DNI: {}", paciente.getDni());

        try {
            validarCita(paciente, medico, sala, fechaHora, costo);
            Cita cita = crearCita(paciente, medico, sala, fechaHora, costo);

            logger.info("Cita programada exitosamente - ID: {}, Fecha: {}",
                       cita.getId(), fechaHora);
            return cita;

        } catch (CitaException e) {
            logger.warn("Falló programación de cita: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            logger.error("Error inesperado al programar cita", e);
            throw new CitaException("Error interno al programar cita", e);
        }
    }
}
```

### Ver SQL Queries en Logs

Para ver las consultas SQL ejecutadas por Hibernate, el nivel DEBUG ya está configurado:

```
10:15:23.456 [main] DEBUG org.hibernate.SQL -
    select
        h1_0.id,
        h1_0.direccion,
        h1_0.nombre,
        h1_0.telefono
    from
        hospitales h1_0
    where
        h1_0.id=?

10:15:23.458 [main] TRACE o.h.t.d.s.BasicBinder - binding parameter [1] as [BIGINT] - [1]
```

### Logging en Tests

Para tests, existe una configuración separada en `src/test/resources/logback-test.xml`:

```xml
<!-- Configuración minimalista para tests -->
<logger name="org.example" level="DEBUG"/>
<logger name="org.hibernate" level="WARN"/>  <!-- Sin SQL logs -->

<root level="WARN">
    <appender-ref ref="CONSOLE"/>
</root>
```

### Archivos de Log

Los logs se almacenan en:
```
logs/
├── hospital-management.log                    # Log actual
├── hospital-management.2025-10-15.log        # Rotación diaria
├── hospital-management.2025-10-14.log
└── ...
```

### Best Practices de Logging

```java
// ✅ CORRECTO - Usar placeholders
logger.info("Paciente {} agendó cita con médico {}",
           paciente.getDni(), medico.getDni());

// ❌ INCORRECTO - Concatenación de strings
logger.info("Paciente " + paciente.getDni() + " agendó cita");

// ✅ CORRECTO - Log de excepciones con causa
logger.error("Error al persistir cita", exception);

// ✅ CORRECTO - Niveles apropiados
logger.trace("Detalle muy específico");  // Solo en debug profundo
logger.debug("Información de desarrollo");
logger.info("Eventos importantes del flujo");
logger.warn("Situaciones anómalas recuperables");
logger.error("Errores que requieren atención");

// ✅ CORRECTO - Verificar nivel antes de operaciones costosas
if (logger.isDebugEnabled()) {
    logger.debug("Estado completo: {}", objetoComplejo.toDetailedString());
}
```

---

## 🧪 Testing

### Estado Actual

✅ **77+ tests implementados** organizados en **tests unitarios** y **tests de integración**.

### Estructura de Tests

El proyecto incluye una suite de testing completa con tres frameworks principales:
- **JUnit 5** (Jupiter): Framework de testing
- **AssertJ**: Assertions fluidas y expresivas
- **Mockito**: Mocking para tests unitarios

#### **Tests Unitarios** (`src/test/java/org/example/entidades` y `servicio`)

| Clase de Test | Tests | Cobertura |
|--------------|-------|-----------|
| **PersonaTest** | 20+ | Validación DNI (7-8 dígitos), nombre/apellido, edad, tipo sangre |
| **HospitalTest** | 20+ | Construcción, relaciones bidireccionales, Aggregate Root, listas inmutables |
| **CitaManagerTest** | 15+ | Programación citas, validaciones de negocio, disponibilidad, parámetros |

#### **Tests de Integración** (`src/test/java/org/example/integracion`)

| Clase de Test | Tests | Cobertura |
|--------------|-------|-----------|
| **JPAIntegrationTest** | - | Clase base con EntityManager setup y helpers de transacciones |
| **HospitalIntegrationTest** | 15+ | Persistencia completa, cascadas JPA, consultas JPQL, restricciones UNIQUE |
| **CitaIntegrationTest** | 15+ | Persistencia de citas con relaciones, JPQL por paciente/médico/sala/estado, agregaciones |

### Configuración de Testing

**Persistence Unit para Tests** (`src/test/resources/META-INF/persistence.xml`):
```xml
<persistence-unit name="hospital-test-persistence-unit">
    <!-- H2 in-memory database -->
    <property name="jakarta.persistence.jdbc.url"
              value="jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1"/>
    <property name="hibernate.hbm2ddl.auto" value="create-drop"/>
</persistence-unit>
```

**Logging para Tests** (`src/test/resources/logback-test.xml`):
- Nivel WARN para minimizar salida durante tests
- Hibernate en WARN (sin SQL logs)

### Ejemplos de Tests Implementados

#### 1. **Test Unitario de Validación (PersonaTest)**

```java
@Test
@DisplayName("Debe aceptar DNI válido de 8 dígitos")
void debeAceptarDNI8Digitos() {
    assertThatNoException().isThrownBy(() ->
        Medico.builder()
            .nombre("Juan")
            .apellido("Pérez")
            .dni("12345678")
            .fechaNacimiento(LocalDate.of(1980, 1, 1))
            .tipoSangre(TipoSangre.O_POSITIVO)
            .numeroMatricula("MP-12345")
            .especialidad(EspecialidadMedica.CARDIOLOGIA)
            .build()
    );
}

@Test
@DisplayName("Debe rechazar DNI con menos de 7 dígitos")
void debeRechazarDNIMenosDe7Digitos() {
    assertThatThrownBy(() ->
        Medico.builder()
            .dni("123456")  // Inválido
            .build()
    ).isInstanceOf(IllegalArgumentException.class)
      .hasMessageContaining("DNI");
}
```

#### 2. **Test Unitario de Relaciones Bidireccionales (HospitalTest)**

```java
@Test
@DisplayName("Debe mantener relación bidireccional al agregar departamento")
void debeMantenerRelacionBidireccionalAlAgregarDepartamento() {
    Departamento depto = Departamento.builder()
        .nombre("Pediatría")
        .especialidad(EspecialidadMedica.PEDIATRIA)
        .build();

    hospital.agregarDepartamento(depto);

    assertThat(depto.getHospital()).isEqualTo(hospital);
    assertThat(hospital.getDepartamentos()).contains(depto);
}
```

#### 3. **Test Unitario de Reglas de Negocio (CitaManagerTest)**

```java
@Test
@DisplayName("Debe rechazar cita con fecha en el pasado")
void debeRechazarCitaConFechaEnElPasado() {
    LocalDateTime fechaPasada = LocalDateTime.now().minusDays(1);
    BigDecimal costo = new BigDecimal("1500.00");

    assertThatThrownBy(() ->
        citaManager.programarCita(paciente, medico, sala, fechaPasada, costo)
    ).isInstanceOf(CitaException.class)
      .hasMessageContaining("pasado");
}

@Test
@DisplayName("Debe detectar médico no disponible")
void debeDetectarMedicoNoDisponible() throws CitaException {
    LocalDateTime fecha = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);

    // Primera cita a las 10:00
    citaManager.programarCita(paciente, medico, sala, fecha, new BigDecimal("1500"));

    // Intentar cita a las 10:30 (dentro del buffer de 2 horas)
    assertThatThrownBy(() ->
        citaManager.programarCita(otroPaciente, medico, otraSala,
                                 fecha.plusMinutes(30), new BigDecimal("1500"))
    ).isInstanceOf(CitaException.class)
      .hasMessageContaining("médico")
      .hasMessageContaining("disponible");
}
```

#### 4. **Test de Integración JPA (HospitalIntegrationTest)**

```java
@Test
@DisplayName("Debe persistir hospital con departamentos")
void debePersistirHospitalConDepartamentos() {
    Hospital hospital = Hospital.builder()
        .nombre("Hospital San Juan")
        .direccion("Calle 123")
        .telefono("3519876543")
        .build();

    Departamento depto = Departamento.builder()
        .nombre("Cardiología")
        .especialidad(EspecialidadMedica.CARDIOLOGIA)
        .build();

    hospital.agregarDepartamento(depto);

    executeInTransaction(() -> em.persist(hospital));

    assertThat(hospital.getId()).isNotNull();
    assertThat(depto.getId()).isNotNull();

    clearPersistenceContext();

    Hospital hospitalRecuperado = em.find(Hospital.class, hospital.getId());
    assertThat(hospitalRecuperado.getDepartamentos()).hasSize(1);
    assertThat(hospitalRecuperado.getDepartamentos().get(0).getNombre())
        .isEqualTo("Cardiología");
}
```

#### 5. **Test de Consultas JPQL (CitaIntegrationTest)**

```java
@Test
@DisplayName("Debe buscar citas por paciente")
void debeBuscarCitasPorPaciente() throws CitaException {
    // Crear 2 citas para el mismo paciente
    LocalDateTime fecha1 = LocalDateTime.now().plusDays(1);
    LocalDateTime fecha2 = LocalDateTime.now().plusDays(5);
    BigDecimal costo = new BigDecimal("1500.00");

    Cita cita1 = Cita.builder()
        .paciente(paciente)
        .medico(medico)
        .sala(sala)
        .fechaHora(fecha1)
        .costo(costo)
        .estado(EstadoCita.PROGRAMADA)
        .build();

    Cita cita2 = Cita.builder()
        .paciente(paciente)
        .medico(medico)
        .sala(sala)
        .fechaHora(fecha2)
        .costo(costo)
        .estado(EstadoCita.PROGRAMADA)
        .build();

    executeInTransaction(() -> {
        em.persist(cita1);
        em.persist(cita2);
    });

    clearPersistenceContext();

    List<Cita> citas = em.createQuery(
        "SELECT c FROM Cita c WHERE c.paciente.dni = :dni", Cita.class)
        .setParameter("dni", "87654321")
        .getResultList();

    assertThat(citas).hasSize(2);
}
```

### Ejecutar Tests

```bash
# Todos los tests
./gradlew test

# Test específico
./gradlew test --tests PersonaTest
./gradlew test --tests HospitalIntegrationTest

# Test anidado específico
./gradlew test --tests "CitaManagerTest\$ProgramacionCitasTest"

# Con reporte detallado
./gradlew test --info

# Generar reporte HTML
./gradlew test
# Ver en: build/reports/tests/test/index.html
```

---

## 🧪 Testing y Cobertura

### Resumen de Tests

El proyecto cuenta con una **suite completa de tests** que garantiza la calidad y correcto funcionamiento del sistema:

| Categoría | Tests | Estado | Cobertura |
|-----------|-------|--------|-----------|
| **Tests Unitarios** | 54 | ✅ 100% pasando | 75-76% |
| **Tests de Integración** | 23 | ✅ 100% pasando | 70-75% |
| **TOTAL** | **77** | **✅ 100% pasando** | **68% global** |

### Estructura de Tests

#### Tests Unitarios (54 tests)

**PersonaTest** (19 tests)
- Validación de DNI (7-8 dígitos numéricos)
- Validación de nombre y apellido (no vacíos)
- Cálculo de edad a partir de fecha de nacimiento
- Validación de tipo de sangre
- Manejo de excepciones por datos inválidos

**HospitalTest** (19 tests)
- Construcción de hospital con builder pattern
- Relaciones bidireccionales (Hospital ↔ Departamento, Hospital ↔ Paciente)
- Patrón Aggregate Root
- Colecciones inmutables (`Collections.unmodifiableList()`)
- Métodos `agregarX()` sin duplicación

**CitaManagerTest** (16 tests)
- Programación de citas con validaciones
- Reglas de negocio (fecha futura, costo > 0, especialidad coincidente)
- Verificación de disponibilidad de médicos (buffer de 2 horas)
- Verificación de disponibilidad de salas (buffer de 2 horas)
- Validación de parámetros nulos

#### Tests de Integración (23 tests)

**HospitalIntegrationTest** (12 tests)
- Persistencia básica de entidades con JPA
- Operaciones en cascada (CascadeType.ALL)
- Consultas JPQL (SELECT, WHERE, JOIN, COUNT)
- Actualizaciones de entidades
- Validación de constraints únicos (DNI)

**CitaIntegrationTest** (11 tests)
- Persistencia de citas con todas sus relaciones
- Consultas JPQL por paciente, médico, sala
- Agregaciones (COUNT, AVG, SUM de costos)
- Estado de citas (PROGRAMADA, EN_CURSO, COMPLETADA, etc.)

### Comandos de Testing

#### Ejecutar todos los tests
```bash
./gradlew test
# Output: 77 tests completed, 77 passed
```

#### Ejecutar test específico por clase
```bash
./gradlew test --tests PersonaTest
./gradlew test --tests CitaManagerTest
./gradlew test --tests HospitalIntegrationTest
```

#### Ejecutar test específico por método
```bash
./gradlew test --tests "PersonaTest.debeAceptarDNI8Digitos"
./gradlew test --tests "CitaManagerTest\$ProgramacionCitasTest.debeProgramarCitaValidaCorrectamente"
```

#### Generar reporte de cobertura con JaCoCo
```bash
./gradlew test jacocoTestReport

# Reportes generados:
# - HTML: build/reports/jacoco/test/html/index.html
# - XML:  build/reports/jacoco/test/jacocoTestReport.xml
```

### Métricas de Cobertura (JaCoCo)

#### Cobertura por Paquete

| Paquete | Instrucciones | Ramas | Líneas | Métodos | Clases |
|---------|---------------|-------|--------|---------|---------|
| **org.example.entidades** | 76% | 55% | 80% | 89% | 100% |
| **org.example.servicio** | 75% | 81% | 76% | 85% | 100% |
| **org.example.excepciones** | 2% | 0% | 5% | 6% | 20% |
| **TOTAL** | **68%** | **61%** | **71%** | **78%** | **82%** |

#### Desglose Detallado

**Alta Cobertura (>70%)**:
- ✅ `Hospital.java` - Relaciones bidireccionales, aggregate root
- ✅ `Persona.java` - Validaciones DNI, nombre, apellido
- ✅ `Paciente.java` - Builder pattern, HistoriaClinica automática
- ✅ `Medico.java` - Especialidades, matrículas
- ✅ `Cita.java` - Estados, validaciones
- ✅ `CitaManager.java` - Lógica de negocio completa

**Cobertura Media (50-70%)**:
- ⚠️ `Departamento.java` - Métodos factory, relaciones
- ⚠️ `Sala.java` - Builder manual
- ⚠️ `HistoriaClinica.java` - Listas de diagnósticos/tratamientos

**Baja Cobertura (<10%)**:
- ❌ `org.example.excepciones.*` - Excepciones usadas pero no testeadas directamente
- ❌ Enums (excluidos: `EspecialidadMedica`, `EstadoCita`, `TipoSangre`)
- ❌ `Main.java` (excluido: clase de demostración)

### Configuración de JaCoCo

```gradle
plugins {
    id 'java'
    id 'jacoco'
}

jacoco {
    toolVersion = "0.8.11"
}

test {
    useJUnitPlatform()
    finalizedBy jacocoTestReport
}

jacocoTestReport {
    dependsOn test

    reports {
        xml.required = true   // Para CI/CD
        html.required = true  // Para visualización local
    }

    afterEvaluate {
        classDirectories.setFrom(files(classDirectories.files.collect {
            fileTree(dir: it, exclude: [
                '**/Main.class',
                '**/EspecialidadMedica.class',
                '**/EstadoCita.class',
                '**/TipoSangre.class'
            ])
        }))
    }
}
```

### Tests de Integración - Configuración

**Clase Base: JPAIntegrationTest**
```java
@BeforeAll
static void setupClass() {
    emf = Persistence.createEntityManagerFactory("hospital-test-persistence-unit");
}

@BeforeEach
void setup() {
    em = emf.createEntityManager();
}

@AfterEach
void tearDown() {
    if (em != null && em.isOpen()) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
        cleanDatabase(); // ← Limpieza automática entre tests
        em.close();
    }
}

private void cleanDatabase() {
    // Orden crítico: primero tablas con FK, luego tablas padre
    em.createQuery("DELETE FROM Cita").executeUpdate();
    em.createQuery("DELETE FROM HistoriaClinica").executeUpdate();
    em.createQuery("DELETE FROM Paciente").executeUpdate();
    em.createQuery("DELETE FROM Medico").executeUpdate();
    em.createQuery("DELETE FROM Sala").executeUpdate();
    em.createQuery("DELETE FROM Departamento").executeUpdate();
    em.createQuery("DELETE FROM Hospital").executeUpdate();
}
```

**Persistence Unit de Tests** (`src/test/resources/META-INF/persistence.xml`):
```xml
<persistence-unit name="hospital-test-persistence-unit">
    <properties>
        <property name="jakarta.persistence.jdbc.url"
                  value="jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1"/>
        <property name="hibernate.hbm2ddl.auto" value="create-drop"/>
        <property name="hibernate.show_sql" value="false"/>
    </properties>
</persistence-unit>
```

### Correcciones Recientes (Sprint 5)

#### HU-044: Relaciones Bidireccionales
- **Problema**: Duplicación de entidades en colecciones
- **Solución**: Método `agregarX()` delega a `setX()` (única fuente de verdad)
- **Impacto**: HospitalTest completamente funcional

#### HU-045: Campos Requeridos en Paciente
- **Problema**: NullPointerException por falta de `telefono` y `direccion`
- **Solución**: Agregados 17 campos faltantes en tests
- **Impacto**: De 44% a 82% tests pasando

#### HU-046: Limpieza de Base de Datos entre Tests
- **Problema**: ConstraintViolationException por DNI duplicado
- **Solución**: Método `cleanDatabase()` en `@AfterEach`
- **Impacto**: De 82% a 97.4% tests pasando

#### HU-047: Buffer de Tiempo en CitaManager
- **Problema**: `compareTo()` retorna -1/0/1, no diferencia de horas
- **Solución**: Usar `Duration.between().toHours()`
- **Impacto**: De 97.4% a 98.7% tests pasando

#### HU-048: Test de DNI Duplicado
- **Problema**: Esperaba excepción de Hibernate, H2 lanza su propia excepción
- **Solución**: Esperar `JdbcSQLIntegrityConstraintViolationException`
- **Impacto**: De 98.7% a **100% tests pasando** ✅

#### HU-049: JaCoCo para Cobertura
- **Logro**: Configuración completa con reportes HTML/XML
- **Resultado**: 68% cobertura global, métricas detalladas por paquete

### Próximos Pasos - Testing

1. **Mejorar Cobertura de Excepciones**: Agregar tests directos para `org.example.excepciones` (actualmente 2%)
2. **Aumentar Cobertura de Ramas**: De 61% actual a objetivo 75%
3. **Tests de Mutación**: Integrar PIT Mutation Testing
4. **CI/CD**: Configurar GitHub Actions con reportes de cobertura automáticos
5. **Tests de Performance**: JMeter/Gatling para carga

---

## 🔧 Solución de Problemas

### Problema 1: Error de Compilación con Lombok

**Síntoma:**
```
cannot find symbol: method builder()
```

**Solución:**
1. Verificar que Lombok esté instalado en el IDE
2. IntelliJ IDEA: Instalar plugin "Lombok" desde Marketplace
3. Eclipse: Ejecutar `java -jar lombok.jar` y seleccionar Eclipse
4. Habilitar "Annotation Processing" en configuración del IDE

### Problema 2: NullPointerException al añadir Cita

**Síntoma:**
```
NullPointerException en Paciente.addCita()
```

**Causa:**
Cuando se usa `@SuperBuilder` con `@Builder.Default`, las colecciones no se inicializan correctamente con constructores personalizados.

**Solución:**
Inicializar explícitamente en el constructor:

```java
protected Paciente(PacienteBuilder<?, ?> builder) {
    super(builder);
    this.citas = new ArrayList<>();  // ← IMPORTANTE
    // ... resto del constructor
}
```

### Problema 3: Constraint Violation en HistoriaClinica

**Síntoma:**
```
Unique index or primary key violation: "UNIQUE_INDEX_PACIENTE_ID"
```

**Causa:**
Intentar crear manualmente una HistoriaClinica para un Paciente que ya tiene una.

**Solución:**
**NUNCA** crear HistoriaClinica manualmente:

```java
// ❌ INCORRECTO
HistoriaClinica historia = HistoriaClinica.builder()
    .paciente(paciente)
    .build();

// ✅ CORRECTO
HistoriaClinica historia = paciente.getHistoriaClinica();
historia.agregarDiagnostico("...");
```

### Problema 4: LazyInitializationException

**Síntoma:**
```
org.hibernate.LazyInitializationException:
could not initialize proxy - no Session
```

**Causa:**
Intentar acceder a relaciones lazy fuera de una transacción/sesión.

**Solución A - Join Fetch:**
```java
List<Paciente> pacientes = em.createQuery(
    "SELECT DISTINCT p FROM Paciente p " +
    "LEFT JOIN FETCH p.citas",
    Paciente.class
).getResultList();
```

**Solución B - Eager Loading (usar con precaución):**
```java
@OneToMany(mappedBy = "paciente", fetch = FetchType.EAGER)
private List<Cita> citas;
```

### Problema 5: Base de Datos Corrupta

**Síntoma:**
Errores extraños de persistencia, tablas no encontradas, etc.

**Solución:**
Resetear la base de datos:

```bash
# Windows
del data\hospidb.mv.db
gradlew.bat clean build

# Linux/Mac
rm data/hospidb.mv.db
./gradlew clean build
```

### Problema 6: Conflicto de Versiones de Lombok

**Síntoma:**
```
cannot find symbol: class SuperBuilder
```

**Solución:**
Verificar versión de Lombok en `build.gradle`:

```gradle
dependencies {
    compileOnly 'org.projectlombok:lombok:1.18.38'
    annotationProcessor 'org.projectlombok:lombok:1.18.38'
}
```

Y forzar rebuild:
```bash
./gradlew clean build --refresh-dependencies
```

### Problema 7: Constraint Violation - DNI Duplicado

**Síntoma:**
```
Unique index or primary key violation: "PUBLIC.CONSTRAINT_INDEX_DNI"
```

**Causa:**
Intentar ejecutar `Main.java` múltiples veces sin resetear la base de datos. Dado que `Persona` usa `@MappedSuperclass`, cada tabla hija (`medicos`, `pacientes`) tiene su propio constraint UNIQUE sobre el DNI.

**Solución A - Main.java es Idempotente (Recomendado):**

El código actual de `Main.java` **ya incluye verificación de datos existentes**:

```java
// Main.java verifica si el hospital ya existe
Long hospitalCount = em.createQuery(
    "SELECT COUNT(h) FROM Hospital h WHERE h.nombre = :nombre",
    Long.class)
    .setParameter("nombre", "Hospital Central")
    .getSingleResult();

if (hospitalCount > 0) {
    System.out.println("⚠️ Los datos ya existen en la base de datos. Saltando inicialización.\n");
    em.getTransaction().commit();
    return;
}
```

Esto permite ejecutar `Main.java` múltiples veces sin errores:
- **Primera ejecución**: Inserta todos los datos de ejemplo
- **Ejecuciones posteriores**: Detecta datos existentes y salta la inicialización

**Solución B - Resetear Base de Datos:**

Si necesitas reiniciar con datos frescos:

```bash
# Windows
del data\hospidb.mv.db

# Linux/Mac
rm data/hospidb.mv.db
```

Luego ejecuta `Main.java` nuevamente para recrear los datos.

**Nota Importante:**
El constraint UNIQUE del DNI es **por tabla** (no global). Un DNI puede existir en `medicos` Y en `pacientes` simultáneamente, aunque esto no es recomendable en un sistema real.

---

## 🚀 Mejoras Futuras

### Corto Plazo (Completado ✅)

- [x] **Tests Unitarios Completos**: ✅ Implementados 77 tests con JUnit 5, AssertJ y Mockito (100% pasando)
- [x] **Tests de Integración**: ✅ Suite completa con H2 in-memory database
- [x] **Cobertura de Código**: ✅ JaCoCo configurado (68% overall, 76% entidades, 75% servicios)
- [x] **Validación con Bean Validation**: ✅ Jakarta Validation API + Hibernate Validator 8.0.1
- [x] **Logging Mejorado**: ✅ Logback con rotación de archivos y configuración profesional
- [x] **Manejo de Excepciones**: ✅ Jerarquía unificada bajo `org.example.excepciones`
- [x] **Correcciones Críticas**: ✅ Relaciones bidireccionales, buffer de tiempo, limpieza de BD entre tests

### Medio Plazo

- [ ] **API REST**: Exponer funcionalidad mediante Spring Boot REST API
- [ ] **Autenticación**: Sistema de usuarios (médicos, administradores, recepcionistas)
- [ ] **Reportes**: Generación de reportes en PDF (iText/JasperReports)
- [ ] **Notificaciones**: Sistema de recordatorios de citas (email/SMS)
- [ ] **Búsqueda Avanzada**: Búsqueda de pacientes, médicos, citas por múltiples criterios
- [ ] **Dashboard**: Panel de control con estadísticas

### Largo Plazo

- [ ] **Microservicios**: Dividir en servicios independientes
  - Servicio de Pacientes
  - Servicio de Citas
  - Servicio de Médicos
  - Servicio de Facturación
- [ ] **Migración a PostgreSQL/MySQL**: Base de datos de producción
- [ ] **Contenedorización**: Docker y Docker Compose
- [ ] **CI/CD**: Pipeline automatizado (GitHub Actions/Jenkins)
- [ ] **Frontend Web**: Aplicación React/Angular/Vue
- [ ] **App Móvil**: Android/iOS para pacientes y médicos
- [ ] **Integración con Sistemas Externos**:
  - Laboratorios
  - Farmacias
  - Obras sociales/seguros médicos
  - Sistema de facturación electrónica

### Optimizaciones

- [ ] **Cache**: Implementar cache de segundo nivel (Ehcache/Redis)
- [ ] **Paginación**: Añadir paginación a consultas grandes
- [ ] **Índices de Base de Datos**: Optimizar queries con índices
- [ ] **Connection Pooling**: HikariCP para pool de conexiones
- [ ] **DTOs**: Separar entidades JPA de objetos de transferencia

---

## 👥 Contribución

### Cómo Contribuir

1. **Fork** el repositorio
2. Crear una **rama** para tu feature (`git checkout -b feature/AmazingFeature`)
3. **Commit** tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. **Push** a la rama (`git push origin feature/AmazingFeature`)
5. Abrir un **Pull Request**

### Guía de Estilo

- **Código en español**: Nombres de clases, métodos y variables en español (dominio del negocio)
- **Comentarios en español**: Documentación y comentarios en español
- **Convenciones Java**: Seguir convenciones estándar de Java
  - CamelCase para clases: `Hospital`, `Paciente`
  - camelCase para métodos y variables: `getNombreCompleto()`, `fechaNacimiento`
  - UPPER_CASE para constantes: `CARDIOLOGIA`, `A_POSITIVO`
- **Lombok**: Usar anotaciones de Lombok para reducir boilerplate
- **Validaciones**: Siempre validar en constructores
- **Tests**: Cada nueva feature debe incluir tests

### Reporte de Bugs

Por favor incluir:
- Versión de Java
- Versión del proyecto
- Pasos para reproducir
- Comportamiento esperado vs actual
- Stack trace completo

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Ver archivo `LICENSE` para más detalles.

```
MIT License

Copyright (c) 2025 [Tu Nombre/Organización]

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 📞 Contacto y Soporte

### Autor

**Los Cortez Development Team**

### Recursos Adicionales

- **Documentación JPA**: https://jakarta.ee/specifications/persistence/
- **Hibernate Documentation**: https://hibernate.org/orm/documentation/
- **Lombok Documentation**: https://projectlombok.org/features/
- **H2 Database**: https://www.h2database.com/

---

## 🙏 Agradecimientos

- **Jakarta EE Community** por la especificación JPA
- **Hibernate Team** por el excelente ORM
- **Project Lombok** por simplificar el desarrollo Java
- **H2 Database** por una base de datos embebida potente

---

<div align="center">

**⭐ Si este proyecto te fue útil, considera darle una estrella ⭐**

*Desarrollado con ❤️ por Los Cortez Development Team*

</div>