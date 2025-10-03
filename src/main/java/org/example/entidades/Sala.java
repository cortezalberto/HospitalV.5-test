package org.example.entidades;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa una sala médica dentro de un departamento del hospital.
 * <p>
 * Las salas son espacios físicos destinados a la realización de consultas,
 * procedimientos médicos y atención de pacientes. Cada sala está asociada a
 * un departamento específico y se utiliza para programar citas médicas.
 * </p>
 *
 * <h2>Características principales:</h2>
 * <ul>
 *   <li>Identificación única mediante número de sala</li>
 *   <li>Clasificación por tipo (consultorio, quirófano, sala de procedimientos, etc.)</li>
 *   <li>Asociación obligatoria con un departamento específico</li>
 *   <li>Gestión de citas programadas en la sala</li>
 *   <li>Validación de disponibilidad para programación de citas</li>
 * </ul>
 *
 * <h2>Relaciones JPA:</h2>
 * <ul>
 *   <li><b>ManyToOne con Departamento:</b> Cada sala pertenece a un departamento</li>
 *   <li><b>OneToMany con Cita:</b> Una sala puede tener múltiples citas programadas</li>
 * </ul>
 *
 * <h2>Patrón Builder Manual:</h2>
 * <p>
 * Esta clase implementa un patrón Builder manual (no utiliza {@code @Builder} de Lombok)
 * porque necesita un constructor personalizado para validaciones. La inicialización de
 * colecciones se realiza directamente en el constructor, NO mediante {@code @Builder.Default}.
 * </p>
 *
 * <h2>Ejemplo de uso:</h2>
 * <pre>{@code
 * // Crear un departamento
 * Departamento cardiologia = Departamento.builder()
 *     .nombre("Cardiología")
 *     .especialidad(EspecialidadMedica.CARDIOLOGIA)
 *     .build();
 *
 * // Crear una sala
 * Sala sala = Sala.builder()
 *     .numero("S-201")
 *     .tipo("Consultorio")
 *     .departamento(cardiologia)
 *     .build();
 *
 * // Verificar citas programadas
 * List<Cita> citasProgramadas = sala.getCitas();
 * }</pre>
 *
 * <h2>Reglas de validación:</h2>
 * <ul>
 *   <li>El número de sala es obligatorio, único y no puede estar vacío</li>
 *   <li>El tipo de sala es obligatorio y no puede estar vacío</li>
 *   <li>El departamento asociado es obligatorio</li>
 *   <li>La disponibilidad se valida en CitaManager (buffer de 2 horas entre citas)</li>
 * </ul>
 *
 * <h2>Persistencia JPA:</h2>
 * <ul>
 *   <li><b>Tabla:</b> salas</li>
 *   <li><b>ID:</b> Generado automáticamente (IDENTITY)</li>
 *   <li><b>Cascade:</b> PERSIST y MERGE hacia Departamento</li>
 *   <li><b>Cascade:</b> ALL hacia Cita (con orphanRemoval)</li>
 * </ul>
 *
 * <p><b>⚠️ IMPORTANTE:</b> Esta clase utiliza un patrón Builder manual. NO intente
 * agregar {@code @Builder.Default} en las colecciones, ya que causará errores de
 * compilación. Las colecciones se inicializan en el constructor.</p>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Departamento
 * @see Cita
 * @see CitaManager
 */
@Entity
@Table(name = "salas")
@Getter
@ToString(exclude = {"departamento", "citas"})
@NoArgsConstructor
public class Sala implements Serializable {
    /**
     * Identificador único de la sala en la base de datos.
     * <p>
     * Generado automáticamente por la estrategia IDENTITY.
     * </p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Número único que identifica la sala dentro del hospital.
     * <p>
     * Este campo es obligatorio, único y no puede estar vacío.
     * Ejemplos: "S-101", "Q-201", "CONS-305"
     * </p>
     *
     * <p><b>Restricciones JPA:</b></p>
     * <ul>
     *   <li>nullable = false</li>
     *   <li>unique = true</li>
     *   <li>length = 20</li>
     * </ul>
     */
    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    /**
     * Tipo de sala que determina su uso y propósito.
     * <p>
     * Ejemplos: "Consultorio", "Quirófano", "Sala de Procedimientos",
     * "Sala de Observación", "Sala de Emergencias"
     * </p>
     *
     * <p><b>Restricciones JPA:</b></p>
     * <ul>
     *   <li>nullable = false</li>
     *   <li>length = 100</li>
     * </ul>
     */
    @Column(nullable = false, length = 100)
    private String tipo;

    /**
     * Departamento al que pertenece esta sala.
     * <p>
     * Cada sala debe estar asociada a un departamento específico del hospital.
     * Esta relación determina la especialidad médica que puede atenderse en la sala.
     * </p>
     *
     * <p><b>Relación JPA:</b></p>
     * <ul>
     *   <li>ManyToOne: Muchas salas pertenecen a un departamento</li>
     *   <li>Fetch: LAZY (cargado bajo demanda)</li>
     *   <li>Cascade: PERSIST, MERGE</li>
     *   <li>JoinColumn: departamento_id (obligatorio)</li>
     * </ul>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Esta relación es obligatoria. Una sala sin departamento
     * no puede existir en el sistema.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "departamento_id", nullable = false)
    private Departamento departamento;

    /**
     * Lista de citas programadas en esta sala.
     * <p>
     * Mantiene el registro de todas las citas médicas que se han programado
     * o se programarán en esta sala. Esta colección permite verificar la
     * disponibilidad de la sala para nuevas citas.
     * </p>
     *
     * <p><b>Relación JPA:</b></p>
     * <ul>
     *   <li>OneToMany: Una sala puede tener múltiples citas</li>
     *   <li>mappedBy: "sala" (la relación es propietaria en Cita)</li>
     *   <li>Cascade: ALL (todas las operaciones se propagan)</li>
     *   <li>orphanRemoval: true (elimina citas huérfanas)</li>
     * </ul>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Esta colección se inicializa en el constructor,
     * NO mediante {@code @Builder.Default}. Usar el getter público retorna una
     * lista inmutable para prevenir modificaciones externas.</p>
     *
     * @see #addCita(Cita)
     * @see #getCitas()
     */
    @OneToMany(mappedBy = "sala", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Cita> citas = new ArrayList<>();

    /**
     * Constructor privado que recibe un builder para crear instancias de Sala.
     * <p>
     * Este constructor realiza las siguientes operaciones:
     * </p>
     * <ol>
     *   <li>Inicializa la colección de citas (CRÍTICO con builder manual)</li>
     *   <li>Valida y asigna el número de sala</li>
     *   <li>Valida y asigna el tipo de sala</li>
     *   <li>Valida y asigna el departamento</li>
     * </ol>
     *
     * <p><b>⚠️ CRÍTICO:</b> La inicialización explícita de {@code this.citas = new ArrayList<>()}
     * es obligatoria porque esta clase usa un builder manual, NO {@code @Builder} de Lombok.</p>
     *
     * @param builder El builder con los datos para construir la sala
     * @throws NullPointerException si numero, tipo o departamento son nulos
     * @throws IllegalArgumentException si numero o tipo están vacíos
     */
    private Sala(SalaBuilder builder) {
        this.citas = new ArrayList<>();
        this.numero = validarString(builder.numero, "El número de sala no puede ser nulo ni vacío");
        this.tipo = validarString(builder.tipo, "El tipo de sala no puede ser nulo ni vacío");
        this.departamento = Objects.requireNonNull(builder.departamento, "El departamento no puede ser nulo");
    }

    /**
     * Builder manual para la construcción fluida de instancias de Sala.
     * <p>
     * Este patrón permite crear objetos Sala de manera clara y legible,
     * facilitando la especificación de los atributos necesarios.
     * </p>
     *
     * <h3>Ejemplo de uso:</h3>
     * <pre>{@code
     * Sala sala = Sala.builder()
     *     .numero("S-301")
     *     .tipo("Consultorio")
     *     .departamento(departamento)
     *     .build();
     * }</pre>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Este es un builder manual. NO utiliza {@code @Builder}
     * de Lombok porque necesitamos validación personalizada en el constructor.</p>
     */
    public static class SalaBuilder {
        private String numero;
        private String tipo;
        private Departamento departamento;

        /**
         * Establece el número identificador de la sala.
         *
         * @param numero El número único de la sala
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public SalaBuilder numero(String numero) {
            this.numero = numero;
            return this;
        }

        /**
         * Establece el tipo de sala.
         *
         * @param tipo El tipo que describe el propósito de la sala
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public SalaBuilder tipo(String tipo) {
            this.tipo = tipo;
            return this;
        }

        /**
         * Establece el departamento al que pertenece la sala.
         *
         * @param departamento El departamento propietario de esta sala
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public SalaBuilder departamento(Departamento departamento) {
            this.departamento = departamento;
            return this;
        }

        /**
         * Construye y valida una nueva instancia de Sala.
         *
         * @return Una nueva instancia de Sala completamente inicializada
         * @throws NullPointerException si algún campo obligatorio es nulo
         * @throws IllegalArgumentException si algún String está vacío
         */
        public Sala build() {
            return new Sala(this);
        }
    }

    /**
     * Crea y retorna una nueva instancia del builder de Sala.
     * <p>
     * Este es el punto de entrada para usar el patrón Builder con esta clase.
     * </p>
     *
     * @return Una nueva instancia de SalaBuilder
     */
    public static SalaBuilder builder() {
        return new SalaBuilder();
    }

    /**
     * Agrega una cita a la lista de citas programadas en esta sala.
     * <p>
     * Este método es utilizado internamente por el sistema de gestión de citas
     * para mantener la relación bidireccional entre Sala y Cita.
     * </p>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Este método es para uso interno del sistema.
     * Para programar citas, utilice {@link org.example.servicio.CitaManager#programarCita}
     * que realiza las validaciones necesarias de disponibilidad.</p>
     *
     * @param cita La cita a agregar a esta sala
     * @see org.example.servicio.CitaManager#programarCita
     */
    public void addCita(Cita cita) {
        this.citas.add(cita);
    }

    /**
     * Retorna una lista inmutable de todas las citas programadas en esta sala.
     * <p>
     * La lista retornada es una copia inmutable para prevenir modificaciones
     * externas que comprometan la integridad del modelo de dominio.
     * </p>
     *
     * @return Lista inmutable de citas, puede estar vacía pero nunca null
     */
    public List<Cita> getCitas() {
        return Collections.unmodifiableList(new ArrayList<>(citas));
    }

    /**
     * Valida que un String no sea nulo ni vacío.
     * <p>
     * Método de utilidad privado usado en el constructor para validar
     * los campos de tipo String antes de asignarlos.
     * </p>
     *
     * @param valor El String a validar
     * @param mensajeError El mensaje de error a usar si la validación falla
     * @return El String validado (mismo que el parámetro de entrada)
     * @throws NullPointerException si el valor es nulo
     * @throws IllegalArgumentException si el valor está vacío después de trim
     */
    private String validarString(String valor, String mensajeError) {
        Objects.requireNonNull(valor, mensajeError);
        if (valor.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }
        return valor;
    }

}
