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
 * Entidad que representa un Paciente en el sistema hospitalario.
 * <p>
 * Un paciente es una persona que recibe atención médica, extendiendo de {@link Persona}
 * y agregando información específica como datos de contacto, hospital de atención,
 * historia clínica y citas programadas.
 * </p>
 *
 * <h2>Características Principales:</h2>
 * <ul>
 *   <li>Extiende de Persona heredando campos comunes (nombre, apellido, DNI, etc.)</li>
 *   <li>Datos de contacto propios (teléfono y dirección)</li>
 *   <li>Está registrado en un único hospital (relación ManyToOne)</li>
 *   <li>Tiene una historia clínica única auto-generada (relación OneToOne)</li>
 *   <li>Puede tener múltiples citas médicas programadas (relación OneToMany)</li>
 * </ul>
 *
 * <h2>Patrón SuperBuilder:</h2>
 * <p>
 * Utiliza {@code @SuperBuilder} de Lombok que permite heredar el builder de {@link Persona}
 * y agregar campos específicos de Paciente manteniendo la construcción fluida.
 * </p>
 *
 * <h2>Ejemplo de Uso:</h2>
 * <pre>{@code
 * Paciente paciente = Paciente.builder()
 *     .nombre("María")                           // ← Heredado de Persona
 *     .apellido("López")                         // ← Heredado de Persona
 *     .dni("11111111")                          // ← Heredado de Persona
 *     .fechaNacimiento(LocalDate.of(1985, 12, 5)) // ← Heredado de Persona
 *     .tipoSangre(TipoSangre.A_POSITIVO)        // ← Heredado de Persona
 *     .telefono("011-1111-1111")                // ← Propio de Paciente
 *     .direccion("Calle Falsa 123")             // ← Propio de Paciente
 *     .build();
 *
 * // ⚠️ IMPORTANTE: HistoriaClinica se crea AUTOMÁTICAMENTE en el constructor
 * HistoriaClinica historia = paciente.getHistoriaClinica(); // Ya existe
 * historia.agregarDiagnostico("Hipertensión arterial");
 * historia.agregarAlergia("Penicilina");
 *
 * // Asignar a hospital
 * hospital.agregarPaciente(paciente);
 * }</pre>
 *
 * <h2>Persistencia JPA:</h2>
 * <ul>
 *   <li><b>Tabla:</b> pacientes</li>
 *   <li><b>ID:</b> Generado automáticamente (IDENTITY strategy)</li>
 *   <li><b>Herencia:</b> Campos de Persona se mapean en tabla pacientes (@MappedSuperclass)</li>
 *   <li><b>Relaciones:</b>
 *     <ul>
 *       <li>ManyToOne con Hospital (bidireccional, lazy loading)</li>
 *       <li>OneToOne con HistoriaClinica (bidireccional, cascade ALL, orphanRemoval)</li>
 *       <li>OneToMany con Cita (bidireccional, cascade ALL, orphanRemoval)</li>
 *     </ul>
 *   </li>
 * </ul>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Persona
 * @see Hospital
 * @see HistoriaClinica
 * @see Cita
 */
@Entity
@Table(name = "pacientes")
@Getter
@SuperBuilder
@NoArgsConstructor
@ToString(exclude = {"historiaClinica", "hospital", "citas"}, callSuper = true)
public class Paciente extends Persona implements Serializable {
    /**
     * Identificador único del paciente.
     * Generado automáticamente por la base de datos usando estrategia IDENTITY.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Historia clínica única del paciente.
     * <p>
     * Relación OneToOne bidireccional con {@link HistoriaClinica}.
     * <ul>
     *   <li><b>mappedBy:</b> "paciente" - El lado no propietario de la relación</li>
     *   <li><b>cascade:</b> ALL - Todas las operaciones se propagan a la historia clínica</li>
     *   <li><b>orphanRemoval:</b> true - Elimina la historia si queda huérfana</li>
     * </ul>
     * </p>
     * <p><b>⚠️ CRÍTICO:</b> La HistoriaClinica se crea AUTOMÁTICAMENTE en el constructor del Paciente
     * (líneas 49-51). NUNCA debe crearse manualmente una nueva HistoriaClinica para un paciente existente,
     * ya que violaría el constraint UNIQUE en la columna paciente_id de la base de datos.</p>
     * <p><b>Uso correcto:</b></p>
     * <pre>{@code
     * // ✅ CORRECTO: Usar la historia auto-generada
     * HistoriaClinica historia = paciente.getHistoriaClinica();
     * historia.agregarDiagnostico("Diabetes tipo 2");
     *
     * // ❌ INCORRECTO: Crear nueva historia para paciente existente
     * HistoriaClinica nueva = HistoriaClinica.builder()
     *     .paciente(paciente)  // ← ERROR: Violación UNIQUE constraint
     *     .build();
     * }</pre>
     *
     * @see HistoriaClinica
     * @see #getHistoriaClinica()
     */
    @OneToOne(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
    private HistoriaClinica historiaClinica;

    /**
     * Número de teléfono de contacto del paciente.
     * Campo obligatorio con máximo 20 caracteres.
     * Permite diferentes formatos: "011-1111-1111", "+54 11 1111-1111"
     */
    @Column(nullable = false, length = 20)
    private String telefono;

    /**
     * Dirección completa del paciente.
     * Campo obligatorio con máximo 300 caracteres.
     * Debe incluir calle, número, ciudad y código postal cuando sea posible.
     * Ejemplo: "Calle Falsa 123, Buenos Aires, CP 1020"
     */
    @Column(nullable = false, length = 300)
    private String direccion;

    /**
     * Hospital donde está registrado este paciente.
     * <p>
     * Relación ManyToOne bidireccional con {@link Hospital}.
     * Un paciente pertenece a un solo hospital, pero un hospital puede tener múltiples pacientes.
     * </p>
     * <p>Carga lazy para optimizar consultas (solo se carga cuando se accede).</p>
     *
     * @see Hospital
     * @see Hospital#agregarPaciente(Paciente)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id")
    private Hospital hospital;

    /**
     * Lista de citas médicas programadas para este paciente.
     * <p>
     * Relación OneToMany bidireccional con {@link Cita}.
     * <ul>
     *   <li><b>mappedBy:</b> "paciente" - El lado no propietario de la relación</li>
     *   <li><b>cascade:</b> ALL - Todas las operaciones se propagan a las citas</li>
     *   <li><b>orphanRemoval:</b> true - Elimina citas huérfanas</li>
     * </ul>
     * </p>
     * <p><b>⚠️ CRÍTICO:</b> Aunque se declara {@code @lombok.Builder.Default}, con {@code @SuperBuilder}
     * y constructor personalizado, la lista NO se inicializa automáticamente. Por esto, se inicializa
     * explícitamente en el constructor (línea 48: {@code this.citas = new ArrayList<>()}).</p>
     * <p><b>IMPORTANTE:</b> Usar {@link #addCita(Cita)} para agregar citas y mantener consistencia.</p>
     *
     * @see Cita
     * @see #addCita(Cita)
     */
    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
    @lombok.Builder.Default
    private List<Cita> citas = new ArrayList<>();

    /**
     * Constructor protegido usado por el SuperBuilder.
     * <p>
     * Realiza las siguientes operaciones:
     * <ol>
     *   <li>Llama al constructor de la superclase ({@link Persona}) para inicializar campos heredados</li>
     *   <li>Valida y asigna teléfono usando {@link #validarString(String, String)}</li>
     *   <li>Valida y asigna dirección</li>
     *   <li><b>⚠️ CRÍTICO:</b> Inicializa explícitamente la lista de citas como ArrayList vacío</li>
     *   <li><b>⚠️ CRÍTICO:</b> Crea automáticamente la {@link HistoriaClinica} asociada al paciente</li>
     * </ol>
     * </p>
     * <p><b>⚠️ IMPORTANTE:</b> La inicialización explícita de citas (línea 48: {@code this.citas = new ArrayList<>()})
     * es OBLIGATORIA porque {@code @lombok.Builder.Default} NO funciona correctamente con {@code @SuperBuilder}
     * y constructores personalizados. Sin esta línea, {@link #addCita(Cita)} lanzaría NullPointerException.</p>
     * <p><b>⚠️ CRÍTICO - Auto-generación de HistoriaClinica:</b> La historia clínica se crea AUTOMÁTICAMENTE
     * en este constructor (líneas 49-51). Esto garantiza que cada paciente tenga una única historia clínica
     * desde el momento de su creación. NUNCA debe crearse una HistoriaClinica adicional manualmente,
     * ya que violaría el constraint UNIQUE de la base de datos.</p>
     *
     * @param builder instancia de PacienteBuilder con los valores a asignar
     * @throws IllegalArgumentException si teléfono o dirección son inválidos
     * @see HistoriaClinica
     */
    protected Paciente(PacienteBuilder<?, ?> builder) {
        // Llamar constructor de Persona para inicializar campos heredados
        super(builder);
        // Validar y asignar teléfono
        this.telefono = validarString(builder.telefono, "El teléfono no puede ser nulo ni vacío");
        // Validar y asignar dirección
        this.direccion = validarString(builder.direccion, "La dirección no puede ser nula ni vacía");
        // ⚠️ CRÍTICO: Inicialización explícita requerida con @SuperBuilder
        this.citas = new ArrayList<>();
        // ⚠️ CRÍTICO: Crear HistoriaClinica automáticamente para este paciente
        this.historiaClinica = HistoriaClinica.builder()
                .paciente(this)
                .build();
    }

    /**
     * Builder interno para construcción fluida de instancias de Paciente.
     * <p>
     * Extiende el builder de {@link Persona} agregando campos específicos de Paciente:
     * <ul>
     *   <li>telefono: String con el número de contacto</li>
     *   <li>direccion: String con la dirección completa</li>
     * </ul>
     * </p>
     * <p>Permite construcción fluida heredando métodos del builder de Persona.</p>
     *
     * @param <C> tipo concreto de Paciente
     * @param <B> tipo concreto de Builder
     * @see Persona.PersonaBuilder
     */
    public static abstract class PacienteBuilder<C extends Paciente, B extends PacienteBuilder<C, B>> extends PersonaBuilder<C, B> {
        private String telefono;
        private String direccion;

        /**
         * Establece el número de teléfono del paciente.
         *
         * @param telefono número de teléfono (será validado en build())
         * @return esta instancia de builder para encadenamiento fluido
         */
        public B telefono(String telefono) {
            this.telefono = telefono;
            return self();
        }

        /**
         * Establece la dirección del paciente.
         *
         * @param direccion dirección completa (será validada en build())
         * @return esta instancia de builder para encadenamiento fluido
         */
        public B direccion(String direccion) {
            this.direccion = direccion;
            return self();
        }
    }

    /**
     * Establece el hospital al que pertenece este paciente manteniendo la relación bidireccional.
     * <p>
     * Mantiene la consistencia bidireccional de la relación:
     * <ol>
     *   <li>Si ya pertenecía a otro hospital, se remueve de ese hospital</li>
     *   <li>Establece el nuevo hospital</li>
     *   <li>Se agrega a la lista de pacientes del nuevo hospital</li>
     * </ol>
     * </p>
     * <p><b>Historia de Usuario:</b> HU-011 - Asociar Paciente a Hospital</p>
     *
     * @param hospital el hospital al que pertenecerá este paciente
     * @see Hospital#agregarPaciente(Paciente)
     */
    public void setHospital(Hospital hospital) {
        if (this.hospital != hospital) {
            // Remover del hospital anterior si existe
            if (this.hospital != null) {
                this.hospital.getInternalPacientes().remove(this);
            }
            // Establecer nuevo hospital
            this.hospital = hospital;
            // Agregar al nuevo hospital si no es null
            if (hospital != null) {
                hospital.getInternalPacientes().add(this);
            }
        }
    }

    /**
     * Agrega una cita a la lista de citas de este paciente.
     * <p>
     * Este método es usado internamente por {@link org.example.servicio.CitaManager}
     * para mantener la consistencia de la relación bidireccional entre Paciente y Cita.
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
     * Retorna una lista inmutable de todas las citas de este paciente.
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

}
