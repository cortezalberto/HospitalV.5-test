package org.example.entidades;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Clase abstracta que representa una Persona en el sistema hospitalario.
 * <p>
 * Esta clase sirve como superclase para {@link Medico} y {@link Paciente}, proporcionando
 * atributos y comportamiento común a ambas entidades. Utiliza la anotación {@code @MappedSuperclass}
 * de JPA para compartir campos con las clases hijas sin crear una tabla separada para Persona.
 * </p>
 *
 * <h2>Características Principales:</h2>
 * <ul>
 *   <li>Clase abstracta que NO se persiste como tabla independiente (@MappedSuperclass)</li>
 *   <li>Los campos se heredan y mapean en las tablas de las clases concretas (medicos, pacientes)</li>
 *   <li>Validación automática de DNI (7-8 dígitos numéricos) según estándar argentino</li>
 *   <li>Cálculo automático de edad basado en fecha de nacimiento</li>
 *   <li>Generación de nombre completo combinando nombre y apellido</li>
 * </ul>
 *
 * <h2>Patrón SuperBuilder:</h2>
 * <p>
 * Utiliza {@code @SuperBuilder} de Lombok para permitir herencia fluida del patrón Builder.
 * Las clases hijas (Medico, Paciente) pueden extender el builder agregando sus propios campos
 * manteniendo la funcionalidad de construcción fluida.
 * </p>
 *
 * <h2>Ejemplo de Uso:</h2>
 * <pre>{@code
 * // No se puede instanciar directamente (clase abstracta)
 * // Se usa a través de las clases concretas:
 *
 * Medico medico = Medico.builder()
 *     .nombre("Carlos")              // ← Campo heredado de Persona
 *     .apellido("González")          // ← Campo heredado de Persona
 *     .dni("12345678")               // ← Campo heredado de Persona
 *     .fechaNacimiento(LocalDate.of(1975, 5, 15))  // ← Campo heredado de Persona
 *     .tipoSangre(TipoSangre.A_POSITIVO)           // ← Campo heredado de Persona
 *     .numeroMatricula("MP-12345")   // ← Campo propio de Medico
 *     .especialidad(EspecialidadMedica.CARDIOLOGIA) // ← Campo propio de Medico
 *     .build();
 *
 * // Los métodos compartidos están disponibles:
 * String nombreCompleto = medico.getNombreCompleto(); // "Carlos González"
 * int edad = medico.getEdad(); // Calculado desde fechaNacimiento
 * }</pre>
 *
 * <h2>Persistencia JPA:</h2>
 * <ul>
 *   <li><b>Estrategia:</b> @MappedSuperclass (NO crea tabla propia)</li>
 *   <li><b>Herencia:</b> Los campos se mapean en las tablas de Medico y Paciente</li>
 *   <li><b>Constraint Unique:</b> DNI debe ser único en cada tabla hija</li>
 *   <li><b>Campos NOT NULL:</b> nombre, apellido, dni, fechaNacimiento, tipoSangre</li>
 * </ul>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Medico
 * @see Paciente
 * @see TipoSangre
 */
@Getter
@ToString
@SuperBuilder
@NoArgsConstructor
@MappedSuperclass
public abstract class Persona implements Serializable {
    /**
     * Nombre de la persona.
     * Campo obligatorio con máximo 100 caracteres.
     * Protegido (protected) para acceso desde clases hijas.
     * Ejemplos: "Carlos", "María", "Ana"
     */
    @Column(nullable = false, length = 100)
    protected String nombre;

    /**
     * Apellido de la persona.
     * Campo obligatorio con máximo 100 caracteres.
     * Protegido (protected) para acceso desde clases hijas.
     * Ejemplos: "González", "López", "Martínez"
     */
    @Column(nullable = false, length = 100)
    protected String apellido;

    /**
     * Documento Nacional de Identidad (DNI) de la persona.
     * <p>
     * Campo obligatorio y único que identifica a la persona en el sistema.
     * Debe cumplir con el formato argentino de 7 u 8 dígitos numéricos.
     * </p>
     * <p><b>IMPORTANTE:</b> Se valida con el patrón {@code \\d{7,8}} en {@link #validarDni(String)}</p>
     * <p>Ejemplos válidos: "12345678", "1234567"</p>
     *
     * @see #validarDni(String)
     */
    @Column(nullable = false, unique = true, length = 8)
    protected String dni;

    /**
     * Fecha de nacimiento de la persona.
     * Campo obligatorio usado para calcular la edad actual.
     * Almacenado como DATE en la base de datos (sin hora).
     *
     * @see #getEdad()
     */
    @Column(name = "fecha_nacimiento", nullable = false)
    protected LocalDate fechaNacimiento;

    /**
     * Tipo de sangre de la persona según el sistema ABO y Rh.
     * <p>
     * Campo obligatorio almacenado como String en la base de datos.
     * Valores posibles: A+, A-, B+, B-, AB+, AB-, O+, O-
     * </p>
     *
     * @see TipoSangre
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_sangre", nullable = false, length = 15)
    protected TipoSangre tipoSangre;

    /**
     * Constructor protegido usado por el SuperBuilder de las clases hijas.
     * <p>
     * Realiza las siguientes validaciones:
     * <ol>
     *   <li>Valida que nombre no sea nulo ni vacío usando {@link #validarString(String, String)}</li>
     *   <li>Valida que apellido no sea nulo ni vacío</li>
     *   <li>Valida formato de DNI (7-8 dígitos) usando {@link #validarDni(String)}</li>
     *   <li>Valida que fechaNacimiento no sea nula</li>
     *   <li>Valida que tipoSangre no sea nulo</li>
     * </ol>
     * </p>
     * <p><b>⚠️ IMPORTANTE:</b> Este constructor es llamado automáticamente por las clases hijas
     * (Medico, Paciente) a través de {@code super(builder)}.</p>
     *
     * @param builder instancia de PersonaBuilder con los valores heredados
     * @throws IllegalArgumentException si nombre, apellido o DNI son inválidos
     * @throws NullPointerException si fechaNacimiento o tipoSangre son nulos
     */
    protected Persona(PersonaBuilder<?, ?> builder) {
        // Validar y asignar nombre
        this.nombre = validarString(builder.nombre, "El nombre no puede ser nulo ni vacío");
        // Validar y asignar apellido
        this.apellido = validarString(builder.apellido, "El apellido no puede ser nulo ni vacío");
        // Validar formato de DNI (7-8 dígitos)
        this.dni = validarDni(builder.dni);
        // Validar que fecha de nacimiento no sea nula
        this.fechaNacimiento = Objects.requireNonNull(builder.fechaNacimiento, "La fecha de nacimiento no puede ser nula");
        // Validar que tipo de sangre no sea nulo
        this.tipoSangre = Objects.requireNonNull(builder.tipoSangre, "El tipo de sangre no puede ser nulo");
    }

    /**
     * Retorna el nombre completo de la persona concatenando nombre y apellido.
     * <p>
     * Este método es útil para mostrar la persona en interfaces de usuario
     * o reportes sin tener que concatenar manualmente.
     * </p>
     * <p>Formato: "{nombre} {apellido}"</p>
     *
     * @return nombre completo en formato "Nombre Apellido"
     */
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    /**
     * Calcula y retorna la edad actual de la persona en años.
     * <p>
     * El cálculo se basa en la diferencia entre el año actual y el año de nacimiento.
     * <b>NOTA:</b> Este es un cálculo simplificado que no considera el mes y día exactos,
     * por lo que puede tener una diferencia de ±1 año si el cumpleaños no ha ocurrido aún.
     * </p>
     *
     * @return edad en años (aproximada)
     */
    public int getEdad() {
        return LocalDate.now().getYear() - fechaNacimiento.getYear();
    }

    /**
     * Valida que un String no sea nulo ni vacío (sin considerar espacios en blanco).
     * <p>
     * Este método utilitario privado:
     * <ol>
     *   <li>Verifica que el valor no sea null usando {@link Objects#requireNonNull(Object, String)}</li>
     *   <li>Verifica que después de {@code trim()} no quede vacío</li>
     *   <li>Retorna el valor original si pasa las validaciones</li>
     * </ol>
     * </p>
     *
     * @param valor el string a validar
     * @param mensajeError mensaje personalizado para la excepción si falla la validación
     * @return el valor original si es válido
     * @throws NullPointerException si valor es null
     * @throws IllegalArgumentException si valor está vacío (solo espacios)
     */
    private String validarString(String valor, String mensajeError) {
        // Validar que no sea null
        Objects.requireNonNull(valor, mensajeError);
        // Validar que no esté vacío (sin espacios)
        if (valor.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }
        return valor;
    }

    /**
     * Valida que el DNI cumpla con el formato argentino de 7 u 8 dígitos numéricos.
     * <p>
     * Validaciones aplicadas:
     * <ul>
     *   <li>No puede ser null</li>
     *   <li>Debe contener exactamente 7 u 8 dígitos</li>
     *   <li>Solo dígitos numéricos (sin guiones, puntos ni espacios)</li>
     * </ul>
     * </p>
     * <p><b>Patrón regex:</b> {@code \\d{7,8}}</p>
     * <p>Ejemplos válidos: "12345678", "1234567"</p>
     * <p>Ejemplos inválidos: "123456" (muy corto), "123456789" (muy largo), "12.345.678" (tiene puntos)</p>
     *
     * @param dni el DNI a validar
     * @return el DNI validado
     * @throws NullPointerException si dni es null
     * @throws IllegalArgumentException si el formato es inválido
     */
    private String validarDni(String dni) {
        // Validar que no sea null
        Objects.requireNonNull(dni, "El DNI no puede ser nulo");
        // Validar formato: 7 u 8 dígitos numéricos
        if (!dni.matches("\\d{7,8}")) {
            throw new IllegalArgumentException("El DNI debe tener 7 u 8 dígitos");
        }
        return dni;
    }

}
