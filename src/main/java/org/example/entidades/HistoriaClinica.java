package org.example.entidades;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa el historial clínico completo de un paciente en el sistema hospitalario.
 * <p>
 * La historia clínica es un documento médico esencial que registra toda la información
 * relevante sobre la salud del paciente, incluyendo diagnósticos, tratamientos y alergias.
 * Cada paciente tiene exactamente una historia clínica asociada que se crea automáticamente
 * al registrar al paciente en el sistema.
 * </p>
 *
 * <h2>Características principales:</h2>
 * <ul>
 *   <li>Relación 1:1 con Paciente (única e inmutable)</li>
 *   <li>Número de historia único generado automáticamente</li>
 *   <li>Fecha de creación para auditoría</li>
 *   <li>Registro acumulativo de diagnósticos médicos</li>
 *   <li>Registro de tratamientos prescritos</li>
 *   <li>Registro de alergias del paciente</li>
 * </ul>
 *
 * <h2>Relación JPA:</h2>
 * <ul>
 *   <li><b>OneToOne con Paciente:</b> Cada historia clínica pertenece a un único paciente</li>
 *   <li><b>Constraint UNIQUE:</b> Garantiza que cada paciente tenga solo una historia clínica</li>
 * </ul>
 *
 * <h2>Colecciones JPA (@ElementCollection):</h2>
 * <p>
 * Los diagnósticos, tratamientos y alergias se almacenan como colecciones simples
 * de Strings en tablas separadas mediante {@code @ElementCollection}:
 * </p>
 * <ul>
 *   <li><b>Tabla diagnosticos:</b> Almacena los diagnósticos médicos</li>
 *   <li><b>Tabla tratamientos:</b> Almacena los tratamientos prescritos</li>
 *   <li><b>Tabla alergias:</b> Almacena las alergias conocidas</li>
 * </ul>
 *
 * <h2>Patrón Builder Manual:</h2>
 * <p>
 * Esta clase implementa un patrón Builder manual con generación automática del
 * número de historia. Las colecciones se inicializan en el constructor.
 * </p>
 *
 * <h2>Creación automática:</h2>
 * <p>
 * <b>⚠️ CRÍTICO:</b> Las instancias de HistoriaClinica se crean AUTOMÁTICAMENTE
 * en el constructor de Paciente. NUNCA cree manualmente una HistoriaClinica para
 * un paciente existente, ya que violará el constraint UNIQUE de base de datos.
 * </p>
 *
 * <h3>Ejemplo de uso correcto:</h3>
 * <pre>{@code
 * // Al crear un paciente, la historia clínica se crea automáticamente
 * Paciente paciente = Paciente.builder()
 *     .nombre("Juan")
 *     .apellido("Pérez")
 *     .dni("12345678")
 *     .fechaNacimiento(LocalDate.of(1985, 5, 15))
 *     .tipoSangre(TipoSangre.O_POSITIVO)
 *     .build();
 *
 * // Acceder a la historia clínica ya creada
 * HistoriaClinica historia = paciente.getHistoriaClinica();
 *
 * // Agregar información médica
 * historia.agregarDiagnostico("Hipertensión arterial");
 * historia.agregarTratamiento("Enalapril 10mg cada 12 horas");
 * historia.agregarAlergia("Penicilina");
 *
 * // ❌ NUNCA HACER ESTO (violará constraint UNIQUE):
 * // HistoriaClinica nueva = HistoriaClinica.builder()
 * //     .paciente(paciente)  // ERROR: paciente ya tiene historia
 * //     .build();
 * }</pre>
 *
 * <h2>Número de historia:</h2>
 * <p>
 * Se genera automáticamente con el formato: {@code HC-{DNI}-{timestamp}}
 * <br>Ejemplo: {@code HC-12345678-1698765432000}
 * </p>
 *
 * <h2>Persistencia JPA:</h2>
 * <ul>
 *   <li><b>Tabla:</b> historias_clinicas</li>
 *   <li><b>ID:</b> Generado automáticamente (IDENTITY)</li>
 *   <li><b>Constraint UNIQUE:</b> columna paciente_id</li>
 *   <li><b>Colecciones:</b> Almacenadas en tablas separadas con @ElementCollection</li>
 * </ul>
 *
 * <p><b>⚠️ IMPORTANTE:</b> Esta clase usa un patrón Builder manual. NO intente
 * agregar {@code @Builder.Default} en las colecciones. Las colecciones se
 * inicializan explícitamente en el constructor.</p>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Paciente
 * @see Paciente#getHistoriaClinica()
 */
@Entity
@Table(name = "historias_clinicas")
@Getter
@ToString(exclude = {"paciente"})
@NoArgsConstructor
public class HistoriaClinica implements Serializable {
    /**
     * Identificador único de la historia clínica en la base de datos.
     * <p>
     * Generado automáticamente por la estrategia IDENTITY.
     * </p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Número único que identifica esta historia clínica en el sistema.
     * <p>
     * Se genera automáticamente con el formato: {@code HC-{DNI}-{timestamp}}
     * <br>Ejemplo: {@code HC-12345678-1698765432000}
     * </p>
     *
     * <p><b>Restricciones JPA:</b></p>
     * <ul>
     *   <li>nullable = false</li>
     *   <li>unique = true</li>
     *   <li>length = 50</li>
     * </ul>
     *
     * @see #generarNumeroHistoria()
     */
    @Column(name = "numero_historia", nullable = false, unique = true, length = 50)
    private String numeroHistoria;

    /**
     * Paciente al que pertenece esta historia clínica.
     * <p>
     * Relación OneToOne única e inmutable. Cada paciente tiene exactamente una
     * historia clínica, y cada historia clínica pertenece a un único paciente.
     * </p>
     *
     * <p><b>Relación JPA:</b></p>
     * <ul>
     *   <li>OneToOne: Relación uno a uno con Paciente</li>
     *   <li>Fetch: LAZY (cargado bajo demanda)</li>
     *   <li>JoinColumn: paciente_id (obligatorio y único)</li>
     *   <li>Constraint UNIQUE: Garantiza que cada paciente tenga solo una historia</li>
     * </ul>
     *
     * <p><b>⚠️ CRÍTICO:</b> El constraint UNIQUE en paciente_id impide crear múltiples
     * historias clínicas para el mismo paciente. Esta historia se crea automáticamente
     * en el constructor de Paciente.</p>
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false, unique = true)
    private Paciente paciente;

    /**
     * Fecha y hora de creación de la historia clínica.
     * <p>
     * Se establece automáticamente al momento de crear la historia clínica,
     * usando {@code LocalDateTime.now()} si no se especifica explícitamente.
     * Sirve para fines de auditoría y seguimiento histórico.
     * </p>
     *
     * <p><b>Restricciones JPA:</b></p>
     * <ul>
     *   <li>nullable = false</li>
     *   <li>Columna: fecha_creacion</li>
     * </ul>
     */
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Lista de diagnósticos médicos registrados para el paciente.
     * <p>
     * Cada entrada representa un diagnóstico médico realizado en alguna consulta.
     * Los diagnósticos se acumulan a lo largo del tiempo, manteniendo un registro
     * histórico completo de las condiciones médicas del paciente.
     * </p>
     *
     * <p><b>Almacenamiento JPA:</b></p>
     * <ul>
     *   <li>@ElementCollection: Colección de valores simples (Strings)</li>
     *   <li>Tabla: diagnosticos</li>
     *   <li>Join column: historia_clinica_id</li>
     *   <li>Column: diagnostico (max 500 caracteres)</li>
     *   <li>Fetch: LAZY (cargado bajo demanda)</li>
     * </ul>
     *
     * <p><b>⚠️ IMPORTANTE:</b> No manipule esta lista directamente. Use
     * {@link #agregarDiagnostico(String)} para agregar diagnósticos.</p>
     *
     * @see #agregarDiagnostico(String)
     * @see #getDiagnosticos()
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "diagnosticos", joinColumns = @JoinColumn(name = "historia_clinica_id"))
    @Column(name = "diagnostico", length = 500)
    private List<String> diagnosticos = new ArrayList<>();

    /**
     * Lista de tratamientos prescritos al paciente.
     * <p>
     * Cada entrada representa un tratamiento médico prescrito, incluyendo
     * medicamentos, terapias, cirugías u otros procedimientos. Se mantiene
     * un registro histórico completo de todos los tratamientos.
     * </p>
     *
     * <p><b>Almacenamiento JPA:</b></p>
     * <ul>
     *   <li>@ElementCollection: Colección de valores simples (Strings)</li>
     *   <li>Tabla: tratamientos</li>
     *   <li>Join column: historia_clinica_id</li>
     *   <li>Column: tratamiento (max 500 caracteres)</li>
     *   <li>Fetch: LAZY (cargado bajo demanda)</li>
     * </ul>
     *
     * <p><b>⚠️ IMPORTANTE:</b> No manipule esta lista directamente. Use
     * {@link #agregarTratamiento(String)} para agregar tratamientos.</p>
     *
     * @see #agregarTratamiento(String)
     * @see #getTratamientos()
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "tratamientos", joinColumns = @JoinColumn(name = "historia_clinica_id"))
    @Column(name = "tratamiento", length = 500)
    private List<String> tratamientos = new ArrayList<>();

    /**
     * Lista de alergias conocidas del paciente.
     * <p>
     * Registro crítico para la seguridad del paciente. Incluye alergias a
     * medicamentos, alimentos, sustancias ambientales u otros alérgenos.
     * Esta información es vital para evitar prescripciones peligrosas.
     * </p>
     *
     * <p><b>Almacenamiento JPA:</b></p>
     * <ul>
     *   <li>@ElementCollection: Colección de valores simples (Strings)</li>
     *   <li>Tabla: alergias</li>
     *   <li>Join column: historia_clinica_id</li>
     *   <li>Column: alergia (max 200 caracteres)</li>
     *   <li>Fetch: LAZY (cargado bajo demanda)</li>
     * </ul>
     *
     * <p><b>⚠️ CRÍTICO:</b> La información de alergias es esencial para la
     * seguridad del paciente. Debe ser verificada antes de prescribir cualquier
     * medicamento o tratamiento.</p>
     *
     * <p><b>⚠️ IMPORTANTE:</b> No manipule esta lista directamente. Use
     * {@link #agregarAlergia(String)} para agregar alergias.</p>
     *
     * @see #agregarAlergia(String)
     * @see #getAlergias()
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "alergias", joinColumns = @JoinColumn(name = "historia_clinica_id"))
    @Column(name = "alergia", length = 200)
    private List<String> alergias = new ArrayList<>();

    /**
     * Constructor privado que recibe un builder para crear instancias de HistoriaClinica.
     * <p>
     * Este constructor realiza las siguientes operaciones:
     * </p>
     * <ol>
     *   <li>Inicializa las tres colecciones (diagnósticos, tratamientos, alergias)</li>
     *   <li>Valida y asigna el paciente</li>
     *   <li>Establece la fecha de creación (actual si no se especifica)</li>
     *   <li>Genera automáticamente el número de historia</li>
     * </ol>
     *
     * <p><b>⚠️ CRÍTICO:</b> La inicialización explícita de las colecciones es
     * obligatoria porque esta clase usa un builder manual, NO {@code @Builder} de Lombok.</p>
     *
     * @param builder El builder con los datos para construir la historia clínica
     * @throws NullPointerException si el paciente es nulo
     */
    private HistoriaClinica(HistoriaClinicaBuilder builder) {
        this.diagnosticos = new ArrayList<>();
        this.tratamientos = new ArrayList<>();
        this.alergias = new ArrayList<>();
        this.paciente = Objects.requireNonNull(builder.paciente, "El paciente no puede ser nulo");
        this.fechaCreacion = builder.fechaCreacion != null ? builder.fechaCreacion : LocalDateTime.now();
        this.numeroHistoria = generarNumeroHistoria();
    }

    /**
     * Builder manual para la construcción fluida de instancias de HistoriaClinica.
     * <p>
     * Este patrón permite crear objetos HistoriaClinica de manera clara y legible.
     * </p>
     *
     * <h3>Ejemplo de uso:</h3>
     * <pre>{@code
     * HistoriaClinica historia = HistoriaClinica.builder()
     *     .paciente(paciente)
     *     .build();
     * }</pre>
     *
     * <p><b>⚠️ IMPORTANTE:</b> En la práctica, NO debería usar este builder directamente.
     * Las historias clínicas se crean automáticamente en el constructor de Paciente.</p>
     */
    public static class HistoriaClinicaBuilder {
        private Paciente paciente;
        private LocalDateTime fechaCreacion;

        /**
         * Establece el paciente propietario de esta historia clínica.
         *
         * @param paciente El paciente al que pertenece la historia
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public HistoriaClinicaBuilder paciente(Paciente paciente) {
            this.paciente = paciente;
            return this;
        }

        /**
         * Establece la fecha de creación de la historia clínica.
         * <p>
         * Si no se especifica, se usará la fecha y hora actual.
         * </p>
         *
         * @param fechaCreacion La fecha de creación personalizada
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public HistoriaClinicaBuilder fechaCreacion(LocalDateTime fechaCreacion) {
            this.fechaCreacion = fechaCreacion;
            return this;
        }

        /**
         * Construye y valida una nueva instancia de HistoriaClinica.
         *
         * @return Una nueva instancia de HistoriaClinica completamente inicializada
         * @throws NullPointerException si el paciente es nulo
         */
        public HistoriaClinica build() {
            return new HistoriaClinica(this);
        }
    }

    /**
     * Crea y retorna una nueva instancia del builder de HistoriaClinica.
     * <p>
     * Este es el punto de entrada para usar el patrón Builder con esta clase.
     * </p>
     *
     * @return Una nueva instancia de HistoriaClinicaBuilder
     */
    public static HistoriaClinicaBuilder builder() {
        return new HistoriaClinicaBuilder();
    }

    /**
     * Genera un número único de historia clínica.
     * <p>
     * El formato generado es: {@code HC-{DNI}-{timestamp}}
     * donde timestamp es el valor de {@code System.currentTimeMillis()}.
     * </p>
     *
     * <h3>Ejemplo de número generado:</h3>
     * <pre>
     * HC-12345678-1698765432000
     * </pre>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Este método se invoca automáticamente en el constructor.
     * No debe ser llamado manualmente.</p>
     *
     * @return El número de historia generado
     */
    private String generarNumeroHistoria() {
        return "HC-" + paciente.getDni() + "-" + System.currentTimeMillis();
    }

    /**
     * Agrega un diagnóstico médico a la historia clínica.
     * <p>
     * El diagnóstico solo se agrega si no es nulo ni está vacío después de trim.
     * Los diagnósticos se almacenan de forma acumulativa para mantener el
     * historial médico completo del paciente.
     * </p>
     *
     * <h3>Ejemplo de uso:</h3>
     * <pre>{@code
     * historia.agregarDiagnostico("Hipertensión arterial");
     * historia.agregarDiagnostico("Diabetes tipo 2");
     * }</pre>
     *
     * @param diagnostico El diagnóstico médico a agregar (max 500 caracteres)
     */
    public void agregarDiagnostico(String diagnostico) {
        if (diagnostico != null && !diagnostico.trim().isEmpty()) {
            diagnosticos.add(diagnostico);
        }
    }

    /**
     * Agrega un tratamiento médico a la historia clínica.
     * <p>
     * El tratamiento solo se agrega si no es nulo ni está vacío después de trim.
     * Los tratamientos se almacenan de forma acumulativa para mantener el
     * registro completo de todos los tratamientos prescritos.
     * </p>
     *
     * <h3>Ejemplo de uso:</h3>
     * <pre>{@code
     * historia.agregarTratamiento("Enalapril 10mg cada 12 horas");
     * historia.agregarTratamiento("Dieta baja en sodio");
     * }</pre>
     *
     * @param tratamiento El tratamiento médico a agregar (max 500 caracteres)
     */
    public void agregarTratamiento(String tratamiento) {
        if (tratamiento != null && !tratamiento.trim().isEmpty()) {
            tratamientos.add(tratamiento);
        }
    }

    /**
     * Agrega una alergia conocida a la historia clínica.
     * <p>
     * La alergia solo se agrega si no es nula ni está vacía después de trim.
     * Esta información es crítica para la seguridad del paciente y debe ser
     * verificada antes de cualquier prescripción médica.
     * </p>
     *
     * <h3>Ejemplo de uso:</h3>
     * <pre>{@code
     * historia.agregarAlergia("Penicilina");
     * historia.agregarAlergia("Maní");
     * }</pre>
     *
     * <p><b>⚠️ CRÍTICO:</b> Esta información debe ser consultada antes de
     * prescribir medicamentos para evitar reacciones alérgicas graves.</p>
     *
     * @param alergia La alergia a agregar (max 200 caracteres)
     */
    public void agregarAlergia(String alergia) {
        if (alergia != null && !alergia.trim().isEmpty()) {
            alergias.add(alergia);
        }
    }

    /**
     * Retorna una lista inmutable de todos los diagnósticos registrados.
     * <p>
     * La lista retornada es una copia inmutable para prevenir modificaciones
     * externas que comprometan la integridad del historial médico.
     * </p>
     *
     * @return Lista inmutable de diagnósticos, puede estar vacía pero nunca null
     */
    public List<String> getDiagnosticos() {
        return Collections.unmodifiableList(diagnosticos);
    }

    /**
     * Retorna una lista inmutable de todos los tratamientos registrados.
     * <p>
     * La lista retornada es una copia inmutable para prevenir modificaciones
     * externas que comprometan la integridad del historial médico.
     * </p>
     *
     * @return Lista inmutable de tratamientos, puede estar vacía pero nunca null
     */
    public List<String> getTratamientos() {
        return Collections.unmodifiableList(tratamientos);
    }

    /**
     * Retorna una lista inmutable de todas las alergias registradas.
     * <p>
     * La lista retornada es una copia inmutable para prevenir modificaciones
     * externas que comprometan la integridad del historial médico.
     * </p>
     *
     * <p><b>⚠️ CRÍTICO:</b> Esta información debe ser consultada antes de
     * prescribir cualquier medicamento.</p>
     *
     * @return Lista inmutable de alergias, puede estar vacía pero nunca null
     */
    public List<String> getAlergias() {
        return Collections.unmodifiableList(alergias);
    }

}
