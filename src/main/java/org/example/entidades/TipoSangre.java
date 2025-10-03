package org.example.entidades;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enumeración de los tipos de sangre según el sistema ABO y factor Rh.
 * <p>
 * Define los 8 grupos sanguíneos posibles que puede tener una persona ({@link Medico} o {@link Paciente}).
 * Cada tipo tiene una descripción estándar para mostrar en interfaces de usuario y registros médicos.
 * </p>
 *
 * <h2>Sistema ABO y Factor Rh:</h2>
 * <p>
 * El sistema ABO clasifica la sangre según la presencia de antígenos A y B:
 * <ul>
 *   <li><b>Tipo A:</b> Tiene antígeno A</li>
 *   <li><b>Tipo B:</b> Tiene antígeno B</li>
 *   <li><b>Tipo AB:</b> Tiene ambos antígenos A y B (receptor universal)</li>
 *   <li><b>Tipo O:</b> No tiene antígenos A ni B (donante universal)</li>
 * </ul>
 * El factor Rh puede ser positivo (+) o negativo (-) según la presencia del antígeno RhD.
 * </p>
 *
 * <h2>Uso en el Sistema:</h2>
 * <ul>
 *   <li>Todos los {@link Medico}s y {@link Paciente}s deben tener un tipo de sangre registrado</li>
 *   <li>Es información crítica para emergencias médicas y transfusiones</li>
 *   <li>Se almacena en la tabla de personas como campo obligatorio</li>
 * </ul>
 *
 * <h2>Ejemplo de Uso:</h2>
 * <pre>{@code
 * // Crear paciente con tipo de sangre
 * Paciente paciente = Paciente.builder()
 *     .nombre("María")
 *     .apellido("López")
 *     .tipoSangre(TipoSangre.A_POSITIVO)
 *     // ... otros campos
 *     .build();
 *
 * // Obtener descripción legible
 * String tipo = paciente.getTipoSangre().getDescripcion(); // "A+"
 * }</pre>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Persona
 * @see Medico
 * @see Paciente
 */
@RequiredArgsConstructor
@Getter
public enum TipoSangre {
    /** Tipo de sangre A con factor Rh positivo */
    A_POSITIVO("A+"),

    /** Tipo de sangre A con factor Rh negativo */
    A_NEGATIVO("A-"),

    /** Tipo de sangre B con factor Rh positivo */
    B_POSITIVO("B+"),

    /** Tipo de sangre B con factor Rh negativo */
    B_NEGATIVO("B-"),

    /** Tipo de sangre AB con factor Rh positivo (receptor universal) */
    AB_POSITIVO("AB+"),

    /** Tipo de sangre AB con factor Rh negativo */
    AB_NEGATIVO("AB-"),

    /** Tipo de sangre O con factor Rh positivo (donante universal para Rh+) */
    O_POSITIVO("O+"),

    /** Tipo de sangre O con factor Rh negativo (donante universal) */
    O_NEGATIVO("O-");

    /**
     * Descripción estándar del tipo de sangre.
     * Formato: Grupo ABO seguido del factor Rh (+ o -)
     * Ejemplos: "A+", "O-", "AB+"
     */
    private final String descripcion;
}
