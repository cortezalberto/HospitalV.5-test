package org.example.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value Object que representa la matrícula profesional de un médico.
 * <p>
 * La matrícula es un identificador único que acredita a un profesional de la salud
 * para ejercer la medicina. Este objeto se embebe en la entidad {@link Medico}
 * usando la anotación {@code @Embeddable}.
 * </p>
 *
 * <h2>Características del Value Object:</h2>
 * <ul>
 *   <li>Inmutable: una vez creado, el número de matrícula no puede modificarse</li>
 *   <li>Embebido: se almacena como parte de la tabla medicos (no tabla propia)</li>
 *   <li>Validación automática de formato en el constructor</li>
 *   <li>Formato requerido: "MP-" seguido de 4 a 6 dígitos</li>
 * </ul>
 *
 * <h2>Patrón Value Object (DDD):</h2>
 * <p>
 * Siguiendo Domain-Driven Design, Matricula es un Value Object que:
 * <ul>
 *   <li>Encapsula un concepto del dominio con validación propia</li>
 *   <li>No tiene identidad propia (se identifica por su valor)</li>
 *   <li>Es inmutable para garantizar integridad</li>
 * </ul>
 * </p>
 *
 * <h2>Formato de Matrícula:</h2>
 * <p><b>Patrón regex:</b> {@code MP-\\d{4,6}}</p>
 * <ul>
 *   <li><b>Prefijo:</b> "MP-" (Matrícula Profesional)</li>
 *   <li><b>Número:</b> 4 a 6 dígitos numéricos</li>
 * </ul>
 * <p>Ejemplos válidos: "MP-1234", "MP-12345", "MP-123456"</p>
 * <p>Ejemplos inválidos: "MP-123" (muy corto), "MP-1234567" (muy largo), "12345" (sin prefijo)</p>
 *
 * <h2>Ejemplo de Uso:</h2>
 * <pre>{@code
 * // La matrícula se crea automáticamente al construir un Medico
 * Medico medico = Medico.builder()
 *     .numeroMatricula("MP-12345")  // ← Se valida y crea la Matricula
 *     // ... otros campos
 *     .build();
 *
 * // Acceder a la matrícula
 * Matricula matricula = medico.getMatricula();
 * String numero = matricula.getNumero(); // "MP-12345"
 *
 * // ❌ INCORRECTO: No se puede crear con formato inválido
 * new Matricula("12345");  // ← Lanza IllegalArgumentException
 * }</pre>
 *
 * <h2>Persistencia JPA:</h2>
 * <ul>
 *   <li><b>Estrategia:</b> @Embeddable (se almacena en tabla medicos)</li>
 *   <li><b>Columna:</b> numero_matricula en tabla medicos</li>
 *   <li><b>Constraint:</b> NOT NULL, UNIQUE (cada médico tiene matrícula única)</li>
 * </ul>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Medico
 */
@Embeddable
@Getter
@ToString
@NoArgsConstructor
public class Matricula implements Serializable {
    /**
     * Número de matrícula profesional.
     * <p>
     * Campo obligatorio y único que identifica al médico en el registro profesional.
     * Formato requerido: "MP-" seguido de 4 a 6 dígitos (ej: "MP-12345")
     * </p>
     * <p><b>IMPORTANTE:</b> Se valida automáticamente en el constructor {@link #Matricula(String)}</p>
     *
     * @see #validarMatricula(String)
     */
    @Column(name = "numero_matricula", nullable = false, unique = true, length = 20)
    private String numero;

    /**
     * Constructor que crea una Matricula validando el formato.
     * <p>
     * Este constructor es llamado automáticamente por el constructor de {@link Medico}
     * cuando se usa el builder con el campo {@code numeroMatricula}.
     * </p>
     * <p><b>Historia de Usuario:</b> HU-007 - Registrar Médico con Matrícula</p>
     *
     * @param numero número de matrícula en formato "MP-XXXXX"
     * @throws NullPointerException si numero es null
     * @throws IllegalArgumentException si el formato es inválido
     * @see #validarMatricula(String)
     */
    public Matricula(String numero) {
        this.numero = validarMatricula(numero);
    }

    /**
     * Valida que el número de matrícula cumpla con el formato requerido.
     * <p>
     * Validaciones aplicadas:
     * <ul>
     *   <li>No puede ser null</li>
     *   <li>Debe comenzar con "MP-"</li>
     *   <li>Debe tener 4 a 6 dígitos después del prefijo</li>
     *   <li>Solo dígitos numéricos (sin letras ni caracteres especiales)</li>
     * </ul>
     * </p>
     * <p><b>Patrón regex:</b> {@code MP-\\d{4,6}}</p>
     *
     * @param numero el número de matrícula a validar
     * @return el número validado
     * @throws NullPointerException si numero es null
     * @throws IllegalArgumentException si el formato es inválido
     */
    private String validarMatricula(String numero) {
        // Validar que no sea null
        Objects.requireNonNull(numero, "El número de matrícula no puede ser nulo");
        // Validar formato: MP- seguido de 4 a 6 dígitos
        if (!numero.matches("MP-\\d{4,6}")) {
            throw new IllegalArgumentException("Formato de matrícula inválido. Debe ser como MP-12345");
        }
        return numero;
    }

}
