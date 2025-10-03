package org.example.entidades;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitarios para la clase Hospital.
 */
@DisplayName("Hospital Tests")
class HospitalTest {

    private Hospital hospital;

    @BeforeEach
    void setUp() {
        hospital = Hospital.builder()
                .nombre("Hospital Central")
                .direccion("Av. Principal 123")
                .telefono("3512345678")
                .build();
    }

    @Nested
    @DisplayName("Construcción y Validación")
    class ConstruccionValidacionTest {

        @Test
        @DisplayName("Debe crear hospital con datos válidos")
        void debeCrearHospitalConDatosValidos() {
            assertThat(hospital.getNombre()).isEqualTo("Hospital Central");
            assertThat(hospital.getDireccion()).isEqualTo("Av. Principal 123");
            assertThat(hospital.getTelefono()).isEqualTo("3512345678");
            assertThat(hospital.getDepartamentos()).isEmpty();
            assertThat(hospital.getPacientes()).isEmpty();
        }

        @Test
        @DisplayName("Debe rechazar nombre nulo")
        void debeRechazarNombreNulo() {
            assertThatThrownBy(() ->
                    Hospital.builder()
                            .nombre(null)
                            .direccion("Calle 123")
                            .telefono("1234567890")
                            .build()
            ).isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("nombre");
        }

        @Test
        @DisplayName("Debe rechazar nombre vacío")
        void debeRechazarNombreVacio() {
            assertThatThrownBy(() ->
                    Hospital.builder()
                            .nombre("")
                            .direccion("Calle 123")
                            .telefono("1234567890")
                            .build()
            ).isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("nombre");
        }

        @Test
        @DisplayName("Debe rechazar dirección nula")
        void debeRechazarDireccionNula() {
            assertThatThrownBy(() ->
                    Hospital.builder()
                            .nombre("Hospital Test")
                            .direccion(null)
                            .telefono("1234567890")
                            .build()
            ).isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("dirección");
        }

        @Test
        @DisplayName("Debe rechazar teléfono nulo")
        void debeRechazarTelefonoNulo() {
            assertThatThrownBy(() ->
                    Hospital.builder()
                            .nombre("Hospital Test")
                            .direccion("Calle 123")
                            .telefono(null)
                            .build()
            ).isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("teléfono");
        }
    }

    @Nested
    @DisplayName("Gestión de Departamentos")
    class GestionDepartamentosTest {

        @Test
        @DisplayName("Debe agregar departamento correctamente")
        void debeAgregarDepartamentoCorrectamente() {
            Departamento depto = Departamento.builder()
                    .nombre("Cardiología")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            hospital.agregarDepartamento(depto);

            assertThat(hospital.getDepartamentos()).hasSize(1);
            assertThat(hospital.getDepartamentos()).contains(depto);
            assertThat(depto.getHospital()).isEqualTo(hospital);
        }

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

        @Test
        @DisplayName("No debe agregar departamento duplicado")
        void noDebeAgregarDepartamentoDuplicado() {
            Departamento depto = Departamento.builder()
                    .nombre("Traumatología")
                    .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                    .build();

            hospital.agregarDepartamento(depto);
            hospital.agregarDepartamento(depto);

            assertThat(hospital.getDepartamentos()).hasSize(1);
        }

        @Test
        @DisplayName("Debe ignorar departamento nulo")
        void debeIgnorarDepartamentoNulo() {
            hospital.agregarDepartamento(null);
            assertThat(hospital.getDepartamentos()).isEmpty();
        }

        @Test
        @DisplayName("Debe retornar lista inmutable de departamentos")
        void debeRetornarListaInmutableDepartamentos() {
            assertThatThrownBy(() ->
                    hospital.getDepartamentos().add(
                            Departamento.builder()
                                    .nombre("Test")
                                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                                    .build()
                    )
            ).isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    @DisplayName("Gestión de Pacientes")
    class GestionPacientesTest {

        @Test
        @DisplayName("Debe agregar paciente correctamente")
        void debeAgregarPacienteCorrectamente() {
            Paciente paciente = Paciente.builder()
                    .nombre("Juan")
                    .apellido("Pérez")
                    .dni("12345678")
                    .fechaNacimiento(LocalDate.of(1980, 5, 15))
                    .tipoSangre(TipoSangre.O_POSITIVO)
                    .telefono("011-1111-1111")
                    .direccion("Calle Test 123")
                    .build();

            hospital.agregarPaciente(paciente);

            assertThat(hospital.getPacientes()).hasSize(1);
            assertThat(hospital.getPacientes()).contains(paciente);
            assertThat(paciente.getHospital()).isEqualTo(hospital);
        }

        @Test
        @DisplayName("Debe mantener relación bidireccional al agregar paciente")
        void debeMantenerRelacionBidireccionalAlAgregarPaciente() {
            Paciente paciente = Paciente.builder()
                    .nombre("María")
                    .apellido("González")
                    .dni("87654321")
                    .fechaNacimiento(LocalDate.of(1992, 3, 20))
                    .tipoSangre(TipoSangre.A_POSITIVO)
                    .telefono("011-2222-2222")
                    .direccion("Av. Libertad 456")
                    .build();

            hospital.agregarPaciente(paciente);

            assertThat(paciente.getHospital()).isEqualTo(hospital);
            assertThat(hospital.getPacientes()).contains(paciente);
        }

        @Test
        @DisplayName("No debe agregar paciente duplicado")
        void noDebeAgregarPacienteDuplicado() {
            Paciente paciente = Paciente.builder()
                    .nombre("Carlos")
                    .apellido("López")
                    .dni("11223344")
                    .fechaNacimiento(LocalDate.of(1975, 8, 10))
                    .tipoSangre(TipoSangre.B_POSITIVO)
                    .telefono("011-3333-3333")
                    .direccion("Belgrano 789")
                    .build();

            hospital.agregarPaciente(paciente);
            hospital.agregarPaciente(paciente);

            assertThat(hospital.getPacientes()).hasSize(1);
        }

        @Test
        @DisplayName("Debe ignorar paciente nulo")
        void debeIgnorarPacienteNulo() {
            hospital.agregarPaciente(null);
            assertThat(hospital.getPacientes()).isEmpty();
        }

        @Test
        @DisplayName("Debe retornar lista inmutable de pacientes")
        void debeRetornarListaInmutablePacientes() {
            assertThatThrownBy(() ->
                    hospital.getPacientes().add(
                            Paciente.builder()
                                    .nombre("Test")
                                    .apellido("Test")
                                    .dni("99999999")
                                    .fechaNacimiento(LocalDate.of(1990, 1, 1))
                                    .tipoSangre(TipoSangre.O_POSITIVO)
                                    .telefono("011-9999-9999")
                                    .direccion("Test 999")
                                    .build()
                    )
            ).isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    @DisplayName("Consultas de Información")
    class ConsultasInformacionTest {

        @Test
        @DisplayName("Debe contar departamentos correctamente")
        void debeContarDepartamentosCorrectamente() {
            hospital.agregarDepartamento(Departamento.builder()
                    .nombre("Cardiología")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build());
            hospital.agregarDepartamento(Departamento.builder()
                    .nombre("Pediatría")
                    .especialidad(EspecialidadMedica.PEDIATRIA)
                    .build());

            assertThat(hospital.getDepartamentos()).hasSize(2);
        }

        @Test
        @DisplayName("Debe contar pacientes correctamente")
        void debeContarPacientesCorrectamente() {
            hospital.agregarPaciente(Paciente.builder()
                    .nombre("Ana")
                    .apellido("Martínez")
                    .dni("22334455")
                    .fechaNacimiento(LocalDate.of(1985, 6, 25))
                    .tipoSangre(TipoSangre.AB_POSITIVO)
                    .telefono("011-4444-4444")
                    .direccion("San Martín 100")
                    .build());
            hospital.agregarPaciente(Paciente.builder()
                    .nombre("Pedro")
                    .apellido("Sánchez")
                    .dni("33445566")
                    .fechaNacimiento(LocalDate.of(1990, 11, 30))
                    .tipoSangre(TipoSangre.O_NEGATIVO)
                    .telefono("011-5555-5555")
                    .direccion("Rivadavia 200")
                    .build());
            hospital.agregarPaciente(Paciente.builder()
                    .nombre("Laura")
                    .apellido("Fernández")
                    .dni("44556677")
                    .fechaNacimiento(LocalDate.of(1988, 2, 14))
                    .tipoSangre(TipoSangre.A_NEGATIVO)
                    .telefono("011-6666-6666")
                    .direccion("Corrientes 300")
                    .build());

            assertThat(hospital.getPacientes()).hasSize(3);
        }
    }

    @Nested
    @DisplayName("Aggregate Root Pattern")
    class AggregateRootPatternTest {

        @Test
        @DisplayName("Debe funcionar como raíz del agregado")
        void debeFuncionarComoRaizDelAgregado() {
            // Hospital controla el ciclo de vida de Departamentos y Pacientes
            Departamento depto = Departamento.builder()
                    .nombre("Cardiología")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            Paciente paciente = Paciente.builder()
                    .nombre("Diego")
                    .apellido("Torres")
                    .dni("55667788")
                    .fechaNacimiento(LocalDate.of(1995, 4, 8))
                    .tipoSangre(TipoSangre.B_NEGATIVO)
                    .telefono("011-7777-7777")
                    .direccion("Florida 400")
                    .build();

            hospital.agregarDepartamento(depto);
            hospital.agregarPaciente(paciente);

            // Verificar que todas las relaciones están correctamente establecidas
            assertThat(hospital.getDepartamentos()).contains(depto);
            assertThat(hospital.getPacientes()).contains(paciente);
            assertThat(depto.getHospital()).isEqualTo(hospital);
            assertThat(paciente.getHospital()).isEqualTo(hospital);
        }

        @Test
        @DisplayName("Debe mantener consistencia al reasignar departamento")
        void debeMantenerConsistenciaAlReasignarDepartamento() {
            Hospital otroHospital = Hospital.builder()
                    .nombre("Hospital Privado")
                    .direccion("Calle Secundaria 456")
                    .telefono("3519876543")
                    .build();

            Departamento depto = Departamento.builder()
                    .nombre("Traumatología")
                    .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                    .build();

            hospital.agregarDepartamento(depto);
            assertThat(hospital.getDepartamentos()).contains(depto);

            otroHospital.agregarDepartamento(depto);

            // El departamento ahora pertenece solo al segundo hospital
            assertThat(hospital.getDepartamentos()).doesNotContain(depto);
            assertThat(otroHospital.getDepartamentos()).contains(depto);
            assertThat(depto.getHospital()).isEqualTo(otroHospital);
        }
    }
}
