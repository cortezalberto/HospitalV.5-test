package org.example.integracion;

import org.example.entidades.*;
import org.example.excepciones.HospitalException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests de integración para Cita con JPA.
 */
@DisplayName("Cita Integration Tests")
class CitaIntegrationTest extends JPAIntegrationTest {

    private Hospital hospital;
    private Departamento departamento;
    private Medico medico;
    private Paciente paciente;
    private Sala sala;

    @BeforeEach
    void setupEntities() {
        hospital = Hospital.builder()
                .nombre("Hospital Central")
                .direccion("Av. Principal 123")
                .telefono("3512345678")
                .build();

        departamento = Departamento.builder()
                .nombre("Cardiología")
                .especialidad(EspecialidadMedica.CARDIOLOGIA)
                .build();

        medico = Medico.builder()
                .nombre("Dr. Carlos")
                .apellido("González")
                .dni("12345678")
                .fechaNacimiento(LocalDate.of(1975, 5, 15))
                .tipoSangre(TipoSangre.A_POSITIVO)
                .numeroMatricula("MP-12345")
                .especialidad(EspecialidadMedica.CARDIOLOGIA)
                .build();

        paciente = Paciente.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .dni("87654321")
                .fechaNacimiento(LocalDate.of(1980, 3, 20))
                .tipoSangre(TipoSangre.O_POSITIVO)
                .telefono("011-1111-2222")
                .direccion("Integration Test 1")
                .build();

        sala = Sala.builder()
                .numero("101")
                .tipo("Consultorio")
                .departamento(departamento)
                .build();

        hospital.agregarDepartamento(departamento);
        departamento.agregarMedico(medico);
        hospital.agregarPaciente(paciente);

        executeInTransaction(() -> {
            em.persist(hospital);
            em.persist(sala);
        });
    }

    @Nested
    @DisplayName("Persistencia de Citas")
    class PersistenciaCitasTest {

        @Test
        @DisplayName("Debe persistir cita completa")
        void debePersistirCitaCompleta() throws HospitalException.CitaException {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costo = new BigDecimal("1500.00");

            Cita cita = Cita.builder()
                    .paciente(paciente)
                    .medico(medico)
                    .sala(sala)
                    .fechaHora(fechaHora)
                    .costo(costo)
                    .estado(EstadoCita.PROGRAMADA)
                    .build();

            executeInTransaction(() -> em.persist(cita));

            assertThat(cita.getId()).isNotNull();

            clearPersistenceContext();

            Cita citaRecuperada = em.find(Cita.class, cita.getId());
            assertThat(citaRecuperada).isNotNull();
            assertThat(citaRecuperada.getPaciente().getDni()).isEqualTo("87654321");
            assertThat(citaRecuperada.getMedico().getDni()).isEqualTo("12345678");
            assertThat(citaRecuperada.getSala().getNumero()).isEqualTo("101");
            assertThat(citaRecuperada.getCosto()).isEqualByComparingTo(new BigDecimal("1500.00"));
        }

        @Test
        @DisplayName("Debe persistir cita con observaciones")
        void debePersistirCitaConObservaciones() throws HospitalException.CitaException {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(2);
            BigDecimal costo = new BigDecimal("2000.00");

            Cita cita = Cita.builder()
                    .paciente(paciente)
                    .medico(medico)
                    .sala(sala)
                    .fechaHora(fechaHora)
                    .costo(costo)
                    .estado(EstadoCita.PROGRAMADA)
                    .observaciones("Paciente requiere control de presión arterial")
                    .build();

            executeInTransaction(() -> em.persist(cita));

            clearPersistenceContext();

            Cita citaRecuperada = em.find(Cita.class, cita.getId());
            assertThat(citaRecuperada.getObservaciones())
                    .isEqualTo("Paciente requiere control de presión arterial");
        }
    }

    @Nested
    @DisplayName("Consultas JPQL de Citas")
    class ConsultasJPQLCitasTest {

        @Test
        @DisplayName("Debe buscar citas por paciente")
        void debeBuscarCitasPorPaciente() throws HospitalException.CitaException {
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

        @Test
        @DisplayName("Debe buscar citas por médico")
        void debeBuscarCitasPorMedico() throws HospitalException.CitaException {
            Paciente otroPaciente = Paciente.builder()
                    .nombre("María")
                    .apellido("González")
                    .dni("11223344")
                    .fechaNacimiento(LocalDate.of(1985, 6, 15))
                    .tipoSangre(TipoSangre.B_POSITIVO)
                    .telefono("011-2222-3333")
                    .direccion("Integration Test 2")
                    .build();

            executeInTransaction(() -> em.persist(otroPaciente));

            LocalDateTime fecha1 = LocalDateTime.now().plusDays(1);
            LocalDateTime fecha2 = LocalDateTime.now().plusDays(8).plusHours(5);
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
                    .paciente(otroPaciente)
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
                            "SELECT c FROM Cita c WHERE c.medico.dni = :dni", Cita.class)
                    .setParameter("dni", "12345678")
                    .getResultList();

            assertThat(citas).hasSize(2);
        }

        @Test
        @DisplayName("Debe buscar citas por sala")
        void debeBuscarCitasPorSala() throws HospitalException.CitaException {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(3);
            BigDecimal costo = new BigDecimal("1800.00");

            Cita cita = Cita.builder()
                    .paciente(paciente)
                    .medico(medico)
                    .sala(sala)
                    .fechaHora(fechaHora)
                    .costo(costo)
                    .estado(EstadoCita.PROGRAMADA)
                    .build();

            executeInTransaction(() -> em.persist(cita));

            clearPersistenceContext();

            List<Cita> citas = em.createQuery(
                            "SELECT c FROM Cita c WHERE c.sala.numero = :numero", Cita.class)
                    .setParameter("numero", "101")
                    .getResultList();

            assertThat(citas).hasSize(1);
            assertThat(citas.get(0).getSala().getNumero()).isEqualTo("101");
        }

        @Test
        @DisplayName("Debe buscar citas por estado")
        void debeBuscarCitasPorEstado() throws HospitalException.CitaException {
            LocalDateTime fecha1 = LocalDateTime.now().plusDays(1);
            LocalDateTime fecha2 = LocalDateTime.now().plusDays(6);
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
                    .estado(EstadoCita.EN_CURSO)
                    .build();

            executeInTransaction(() -> {
                em.persist(cita1);
                em.persist(cita2);
            });

            clearPersistenceContext();

            List<Cita> citasProgramadas = em.createQuery(
                            "SELECT c FROM Cita c WHERE c.estado = :estado", Cita.class)
                    .setParameter("estado", EstadoCita.PROGRAMADA)
                    .getResultList();

            assertThat(citasProgramadas).hasSize(1);
            assertThat(citasProgramadas.get(0).getEstado()).isEqualTo(EstadoCita.PROGRAMADA);
        }

        @Test
        @DisplayName("Debe buscar citas ordenadas por fecha")
        void debeBuscarCitasOrdenadasPorFecha() throws HospitalException.CitaException {
            LocalDateTime fecha1 = LocalDateTime.now().plusDays(5);
            LocalDateTime fecha2 = LocalDateTime.now().plusDays(2);
            LocalDateTime fecha3 = LocalDateTime.now().plusDays(10);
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

            Cita cita3 = Cita.builder()
                    .paciente(paciente)
                    .medico(medico)
                    .sala(sala)
                    .fechaHora(fecha3)
                    .costo(costo)
                    .estado(EstadoCita.PROGRAMADA)
                    .build();

            executeInTransaction(() -> {
                em.persist(cita1);
                em.persist(cita2);
                em.persist(cita3);
            });

            clearPersistenceContext();

            List<Cita> citas = em.createQuery(
                            "SELECT c FROM Cita c ORDER BY c.fechaHora ASC", Cita.class)
                    .getResultList();

            assertThat(citas).hasSize(3);
            assertThat(citas.get(0).getFechaHora()).isBefore(citas.get(1).getFechaHora());
            assertThat(citas.get(1).getFechaHora()).isBefore(citas.get(2).getFechaHora());
        }
    }

    @Nested
    @DisplayName("Actualizaciones de Citas")
    class ActualizacionesCitasTest {

        @Test
        @DisplayName("Debe actualizar estado de cita")
        void debeActualizarEstadoDeCita() throws HospitalException.CitaException {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costo = new BigDecimal("1500.00");

            Cita cita = Cita.builder()
                    .paciente(paciente)
                    .medico(medico)
                    .sala(sala)
                    .fechaHora(fechaHora)
                    .costo(costo)
                    .estado(EstadoCita.PROGRAMADA)
                    .build();

            executeInTransaction(() -> em.persist(cita));

            clearPersistenceContext();

            executeInTransaction(() -> {
                Cita citaAActualizar = em.find(Cita.class, cita.getId());
                citaAActualizar.setEstado(EstadoCita.COMPLETADA);
            });

            clearPersistenceContext();

            Cita citaActualizada = em.find(Cita.class, cita.getId());
            assertThat(citaActualizada.getEstado()).isEqualTo(EstadoCita.COMPLETADA);
        }

        @Test
        @DisplayName("Debe actualizar observaciones de cita")
        void debeActualizarObservacionesDeCita() throws HospitalException.CitaException {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costo = new BigDecimal("1500.00");

            Cita cita = Cita.builder()
                    .paciente(paciente)
                    .medico(medico)
                    .sala(sala)
                    .fechaHora(fechaHora)
                    .costo(costo)
                    .estado(EstadoCita.PROGRAMADA)
                    .build();

            executeInTransaction(() -> em.persist(cita));

            clearPersistenceContext();

            executeInTransaction(() -> {
                Cita citaAActualizar = em.find(Cita.class, cita.getId());
                citaAActualizar.setObservaciones("Paciente llegó tarde");
            });

            clearPersistenceContext();

            Cita citaActualizada = em.find(Cita.class, cita.getId());
            assertThat(citaActualizada.getObservaciones()).isEqualTo("Paciente llegó tarde");
        }
    }

    @Nested
    @DisplayName("Estadísticas y Agregaciones")
    class EstadisticasAgregacionesTest {

        @Test
        @DisplayName("Debe contar total de citas")
        void debeContarTotalDeCitas() throws HospitalException.CitaException {
            LocalDateTime fecha1 = LocalDateTime.now().plusDays(1);
            LocalDateTime fecha2 = LocalDateTime.now().plusDays(5);
            LocalDateTime fecha3 = LocalDateTime.now().plusDays(9);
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

            Cita cita3 = Cita.builder()
                    .paciente(paciente)
                    .medico(medico)
                    .sala(sala)
                    .fechaHora(fecha3)
                    .costo(costo)
                    .estado(EstadoCita.PROGRAMADA)
                    .build();

            executeInTransaction(() -> {
                em.persist(cita1);
                em.persist(cita2);
                em.persist(cita3);
            });

            Long count = em.createQuery("SELECT COUNT(c) FROM Cita c", Long.class)
                    .getSingleResult();

            assertThat(count).isEqualTo(3);
        }

        @Test
        @DisplayName("Debe calcular costo total de citas")
        void debeCalcularCostoTotalDeCitas() throws HospitalException.CitaException {
            LocalDateTime fecha1 = LocalDateTime.now().plusDays(1);
            LocalDateTime fecha2 = LocalDateTime.now().plusDays(5);
            BigDecimal costo1 = new BigDecimal("1500.00");
            BigDecimal costo2 = new BigDecimal("2000.00");

            Cita cita1 = Cita.builder()
                    .paciente(paciente)
                    .medico(medico)
                    .sala(sala)
                    .fechaHora(fecha1)
                    .costo(costo1)
                    .estado(EstadoCita.PROGRAMADA)
                    .build();

            Cita cita2 = Cita.builder()
                    .paciente(paciente)
                    .medico(medico)
                    .sala(sala)
                    .fechaHora(fecha2)
                    .costo(costo2)
                    .estado(EstadoCita.PROGRAMADA)
                    .build();

            executeInTransaction(() -> {
                em.persist(cita1);
                em.persist(cita2);
            });

            BigDecimal total = em.createQuery("SELECT SUM(c.costo) FROM Cita c", BigDecimal.class)
                    .getSingleResult();

            assertThat(total).isEqualByComparingTo(new BigDecimal("3500.00"));
        }
    }
}
