package org.example.integracion;

import org.example.entidades.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests de integración para Hospital con JPA.
 */
@DisplayName("Hospital Integration Tests")
class HospitalIntegrationTest extends JPAIntegrationTest {

    @Nested
    @DisplayName("Persistencia Básica")
    class PersistenciaBasicaTest {

        @Test
        @DisplayName("Debe persistir hospital con datos básicos")
        void debePersistirHospitalConDatosBasicos() {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Central")
                    .direccion("Av. Principal 123")
                    .telefono("3512345678")
                    .build();

            executeInTransaction(() -> em.persist(hospital));

            assertThat(hospital.getId()).isNotNull();

            clearPersistenceContext();

            Hospital hospitalRecuperado = em.find(Hospital.class, hospital.getId());
            assertThat(hospitalRecuperado).isNotNull();
            assertThat(hospitalRecuperado.getNombre()).isEqualTo("Hospital Central");
            assertThat(hospitalRecuperado.getDireccion()).isEqualTo("Av. Principal 123");
            assertThat(hospitalRecuperado.getTelefono()).isEqualTo("3512345678");
        }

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
            assertThat(hospitalRecuperado.getDepartamentos().get(0).getNombre()).isEqualTo("Cardiología");
        }

        @Test
        @DisplayName("Debe persistir hospital con pacientes")
        void debePersistirHospitalConPacientes() {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Privado")
                    .direccion("Av. Secundaria 456")
                    .telefono("3511234567")
                    .build();

            Paciente paciente = Paciente.builder()
                    .nombre("Juan")
                    .apellido("Pérez")
                    .dni("12345678")
                    .fechaNacimiento(LocalDate.of(1980, 5, 15))
                    .tipoSangre(TipoSangre.O_POSITIVO)
                    .telefono("011-1234-0001")
                    .direccion("Test Address 1")
                    .build();

            hospital.agregarPaciente(paciente);

            executeInTransaction(() -> em.persist(hospital));

            assertThat(hospital.getId()).isNotNull();
            assertThat(paciente.getId()).isNotNull();
            assertThat(paciente.getHistoriaClinica().getId()).isNotNull();

            clearPersistenceContext();

            Hospital hospitalRecuperado = em.find(Hospital.class, hospital.getId());
            assertThat(hospitalRecuperado.getPacientes()).hasSize(1);
            assertThat(hospitalRecuperado.getPacientes().get(0).getNombre()).isEqualTo("Juan");
        }
    }

    @Nested
    @DisplayName("Cascadas y Relaciones")
    class CascadasRelacionesTest {

        @Test
        @DisplayName("Debe persistir departamento con médicos en cascada")
        void debePersistirDepartamentoConMedicosEnCascada() {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Test")
                    .direccion("Test 123")
                    .telefono("1234567890")
                    .build();

            Departamento depto = Departamento.builder()
                    .nombre("Pediatría")
                    .especialidad(EspecialidadMedica.PEDIATRIA)
                    .build();

            Medico medico = Medico.builder()
                    .nombre("Dra. María")
                    .apellido("González")
                    .dni("87654321")
                    .fechaNacimiento(LocalDate.of(1975, 3, 20))
                    .tipoSangre(TipoSangre.A_POSITIVO)
                    .numeroMatricula("MP-12345")
                    .especialidad(EspecialidadMedica.PEDIATRIA)
                    .build();

            hospital.agregarDepartamento(depto);
            depto.agregarMedico(medico);

            executeInTransaction(() -> em.persist(hospital));

            assertThat(medico.getId()).isNotNull();

            clearPersistenceContext();

            Medico medicoRecuperado = em.find(Medico.class, medico.getId());
            assertThat(medicoRecuperado).isNotNull();
            assertThat(medicoRecuperado.getNombre()).isEqualTo("Dra. María");
            assertThat(medicoRecuperado.getDepartamento().getNombre()).isEqualTo("Pediatría");
        }

        @Test
        @DisplayName("Debe persistir departamento con salas en cascada")
        void debePersistirDepartamentoConSalasEnCascada() {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Municipal")
                    .direccion("Municipalidad 789")
                    .telefono("3517654321")
                    .build();

            Departamento depto = Departamento.builder()
                    .nombre("Traumatología")
                    .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                    .build();

            Sala sala = depto.crearSala("201", "Consultorio");

            hospital.agregarDepartamento(depto);

            executeInTransaction(() -> em.persist(hospital));

            assertThat(sala.getId()).isNotNull();

            clearPersistenceContext();

            Sala salaRecuperada = em.find(Sala.class, sala.getId());
            assertThat(salaRecuperada).isNotNull();
            assertThat(salaRecuperada.getNumero()).isEqualTo("201");
            assertThat(salaRecuperada.getDepartamento().getNombre()).isEqualTo("Traumatología");
        }

        @Test
        @DisplayName("Debe persistir paciente con historia clínica en cascada")
        void debePersistirPacienteConHistoriaClinicaEnCascada() {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Norte")
                    .direccion("Norte 321")
                    .telefono("3518765432")
                    .build();

            Paciente paciente = Paciente.builder()
                    .nombre("Carlos")
                    .apellido("López")
                    .dni("11223344")
                    .fechaNacimiento(LocalDate.of(1992, 8, 10))
                    .tipoSangre(TipoSangre.B_POSITIVO)
                    .telefono("011-1234-0002")
                    .direccion("Test Address 2")
                    .build();

            hospital.agregarPaciente(paciente);

            executeInTransaction(() -> em.persist(hospital));

            assertThat(paciente.getHistoriaClinica().getId()).isNotNull();

            clearPersistenceContext();

            Paciente pacienteRecuperado = em.find(Paciente.class, paciente.getId());
            assertThat(pacienteRecuperado.getHistoriaClinica()).isNotNull();
            assertThat(pacienteRecuperado.getHistoriaClinica().getNumeroHistoria())
                    .startsWith("HC-" + paciente.getDni());
        }
    }

    @Nested
    @DisplayName("Consultas JPQL")
    class ConsultasJPQLTest {

        @Test
        @DisplayName("Debe buscar hospital por nombre")
        void debeBuscarHospitalPorNombre() {
            Hospital hospital1 = Hospital.builder()
                    .nombre("Hospital Alpha")
                    .direccion("Alpha 111")
                    .telefono("1111111111")
                    .build();

            Hospital hospital2 = Hospital.builder()
                    .nombre("Hospital Beta")
                    .direccion("Beta 222")
                    .telefono("2222222222")
                    .build();

            executeInTransaction(() -> {
                em.persist(hospital1);
                em.persist(hospital2);
            });

            clearPersistenceContext();

            List<Hospital> resultado = em.createQuery(
                            "SELECT h FROM Hospital h WHERE h.nombre = :nombre", Hospital.class)
                    .setParameter("nombre", "Hospital Alpha")
                    .getResultList();

            assertThat(resultado).hasSize(1);
            assertThat(resultado.get(0).getNombre()).isEqualTo("Hospital Alpha");
        }

        @Test
        @DisplayName("Debe contar departamentos por hospital")
        void debeContarDepartamentosPorHospital() {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Gamma")
                    .direccion("Gamma 333")
                    .telefono("3333333333")
                    .build();

            Departamento depto1 = Departamento.builder()
                    .nombre("Cardiología")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            Departamento depto2 = Departamento.builder()
                    .nombre("Pediatría")
                    .especialidad(EspecialidadMedica.PEDIATRIA)
                    .build();

            hospital.agregarDepartamento(depto1);
            hospital.agregarDepartamento(depto2);

            executeInTransaction(() -> em.persist(hospital));

            clearPersistenceContext();

            Long count = em.createQuery(
                            "SELECT COUNT(d) FROM Departamento d WHERE d.hospital.id = :hospitalId", Long.class)
                    .setParameter("hospitalId", hospital.getId())
                    .getSingleResult();

            assertThat(count).isEqualTo(2);
        }

        @Test
        @DisplayName("Debe buscar médicos por especialidad")
        void debeBuscarMedicosPorEspecialidad() {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Delta")
                    .direccion("Delta 444")
                    .telefono("4444444444")
                    .build();

            Departamento depto = Departamento.builder()
                    .nombre("Cardiología")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            Medico medico1 = Medico.builder()
                    .nombre("Dr. Pedro")
                    .apellido("Martínez")
                    .dni("22334455")
                    .fechaNacimiento(LocalDate.of(1970, 6, 12))
                    .tipoSangre(TipoSangre.AB_POSITIVO)
                    .numeroMatricula("MP-11111")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            Medico medico2 = Medico.builder()
                    .nombre("Dra. Ana")
                    .apellido("Torres")
                    .dni("33445566")
                    .fechaNacimiento(LocalDate.of(1978, 9, 25))
                    .tipoSangre(TipoSangre.O_NEGATIVO)
                    .numeroMatricula("MP-22222")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            hospital.agregarDepartamento(depto);
            depto.agregarMedico(medico1);
            depto.agregarMedico(medico2);

            executeInTransaction(() -> em.persist(hospital));

            clearPersistenceContext();

            List<Medico> medicos = em.createQuery(
                            "SELECT m FROM Medico m WHERE m.especialidad = :esp", Medico.class)
                    .setParameter("esp", EspecialidadMedica.CARDIOLOGIA)
                    .getResultList();

            assertThat(medicos).hasSize(2);
        }
    }

    @Nested
    @DisplayName("Actualizaciones")
    class ActualizacionesTest {

        @Test
        @DisplayName("Debe actualizar nombre de hospital")
        void debeActualizarNombreDeHospital() {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Viejo")
                    .direccion("Viejo 555")
                    .telefono("5555555555")
                    .build();

            executeInTransaction(() -> em.persist(hospital));

            clearPersistenceContext();

            executeInTransaction(() -> {
                Hospital hospitalAActualizar = em.find(Hospital.class, hospital.getId());
                // Note: Hospital doesn't have setNombre, we update via JPA merge
                em.createQuery("UPDATE Hospital h SET h.nombre = :nombre WHERE h.id = :id")
                        .setParameter("nombre", "Hospital Nuevo")
                        .setParameter("id", hospitalAActualizar.getId())
                        .executeUpdate();
            });

            clearPersistenceContext();

            Hospital hospitalActualizado = em.find(Hospital.class, hospital.getId());
            assertThat(hospitalActualizado.getNombre()).isEqualTo("Hospital Nuevo");
        }

        @Test
        @DisplayName("Debe actualizar historia clínica de paciente")
        void debeActualizarHistoriaClinicaDePaciente() {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Epsilon")
                    .direccion("Epsilon 666")
                    .telefono("6666666666")
                    .build();

            Paciente paciente = Paciente.builder()
                    .nombre("Laura")
                    .apellido("Fernández")
                    .dni("44556677")
                    .fechaNacimiento(LocalDate.of(1988, 4, 18))
                    .tipoSangre(TipoSangre.A_NEGATIVO)
                    .telefono("011-1234-0003")
                    .direccion("Test Address 3")
                    .build();

            hospital.agregarPaciente(paciente);

            executeInTransaction(() -> em.persist(hospital));

            clearPersistenceContext();

            executeInTransaction(() -> {
                Paciente pacienteAActualizar = em.find(Paciente.class, paciente.getId());
                pacienteAActualizar.getHistoriaClinica().agregarDiagnostico("Hipertensión arterial");
                pacienteAActualizar.getHistoriaClinica().agregarTratamiento("Enalapril 10mg");
            });

            clearPersistenceContext();

            Paciente pacienteActualizado = em.find(Paciente.class, paciente.getId());
            assertThat(pacienteActualizado.getHistoriaClinica().getDiagnosticos()).contains("Hipertensión arterial");
            assertThat(pacienteActualizado.getHistoriaClinica().getTratamientos()).contains("Enalapril 10mg");
        }
    }

    @Nested
    @DisplayName("Restricciones y Validaciones")
    class RestriccionesValidacionesTest {

        @Test
        @DisplayName("Debe rechazar DNI duplicado en médicos")
        void debeRechazarDNIDuplicadoEnMedicos() {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Zeta")
                    .direccion("Zeta 777")
                    .telefono("7777777777")
                    .build();

            Departamento depto = Departamento.builder()
                    .nombre("Cardiología")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            Medico medico1 = Medico.builder()
                    .nombre("Dr. Primero")
                    .apellido("Uno")
                    .dni("99999999")
                    .fechaNacimiento(LocalDate.of(1980, 1, 1))
                    .tipoSangre(TipoSangre.O_POSITIVO)
                    .numeroMatricula("MP-99991")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            Medico medico2 = Medico.builder()
                    .nombre("Dr. Segundo")
                    .apellido("Dos")
                    .dni("99999999") // DNI duplicado
                    .fechaNacimiento(LocalDate.of(1985, 5, 5))
                    .tipoSangre(TipoSangre.A_POSITIVO)
                    .numeroMatricula("MP-99992")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            hospital.agregarDepartamento(depto);
            depto.agregarMedico(medico1);

            executeInTransaction(() -> em.persist(hospital));

            // Verificar que medico1 está en la BD
            Long medico1Id = medico1.getId();
            assertThat(medico1Id).isNotNull();

            clearPersistenceContext();

            // Verificar que medico1 sigue en la BD después de clear
            Medico medico1Verificado = em.find(Medico.class, medico1Id);
            assertThat(medico1Verificado).isNotNull();
            assertThat(medico1Verificado.getDni()).isEqualTo("99999999");

            // Intentar persistir segundo médico con DNI duplicado directamente
            // El primer médico ya está en la BD con DNI "99999999"
            assertThatThrownBy(() ->
                    executeInTransaction(() -> {
                        // Crear nuevo departamento para evitar problemas de referencias
                        Departamento deptoNuevo = Departamento.builder()
                                .nombre("Otro Departamento")
                                .especialidad(EspecialidadMedica.CARDIOLOGIA)
                                .build();
                        deptoNuevo.agregarMedico(medico2);  // medico2 tiene el mismo DNI que medico1
                        em.persist(deptoNuevo);
                        em.flush(); // Forzar la inserción en la BD para detectar constraint violation
                    })
            ).hasRootCauseInstanceOf(org.h2.jdbc.JdbcSQLIntegrityConstraintViolationException.class)
             .hasMessageContaining("DNI");
        }
    }
}
