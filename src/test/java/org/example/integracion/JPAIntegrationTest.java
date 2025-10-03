package org.example.integracion;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;

/**
 * Clase base para tests de integración JPA.
 * Configura EntityManager con base de datos H2 en memoria.
 */
public abstract class JPAIntegrationTest {

    protected static EntityManagerFactory emf;
    protected EntityManager em;

    @BeforeAll
    static void setupClass() {
        emf = Persistence.createEntityManagerFactory("hospital-test-persistence-unit");
    }

    @AfterAll
    static void tearDownClass() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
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
            // Limpiar todas las tablas para evitar conflictos de DNI entre tests
            cleanDatabase();
            em.close();
        }
    }

    /**
     * Limpia todas las tablas de la base de datos.
     * Necesario porque EntityManagerFactory es estático y la BD se comparte entre tests.
     */
    private void cleanDatabase() {
        try {
            em.getTransaction().begin();
            // Orden importante: eliminar primero las tablas con FK
            em.createQuery("DELETE FROM Cita").executeUpdate();
            em.createQuery("DELETE FROM HistoriaClinica").executeUpdate();
            em.createQuery("DELETE FROM Paciente").executeUpdate();
            em.createQuery("DELETE FROM Medico").executeUpdate();
            em.createQuery("DELETE FROM Sala").executeUpdate();
            em.createQuery("DELETE FROM Departamento").executeUpdate();
            em.createQuery("DELETE FROM Hospital").executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            // Ignorar errores de limpieza
        }
    }

    /**
     * Ejecuta una operación dentro de una transacción.
     *
     * @param operation Operación a ejecutar
     */
    protected void executeInTransaction(Runnable operation) {
        em.getTransaction().begin();
        try {
            operation.run();
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }

    /**
     * Limpia el contexto de persistencia.
     */
    protected void clearPersistenceContext() {
        em.clear();
    }
}
