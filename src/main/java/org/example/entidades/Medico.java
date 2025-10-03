package org.example.entidades;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entidad que representa un Médico en el sistema hospitalario.
 * <p>
 * Un médico es un profesional de la salud que extiende de {@link Persona},
 * agregando atributos específicos como matrícula profesional, especialidad médica,
 * y relaciones con departamentos y citas programadas.
 * </p>
 *
 * <h2>Características Principales:</h2>
 * <ul>
 *   <li>Extiende de Persona heredando campos comunes (nombre, apellido, DNI, etc.)</li>
 *   <li>Matrícula profesional única embebida (formato MP-XXXXX)</li>
 *   <li>Especialidad médica que debe coincidir con la del departamento asignado</li>
 *   <li>Pertenece a un único departamento (relación ManyToOne)</li>
 *   <li>Puede tener múltiples citas programadas (relación OneToMany)</li>
 * </ul>
 *
 * <h2>Patrón SuperBuilder:</h2>
 * <p>
 * Utiliza {@code @SuperBuilder} de Lombok que permite heredar el builder de {@link Persona}
 * y agregar campos específicos de Médico manteniendo la construcción fluida.
 * </p>
 *
 * <h2>Ejemplo de Uso:</h2>
 * <pre>{@code
 * Medico cardiologo = Medico.builder()
 *     .nombre("Carlos")                          // ← Heredado de Persona
 *     .apellido("González")                      // ← Heredado de Persona
 *     .dni("12345678")                          // ← Heredado de Persona
 *     .fechaNacimiento(LocalDate.of(1975, 5, 15)) // ← Heredado de Persona
 *     .tipoSangre(TipoSangre.A_POSITIVO)        // ← Heredado de Persona
 *     .numeroMatricula("MP-12345")              // ← Propio de Medico
 *     .especialidad(EspecialidadMedica.CARDIOLOGIA) // ← Propio de Medico
 *     .build();
 *
 * // Asignar a departamento
 * departamentoCardiologia.agregarMedico(cardiologo);
 *
 * // Obtener información completa
 * String nombre = cardiologo.getNombreCompleto(); // "Carlos González"
 * String matricula = cardiologo.getMatricula().getNumero(); // "MP-12345"
 * }</pre>
 *
 * <h2>Persistencia JPA:</h2>
 * <ul>
 *   <li><b>Tabla:</b> medicos</li>
 *   <li><b>ID:</b> Generado automáticamente (IDENTITY strategy)</li>
 *   <li><b>Herencia:</b> Campos de Persona se mapean en tabla medicos (@MappedSuperclass)</li>
 *   <li><b>Relaciones:</b>
 *     <ul>
 *       <li>ManyToOne con Departamento (bidireccional, lazy loading)</li>
 *       <li>OneToMany con Cita (bidireccional, cascade ALL, orphanRemoval)</li>
 *     </ul>
 *   </li>
 *   <li><b>Value Object:</b> Matricula embebida (@Embedded) con validación de formato</li>
 * </ul>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Persona
 * @see Departamento
 * @see Matricula
 * @see EspecialidadMedica
 * @see Cita
 */
@Entity
@Table(name = "medicos")
@Getter
@SuperBuilder
@NoArgsConstructor
@ToString(exclude = {"departamento", "citas"}, callSuper = true)
public class Medico extends Persona implements Serializable {
    /**
     * Identificador único del médico.
     * Generado automáticamente por la base de datos usando estrategia IDENTITY.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Matrícula profesional del médico como Value Object embebido.
     * <p>
     * La matrícula es un identificador único del médico en el registro profesional.
     * Se almacena como {@link Matricula}, un objeto embebido que valida su formato.
     * </p>
     * <p><b>Formato requerido:</b> "MP-" seguido de 4 a 6 dígitos (ej: "MP-12345")</p>
     * <p><b>IMPORTANTE:</b> La validación de formato se realiza en el constructor de {@link Matricula}</p>
     *
     * @see Matricula
     */
    @Embedded
    private Matricula matricula;

    /**
     * Especialidad médica del profesional.
     * <p>
     * Campo obligatorio que define el área de práctica médica.
     * Almacenado como String en la base de datos.
     * </p>
     * <p><b>IMPORTANTE:</b> Debe coincidir con la especialidad del departamento al que pertenece
     * para poder programar citas (validado en {@link org.example.servicio.CitaManager})</p>
     *
     * @see EspecialidadMedica
     * @see Departamento#getEspecialidad()
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private EspecialidadMedica especialidad;

    /**
     * Departamento médico al que pertenece este médico.
     * <p>
     * Relación ManyToOne bidireccional con {@link Departamento}.
     * Un médico pertenece a un solo departamento, pero un departamento puede tener múltiples médicos.
     * </p>
     * <p>Carga lazy para optimizar consultas (solo se carga cuando se accede).</p>
     *
     * @see Departamento
     * @see Departamento#agregarMedico(Medico)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departamento_id")
    @Setter
    private Departamento departamento;

    /**
     * Lista de citas programadas para este médico.
     * <p>
     * Relación OneToMany bidireccional con {@link Cita}.
     * <ul>
     *   <li><b>mappedBy:</b> "medico" - El lado no propietario de la relación</li>
     *   <li><b>cascade:</b> ALL - Todas las operaciones se propagan a las citas</li>
     *   <li><b>orphanRemoval:</b> true - Elimina citas huérfanas</li>
     * </ul>
     * </p>
     * <p><b>⚠️ CRÍTICO:</b> Aunque se declara {@code @lombok.Builder.Default}, con {@code @SuperBuilder}
     * y constructor personalizado, la lista NO se inicializa automáticamente. Por esto, se inicializa
     * explícitamente en el constructor (línea 47: {@code this.citas = new ArrayList<>()}).</p>
     * <p><b>IMPORTANTE:</b> Usar {@link #addCita(Cita)} para agregar citas y mantener consistencia.</p>
     *
     * @see Cita
     * @see #addCita(Cita)
     */
    @OneToMany(mappedBy = "medico", cascade = CascadeType.ALL, orphanRemoval = true)
    @lombok.Builder.Default
    private List<Cita> citas = new ArrayList<>();

    /**
     * Constructor protegido usado por el SuperBuilder.
     * <p>
     * Realiza las siguientes operaciones:
     * <ol>
     *   <li>Llama al constructor de la superclase ({@link Persona}) para inicializar campos heredados</li>
     *   <li>Crea la matrícula profesional validando su formato (delegado a {@link Matricula})</li>
     *   <li>Valida que la especialidad no sea nula</li>
     *   <li><b>⚠️ CRÍTICO:</b> Inicializa explícitamente la lista de citas como ArrayList vacío</li>
     * </ol>
     * </p>
     * <p><b>⚠️ IMPORTANTE:</b> La inicialización explícita de citas (línea 47: {@code this.citas = new ArrayList<>()})
     * es OBLIGATORIA porque {@code @lombok.Builder.Default} NO funciona correctamente con {@code @SuperBuilder}
     * y constructores personalizados. Sin esta línea, {@link #addCita(Cita)} lanzaría NullPointerException.</p>
     *
     * @param builder instancia de MedicoBuilder con los valores a asignar
     * @throws IllegalArgumentException si numeroMatricula tiene formato inválido
     * @throws NullPointerException si especialidad es nula
     * @see Matricula#Matricula(String)
     */
    protected Medico(MedicoBuilder<?, ?> builder) {
        // Llamar constructor de Persona para inicializar campos heredados
        super(builder);
        // Crear matrícula validando formato (delegado a constructor de Matricula)
        this.matricula = new Matricula(builder.numeroMatricula);
        // Validar que especialidad no sea nula
        this.especialidad = Objects.requireNonNull(builder.especialidad, "La especialidad no puede ser nula");
        // ⚠️ CRÍTICO: Inicialización explícita requerida con @SuperBuilder
        this.citas = new ArrayList<>();
    }

    /**
     * Builder interno para construcción fluida de instancias de Medico.
     * <p>
     * Extiende el builder de {@link Persona} agregando campos específicos de Médico:
     * <ul>
     *   <li>numeroMatricula: String con formato MP-XXXXX</li>
     *   <li>especialidad: EspecialidadMedica del médico</li>
     * </ul>
     * </p>
     * <p>Permite construcción fluida heredando métodos del builder de Persona.</p>
     *
     * @param <C> tipo concreto de Medico
     * @param <B> tipo concreto de Builder
     * @see Persona.PersonaBuilder
     */
    public static abstract class MedicoBuilder<C extends Medico, B extends MedicoBuilder<C, B>> extends PersonaBuilder<C, B> {
        private String numeroMatricula;
        private EspecialidadMedica especialidad;

        /**
         * Establece el número de matrícula profesional del médico.
         *
         * @param numeroMatricula número de matrícula (formato MP-XXXXX, será validado en build())
         * @return esta instancia de builder para encadenamiento fluido
         */
        public B numeroMatricula(String numeroMatricula) {
            this.numeroMatricula = numeroMatricula;
            return self();
        }

        /**
         * Establece la especialidad médica del profesional.
         *
         * @param especialidad especialidad del médico (será validada en build())
         * @return esta instancia de builder para encadenamiento fluido
         */
        public B especialidad(EspecialidadMedica especialidad) {
            this.especialidad = especialidad;
            return self();
        }
    }

    /**
     * Establece el departamento al que pertenece este médico.
     * <p>
     * Solo actualiza la referencia si el departamento es diferente al actual
     * para evitar operaciones innecesarias.
     * </p>
     * <p><b>IMPORTANTE:</b> Para mantener consistencia bidireccional, usar preferentemente
     * {@link Departamento#agregarMedico(Medico)} en lugar de este setter directo.</p>
     *
     * @param departamento el departamento al que pertenecerá este médico
     * @see Departamento#agregarMedico(Medico)
     */
    public void setDepartamento(Departamento departamento) {
        if (this.departamento != departamento) {
            this.departamento = departamento;
        }
    }

    /**
     * Agrega una cita a la lista de citas de este médico.
     * <p>
     * Este método es usado internamente por {@link org.example.servicio.CitaManager}
     * para mantener la consistencia de la relación bidireccional entre Medico y Cita.
     * </p>
     * <p><b>Historia de Usuario:</b> HU-016 - Programar Cita Médica</p>
     *
     * @param cita la cita a agregar (no debe ser null)
     * @see org.example.servicio.CitaManager#programarCita
     */
    public void addCita(Cita cita) {
        this.citas.add(cita);
    }

    /**
     * Retorna una lista inmutable de todas las citas de este médico.
     * <p>
     * La lista retornada es de solo lectura para proteger la integridad de la colección interna.
     * Para agregar citas, usar {@link #addCita(Cita)} o mejor aún,
     * {@link org.example.servicio.CitaManager#programarCita}.
     * </p>
     *
     * @return lista inmutable de citas
     * @see #addCita(Cita)
     */
    public List<Cita> getCitas() {
        return Collections.unmodifiableList(new ArrayList<>(citas));
    }

}
