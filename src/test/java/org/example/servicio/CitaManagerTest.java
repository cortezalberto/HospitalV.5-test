package org.example.servicio;

import org.example.entidades.*;
import org.example.excepciones.HospitalException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitarios para CitaManager.
 */
@DisplayName("CitaManager Tests")
class CitaManagerTest {

    private CitaManager citaManager;
    private Hospital hospital;
    private Departamento deptoCardiologia;
    private Medico medico;
    private Paciente paciente;
    private Sala sala;

    @BeforeEach
    void setUp() {
        citaManager = new CitaManager();

        // Setup Hospital
        hospital = Hospital.builder()
                .nombre("Hospital Central")
                .direccion("Av. Principal 123")
                .telefono("3512345678")
                .build();

        // Setup Departamento
        deptoCardiologia = Departamento.builder()
                .nombre("Cardiología")
                .especialidad(EspecialidadMedica.CARDIOLOGIA)
                .build();
        hospital.agregarDepartamento(deptoCardiologia);

        // Setup Médico
        medico = Medico.builder()
                .nombre("Dr. Carlos")
                .apellido("González")
                .dni("12345678")
                .fechaNacimiento(LocalDate.of(1975, 5, 15))
                .tipoSangre(TipoSangre.A_POSITIVO)
                .numeroMatricula("MP-12345")
                .especialidad(EspecialidadMedica.CARDIOLOGIA)
                .build();
        deptoCardiologia.agregarMedico(medico);

        // Setup Paciente
        paciente = Paciente.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .dni("87654321")
                .fechaNacimiento(LocalDate.of(1980, 3, 20))
                .tipoSangre(TipoSangre.O_POSITIVO)
                .telefono("011-1234-5678")
                .direccion("Av. Principal 123")
                .build();
        hospital.agregarPaciente(paciente);

        // Setup Sala
        sala = Sala.builder()
                .numero("101")
                .tipo("Consultorio")
                .departamento(deptoCardiologia)
                .build();
    }

    @Nested
    @DisplayName("Programación de Citas")
    class ProgramacionCitasTest {

        @Test
        @DisplayName("Debe programar cita válida correctamente")
        void debeProgramarCitaValidaCorrectamente() throws HospitalException.CitaException {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costo = new BigDecimal("1500.00");

            Cita cita = citaManager.programarCita(paciente, medico, sala, fechaHora, costo);

            assertThat(cita).isNotNull();
            assertThat(cita.getPaciente()).isEqualTo(paciente);
            assertThat(cita.getMedico()).isEqualTo(medico);
            assertThat(cita.getSala()).isEqualTo(sala);
            assertThat(cita.getFechaHora()).isEqualTo(fechaHora);
            assertThat(cita.getCosto()).isEqualTo(costo);
            assertThat(cita.getEstado()).isEqualTo(EstadoCita.PROGRAMADA);
        }

        @Test
        @DisplayName("Debe rechazar cita con fecha en el pasado")
        void debeRechazarCitaConFechaEnElPasado() {
            LocalDateTime fechaPasada = LocalDateTime.now().minusDays(1);
            BigDecimal costo = new BigDecimal("1500.00");

            assertThatThrownBy(() ->
                    citaManager.programarCita(paciente, medico, sala, fechaPasada, costo)
            ).isInstanceOf(HospitalException.CitaException.class)
                    .hasMessageContaining("pasado");
        }

        @Test
        @DisplayName("Debe rechazar cita con costo cero")
        void debeRechazarCitaConCostoCero() {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costoInvalido = BigDecimal.ZERO;

            assertThatThrownBy(() ->
                    citaManager.programarCita(paciente, medico, sala, fechaHora, costoInvalido)
            ).isInstanceOf(HospitalException.CitaException.class)
                    .hasMessageContaining("costo");
        }

        @Test
        @DisplayName("Debe rechazar cita con costo negativo")
        void debeRechazarCitaConCostoNegativo() {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costoNegativo = new BigDecimal("-100.00");

            assertThatThrownBy(() ->
                    citaManager.programarCita(paciente, medico, sala, fechaHora, costoNegativo)
            ).isInstanceOf(HospitalException.CitaException.class)
                    .hasMessageContaining("costo");
        }

        @Test
        @DisplayName("Debe rechazar cita con especialidad incompatible")
        void debeRechazarCitaConEspecialidadIncompatible() throws HospitalException.CitaException {
            // Crear médico con especialidad diferente
            Medico medicoPediatra = Medico.builder()
                    .nombre("Dra. María")
                    .apellido("López")
                    .dni("11223344")
                    .fechaNacimiento(LocalDate.of(1980, 8, 10))
                    .tipoSangre(TipoSangre.B_POSITIVO)
                    .numeroMatricula("MP-67890")
                    .especialidad(EspecialidadMedica.PEDIATRIA)
                    .build();

            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costo = new BigDecimal("1200.00");

            // La sala pertenece a Cardiología, pero el médico es de Pediatría
            assertThatThrownBy(() ->
                    citaManager.programarCita(paciente, medicoPediatra, sala, fechaHora, costo)
            ).isInstanceOf(HospitalException.CitaException.class)
                    .hasMessageContaining("especialidad");
        }
    }

    @Nested
    @DisplayName("Disponibilidad de Recursos")
    class DisponibilidadRecursosTest {

        @Test
        @DisplayName("Debe detectar médico no disponible")
        void debeDetectarMedicoNoDisponible() throws HospitalException.CitaException {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
            BigDecimal costo = new BigDecimal("1500.00");

            // Primera cita a las 10:00
            citaManager.programarCita(paciente, medico, sala, fechaHora, costo);

            // Intentar segunda cita a las 10:30 (dentro del buffer de 2 horas)
            LocalDateTime fechaConflicto = fechaHora.plusMinutes(30);
            Paciente otroPaciente = Paciente.builder()
                    .nombre("María")
                    .apellido("González")
                    .dni("22334455")
                    .fechaNacimiento(LocalDate.of(1985, 6, 15))
                    .tipoSangre(TipoSangre.A_POSITIVO)
                    .telefono("011-2345-6789")
                    .direccion("Calle Secundaria 456")
                    .build();

            Sala otraSala = Sala.builder()
                    .numero("102")
                    .tipo("Consultorio")
                    .departamento(deptoCardiologia)
                    .build();

            assertThatThrownBy(() ->
                    citaManager.programarCita(otroPaciente, medico, otraSala, fechaConflicto, costo)
            ).isInstanceOf(HospitalException.CitaException.class)
                    .hasMessageContaining("médico")
                    .hasMessageContaining("disponible");
        }

        @Test
        @DisplayName("Debe detectar sala no disponible")
        void debeDetectarSalaNoDisponible() throws HospitalException.CitaException {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0);
            BigDecimal costo = new BigDecimal("1500.00");

            // Primera cita a las 14:00
            citaManager.programarCita(paciente, medico, sala, fechaHora, costo);

            // Crear otro médico de cardiología
            Medico otroMedico = Medico.builder()
                    .nombre("Dr. Pedro")
                    .apellido("Martínez")
                    .dni("33445566")
                    .fechaNacimiento(LocalDate.of(1978, 4, 22))
                    .tipoSangre(TipoSangre.AB_POSITIVO)
                    .numeroMatricula("MP-11111")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();
            deptoCardiologia.agregarMedico(otroMedico);

            // Otro paciente
            Paciente otroPaciente = Paciente.builder()
                    .nombre("Ana")
                    .apellido("Torres")
                    .dni("44556677")
                    .fechaNacimiento(LocalDate.of(1990, 9, 5))
                    .tipoSangre(TipoSangre.O_NEGATIVO)
                    .telefono("011-3456-7890")
                    .direccion("Pasaje Central 789")
                    .build();

            // Intentar segunda cita a las 15:00 (dentro del buffer de 2 horas) en la misma sala
            LocalDateTime fechaConflicto = fechaHora.plusHours(1);

            assertThatThrownBy(() ->
                    citaManager.programarCita(otroPaciente, otroMedico, sala, fechaConflicto, costo)
            ).isInstanceOf(HospitalException.CitaException.class)
                    .hasMessageContaining("sala")
                    .hasMessageContaining("disponible");
        }

        @Test
        @DisplayName("Debe permitir cita fuera del buffer de tiempo")
        void debePermitirCitaFueraDelBufferDeTiempo() throws HospitalException.CitaException {
            LocalDateTime fechaHora1 = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0);
            BigDecimal costo = new BigDecimal("1500.00");

            // Primera cita a las 9:00
            citaManager.programarCita(paciente, medico, sala, fechaHora1, costo);

            // Segunda cita a las 12:00 (3 horas después, fuera del buffer de 2 horas)
            LocalDateTime fechaHora2 = fechaHora1.plusHours(3);
            Paciente otroPaciente = Paciente.builder()
                    .nombre("Laura")
                    .apellido("Fernández")
                    .dni("55667788")
                    .fechaNacimiento(LocalDate.of(1988, 12, 10))
                    .tipoSangre(TipoSangre.B_NEGATIVO)
                    .telefono("011-4567-8901")
                    .direccion("Diagonal Norte 321")
                    .build();

            assertThatNoException().isThrownBy(() ->
                    citaManager.programarCita(otroPaciente, medico, sala, fechaHora2, costo)
            );
        }
    }

    @Nested
    @DisplayName("Consulta de Citas")
    class ConsultaCitasTest {

        @Test
        @DisplayName("Debe consultar citas por paciente")
        void debeConsultarCitasPorPaciente() throws HospitalException.CitaException {
            LocalDateTime fecha1 = LocalDateTime.now().plusDays(1);
            LocalDateTime fecha2 = LocalDateTime.now().plusDays(5);
            BigDecimal costo = new BigDecimal("1500.00");

            citaManager.programarCita(paciente, medico, sala, fecha1, costo);
            citaManager.programarCita(paciente, medico, sala, fecha2, costo);

            assertThat(citaManager.getCitasPorPaciente(paciente)).hasSize(2);
        }

        @Test
        @DisplayName("Debe consultar citas por médico")
        void debeConsultarCitasPorMedico() throws HospitalException.CitaException {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costo = new BigDecimal("1500.00");

            citaManager.programarCita(paciente, medico, sala, fechaHora, costo);

            assertThat(citaManager.getCitasPorMedico(medico)).hasSize(1);
        }

        @Test
        @DisplayName("Debe consultar citas por sala")
        void debeConsultarCitasPorSala() throws HospitalException.CitaException {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costo = new BigDecimal("1500.00");

            citaManager.programarCita(paciente, medico, sala, fechaHora, costo);

            assertThat(citaManager.getCitasPorSala(sala)).hasSize(1);
        }
    }

    @Nested
    @DisplayName("Validaciones de Parámetros")
    class ValidacionesParametrosTest {

        @Test
        @DisplayName("Debe rechazar paciente nulo")
        void debeRechazarPacienteNulo() {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costo = new BigDecimal("1500.00");

            assertThatThrownBy(() ->
                    citaManager.programarCita(null, medico, sala, fechaHora, costo)
            ).isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Debe rechazar médico nulo")
        void debeRechazarMedicoNulo() {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costo = new BigDecimal("1500.00");

            assertThatThrownBy(() ->
                    citaManager.programarCita(paciente, null, sala, fechaHora, costo)
            ).isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Debe rechazar sala nula")
        void debeRechazarSalaNula() {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);
            BigDecimal costo = new BigDecimal("1500.00");

            assertThatThrownBy(() ->
                    citaManager.programarCita(paciente, medico, null, fechaHora, costo)
            ).isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Debe rechazar fecha nula")
        void debeRechazarFechaNula() {
            BigDecimal costo = new BigDecimal("1500.00");

            assertThatThrownBy(() ->
                    citaManager.programarCita(paciente, medico, sala, null, costo)
            ).isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Debe rechazar costo nulo")
        void debeRechazarCostoNulo() {
            LocalDateTime fechaHora = LocalDateTime.now().plusDays(1);

            assertThatThrownBy(() ->
                    citaManager.programarCita(paciente, medico, sala, fechaHora, null)
            ).isInstanceOf(NullPointerException.class);
        }
    }
}
