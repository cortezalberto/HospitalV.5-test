package org.example.entidades;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitarios para la clase abstracta Persona.
 * Utiliza Medico como clase concreta para probar la funcionalidad heredada.
 */
@DisplayName("Persona Tests")
class PersonaTest {

    @Nested
    @DisplayName("Validación de DNI")
    class ValidacionDNITest {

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
        @DisplayName("Debe aceptar DNI válido de 7 dígitos")
        void debeAceptarDNI7Digitos() {
            assertThatNoException().isThrownBy(() ->
                    Medico.builder()
                            .nombre("María")
                            .apellido("González")
                            .dni("1234567")
                            .fechaNacimiento(LocalDate.of(1985, 5, 15))
                            .tipoSangre(TipoSangre.A_POSITIVO)
                            .numeroMatricula("MP-67890")
                            .especialidad(EspecialidadMedica.PEDIATRIA)
                            .build()
            );
        }

        @Test
        @DisplayName("Debe rechazar DNI con menos de 7 dígitos")
        void debeRechazarDNIMenosDe7Digitos() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre("Carlos")
                            .apellido("López")
                            .dni("123456")
                            .fechaNacimiento(LocalDate.of(1990, 3, 20))
                            .tipoSangre(TipoSangre.B_POSITIVO)
                            .numeroMatricula("MP-11111")
                            .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                            .build()
            ).isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("DNI");
        }

        @Test
        @DisplayName("Debe rechazar DNI con más de 8 dígitos")
        void debeRechazarDNIMasDe8Digitos() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre("Ana")
                            .apellido("Martínez")
                            .dni("123456789")
                            .fechaNacimiento(LocalDate.of(1992, 7, 10))
                            .tipoSangre(TipoSangre.AB_POSITIVO)
                            .numeroMatricula("MP-22222")
                            .especialidad(EspecialidadMedica.CARDIOLOGIA)
                            .build()
            ).isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("DNI");
        }

        @Test
        @DisplayName("Debe rechazar DNI con caracteres no numéricos")
        void debeRechazarDNINoNumerico() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre("Pedro")
                            .apellido("Sánchez")
                            .dni("1234567A")
                            .fechaNacimiento(LocalDate.of(1988, 11, 5))
                            .tipoSangre(TipoSangre.O_NEGATIVO)
                            .numeroMatricula("MP-33333")
                            .especialidad(EspecialidadMedica.PEDIATRIA)
                            .build()
            ).isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("DNI");
        }

        @Test
        @DisplayName("Debe rechazar DNI nulo")
        void debeRechazarDNINulo() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre("Laura")
                            .apellido("Fernández")
                            .dni(null)
                            .fechaNacimiento(LocalDate.of(1995, 2, 14))
                            .tipoSangre(TipoSangre.A_NEGATIVO)
                            .numeroMatricula("MP-44444")
                            .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                            .build()
            ).isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Debe rechazar DNI vacío")
        void debeRechazarDNIVacio() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre("Diego")
                            .apellido("Rodríguez")
                            .dni("")
                            .fechaNacimiento(LocalDate.of(1987, 9, 30))
                            .tipoSangre(TipoSangre.B_NEGATIVO)
                            .numeroMatricula("MP-55555")
                            .especialidad(EspecialidadMedica.CARDIOLOGIA)
                            .build()
            ).isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("DNI");
        }
    }

    @Nested
    @DisplayName("Validación de Nombre y Apellido")
    class ValidacionNombreApellidoTest {

        @Test
        @DisplayName("Debe aceptar nombre y apellido válidos")
        void debeAceptarNombreApellidoValidos() {
            Medico medico = Medico.builder()
                    .nombre("Roberto")
                    .apellido("Gómez")
                    .dni("11223344")
                    .fechaNacimiento(LocalDate.of(1975, 4, 22))
                    .tipoSangre(TipoSangre.O_POSITIVO)
                    .numeroMatricula("MP-66666")
                    .especialidad(EspecialidadMedica.PEDIATRIA)
                    .build();

            assertThat(medico.getNombre()).isEqualTo("Roberto");
            assertThat(medico.getApellido()).isEqualTo("Gómez");
        }

        @Test
        @DisplayName("Debe rechazar nombre nulo")
        void debeRechazarNombreNulo() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre(null)
                            .apellido("Torres")
                            .dni("22334455")
                            .fechaNacimiento(LocalDate.of(1982, 6, 18))
                            .tipoSangre(TipoSangre.A_POSITIVO)
                            .numeroMatricula("MP-77777")
                            .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                            .build()
            ).isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("nombre");
        }

        @Test
        @DisplayName("Debe rechazar apellido nulo")
        void debeRechazarApellidoNulo() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre("Lucía")
                            .apellido(null)
                            .dni("33445566")
                            .fechaNacimiento(LocalDate.of(1991, 12, 8))
                            .tipoSangre(TipoSangre.B_POSITIVO)
                            .numeroMatricula("MP-88888")
                            .especialidad(EspecialidadMedica.CARDIOLOGIA)
                            .build()
            ).isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("apellido");
        }

        @Test
        @DisplayName("Debe rechazar nombre vacío")
        void debeRechazarNombreVacio() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre("")
                            .apellido("Ramírez")
                            .dni("44556677")
                            .fechaNacimiento(LocalDate.of(1986, 3, 25))
                            .tipoSangre(TipoSangre.AB_POSITIVO)
                            .numeroMatricula("MP-99999")
                            .especialidad(EspecialidadMedica.PEDIATRIA)
                            .build()
            ).isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("nombre");
        }

        @Test
        @DisplayName("Debe rechazar apellido vacío")
        void debeRechazarApellidoVacio() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre("Fernando")
                            .apellido("")
                            .dni("55667788")
                            .fechaNacimiento(LocalDate.of(1993, 8, 12))
                            .tipoSangre(TipoSangre.O_NEGATIVO)
                            .numeroMatricula("MP-10101")
                            .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                            .build()
            ).isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("apellido");
        }
    }

    @Nested
    @DisplayName("Cálculo de Edad")
    class CalculoEdadTest {

        @Test
        @DisplayName("Debe calcular edad correctamente")
        void debeCalcularEdadCorrectamente() {
            LocalDate fechaNacimiento = LocalDate.now().minusYears(45);
            Medico medico = Medico.builder()
                    .nombre("Gabriela")
                    .apellido("Herrera")
                    .dni("66778899")
                    .fechaNacimiento(fechaNacimiento)
                    .tipoSangre(TipoSangre.A_POSITIVO)
                    .numeroMatricula("MP-20202")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            assertThat(medico.getEdad()).isEqualTo(45);
        }

        @Test
        @DisplayName("Debe calcular edad 0 para recién nacido")
        void debeCalcularEdadCeroParaRecienNacido() {
            LocalDate fechaNacimiento = LocalDate.now();
            Medico medico = Medico.builder()
                    .nombre("Bebé")
                    .apellido("Test")
                    .dni("77889900")
                    .fechaNacimiento(fechaNacimiento)
                    .tipoSangre(TipoSangre.B_POSITIVO)
                    .numeroMatricula("MP-30303")
                    .especialidad(EspecialidadMedica.PEDIATRIA)
                    .build();

            assertThat(medico.getEdad()).isEqualTo(0);
        }

        @Test
        @DisplayName("Debe rechazar fecha de nacimiento nula")
        void debeRechazarFechaNacimientoNula() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre("Santiago")
                            .apellido("Morales")
                            .dni("88990011")
                            .fechaNacimiento(null)
                            .tipoSangre(TipoSangre.AB_POSITIVO)
                            .numeroMatricula("MP-40404")
                            .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                            .build()
            ).isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("fecha de nacimiento");
        }
    }

    @Nested
    @DisplayName("Nombre Completo")
    class NombreCompletoTest {

        @Test
        @DisplayName("Debe generar nombre completo correctamente")
        void debeGenerarNombreCompletoCorrectamente() {
            Medico medico = Medico.builder()
                    .nombre("Valentina")
                    .apellido("Castro")
                    .dni("99001122")
                    .fechaNacimiento(LocalDate.of(1989, 5, 7))
                    .tipoSangre(TipoSangre.O_POSITIVO)
                    .numeroMatricula("MP-50505")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            assertThat(medico.getNombreCompleto()).isEqualTo("Valentina Castro");
        }

        @Test
        @DisplayName("Debe generar nombre completo con nombres compuestos")
        void debeGenerarNombreCompletoConNombresCompuestos() {
            Medico medico = Medico.builder()
                    .nombre("María José")
                    .apellido("Del Valle")
                    .dni("10111213")
                    .fechaNacimiento(LocalDate.of(1984, 10, 23))
                    .tipoSangre(TipoSangre.A_NEGATIVO)
                    .numeroMatricula("MP-60606")
                    .especialidad(EspecialidadMedica.PEDIATRIA)
                    .build();

            assertThat(medico.getNombreCompleto()).isEqualTo("María José Del Valle");
        }
    }

    @Nested
    @DisplayName("Tipo de Sangre")
    class TipoSangreTest {

        @Test
        @DisplayName("Debe aceptar todos los tipos de sangre válidos")
        void debeAceptarTodosTiposSangreValidos() {
            for (TipoSangre tipo : TipoSangre.values()) {
                assertThatNoException().isThrownBy(() ->
                        Medico.builder()
                                .nombre("Test")
                                .apellido("Tipo" + tipo)
                                .dni("11223344")
                                .fechaNacimiento(LocalDate.of(1980, 1, 1))
                                .tipoSangre(tipo)
                                .numeroMatricula("MP-70707")
                                .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                                .build()
                );
            }
        }

        @Test
        @DisplayName("Debe rechazar tipo de sangre nulo")
        void debeRechazarTipoSangreNulo() {
            assertThatThrownBy(() ->
                    Medico.builder()
                            .nombre("Andrés")
                            .apellido("Vega")
                            .dni("12131415")
                            .fechaNacimiento(LocalDate.of(1978, 7, 19))
                            .tipoSangre(null)
                            .numeroMatricula("MP-80808")
                            .especialidad(EspecialidadMedica.CARDIOLOGIA)
                            .build()
            ).isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("tipo de sangre");
        }
    }
}
