package org.example.entidades;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.example.excepciones.HospitalException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * Representa una cita médica programada en el sistema hospitalario.
 * <p>
 * Una cita es el elemento central de la gestión de turnos médicos, vinculando
 * a un paciente con un médico en una sala específica en una fecha y hora determinada.
 * El sistema valida múltiples reglas de negocio para garantizar la integridad de
 * las citas programadas.
 * </p>
 *
 * <h2>Características principales:</h2>
 * <ul>
 *   <li>Vinculación de paciente, médico y sala</li>
 *   <li>Programación con fecha y hora específica</li>
 *   <li>Gestión de costos de consulta</li>
 *   <li>Estados de seguimiento (PROGRAMADA, COMPLETADA, CANCELADA)</li>
 *   <li>Observaciones y notas médicas</li>
 *   <li>Serialización a/desde CSV para persistencia de datos</li>
 * </ul>
 *
 * <h2>Relaciones JPA:</h2>
 * <ul>
 *   <li><b>ManyToOne con Paciente:</b> Cada cita pertenece a un paciente</li>
 *   <li><b>ManyToOne con Medico:</b> Cada cita es atendida por un médico</li>
 *   <li><b>ManyToOne con Sala:</b> Cada cita se realiza en una sala</li>
 * </ul>
 *
 * <h2>Reglas de negocio validadas:</h2>
 * <ol>
 *   <li><b>Temporal:</b> No se permiten citas en fechas pasadas</li>
 *   <li><b>Costo:</b> El costo debe ser mayor a cero</li>
 *   <li><b>Especialidad:</b> La especialidad del médico debe coincidir con el departamento de la sala</li>
 *   <li><b>Disponibilidad del médico:</b> Buffer de 2 horas entre citas del mismo médico</li>
 *   <li><b>Disponibilidad de sala:</b> Buffer de 2 horas entre citas en la misma sala</li>
 * </ol>
 *
 * <h2>Patrón Builder Manual:</h2>
 * <p>
 * Esta clase implementa un patrón Builder manual con validaciones en el constructor.
 * La validación completa de reglas de negocio se realiza en {@link org.example.servicio.CitaManager}.
 * </p>
 *
 * <h2>Ejemplo de uso:</h2>
 * <pre>{@code
 * // Programar una cita usando CitaManager (recomendado)
 * CitaManager manager = new CitaManager();
 * Cita cita = manager.programarCita(
 *     paciente,
 *     medico,
 *     sala,
 *     LocalDateTime.of(2025, 11, 15, 10, 0),
 *     new BigDecimal("150.00")
 * );
 *
 * // Actualizar estado de la cita
 * cita.setEstado(EstadoCita.COMPLETADA);
 * cita.setObservaciones("Paciente presenta mejoría significativa");
 *
 * // Exportar a CSV
 * String csvData = cita.toCsvString();
 * }</pre>
 *
 * <h2>Persistencia CSV:</h2>
 * <p>
 * Las citas pueden ser serializadas y deserializadas desde formato CSV con la estructura:
 * {@code dniPaciente,dniMedico,numeroSala,fechaHora,costo,estado,observaciones}
 * </p>
 *
 * <h2>Persistencia JPA:</h2>
 * <ul>
 *   <li><b>Tabla:</b> citas</li>
 *   <li><b>ID:</b> Generado automáticamente (IDENTITY)</li>
 *   <li><b>Cascade:</b> PERSIST y MERGE hacia Paciente, Medico y Sala</li>
 * </ul>
 *
 * <p><b>⚠️ IMPORTANTE:</b> Para programar citas, siempre use {@link org.example.servicio.CitaManager#programarCita}
 * en lugar de construir instancias directamente. El manager valida todas las reglas de negocio.</p>
 *
 * <p><b>⚠️ CRÍTICO:</b> Las comas en las observaciones se reemplazan por punto y coma
 * durante la serialización CSV para evitar conflictos con el delimitador.</p>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see CitaManager
 * @see EstadoCita
 * @see Paciente
 * @see Medico
 * @see Sala
 */
@Entity
@Table(name = "citas")
@Getter
@ToString(exclude = {"paciente", "medico", "sala"})
@NoArgsConstructor
public class Cita implements Serializable {
    /**
     * Identificador único de la cita en la base de datos.
     * <p>
     * Generado automáticamente por la estrategia IDENTITY.
     * </p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Paciente que asistirá a la cita médica.
     * <p>
     * Cada cita debe estar asociada a un paciente específico registrado en el sistema.
     * Esta relación permite al paciente visualizar su historial de citas y mantener
     * un seguimiento de sus atenciones médicas.
     * </p>
     *
     * <p><b>Relación JPA:</b></p>
     * <ul>
     *   <li>ManyToOne: Muchas citas pueden pertenecer a un paciente</li>
     *   <li>Fetch: LAZY (cargado bajo demanda)</li>
     *   <li>Cascade: PERSIST, MERGE</li>
     *   <li>JoinColumn: paciente_id (obligatorio)</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    /**
     * Médico que atenderá la cita.
     * <p>
     * El médico asignado debe tener la especialidad correspondiente al departamento
     * de la sala donde se realizará la cita. Esta validación se ejecuta en
     * {@link org.example.servicio.CitaManager#programarCita}.
     * </p>
     *
     * <p><b>Relación JPA:</b></p>
     * <ul>
     *   <li>ManyToOne: Muchas citas pueden ser atendidas por un médico</li>
     *   <li>Fetch: LAZY (cargado bajo demanda)</li>
     *   <li>Cascade: PERSIST, MERGE</li>
     *   <li>JoinColumn: medico_id (obligatorio)</li>
     * </ul>
     *
     * <p><b>⚠️ IMPORTANTE:</b> La especialidad del médico debe coincidir con
     * la especialidad del departamento de la sala asignada.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "medico_id", nullable = false)
    private Medico medico;

    /**
     * Sala donde se realizará la cita médica.
     * <p>
     * La sala debe pertenecer a un departamento cuya especialidad coincida
     * con la especialidad del médico. Además, la sala debe estar disponible
     * en la fecha y hora programada (sin otras citas en un rango de ±2 horas).
     * </p>
     *
     * <p><b>Relación JPA:</b></p>
     * <ul>
     *   <li>ManyToOne: Muchas citas pueden realizarse en una sala</li>
     *   <li>Fetch: LAZY (cargado bajo demanda)</li>
     *   <li>Cascade: PERSIST, MERGE</li>
     *   <li>JoinColumn: sala_id (obligatorio)</li>
     * </ul>
     *
     * <p><b>⚠️ IMPORTANTE:</b> La disponibilidad de la sala se valida con un
     * buffer de 2 horas entre citas consecutivas.</p>
     */
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "sala_id", nullable = false)
    private Sala sala;

    /**
     * Fecha y hora programada para la cita.
     * <p>
     * No se permiten citas en fechas pasadas. El sistema valida que la fecha
     * sea futura al momento de programar la cita.
     * </p>
     *
     * <p><b>Restricciones JPA:</b></p>
     * <ul>
     *   <li>nullable = false</li>
     *   <li>Columna: fecha_hora</li>
     * </ul>
     *
     * <p><b>⚠️ CRÍTICO:</b> Solo se permiten citas futuras. La validación
     * se realiza en {@link org.example.servicio.CitaManager#validarCita}.</p>
     */
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    /**
     * Costo de la consulta médica.
     * <p>
     * Representa el monto que debe abonar el paciente por la cita.
     * El costo debe ser un valor positivo mayor a cero.
     * </p>
     *
     * <p><b>Restricciones JPA:</b></p>
     * <ul>
     *   <li>nullable = false</li>
     *   <li>precision = 10 (total de dígitos)</li>
     *   <li>scale = 2 (dígitos decimales)</li>
     * </ul>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Se usa BigDecimal para evitar problemas de
     * precisión con valores monetarios. El costo debe ser mayor a cero.</p>
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal costo;

    /**
     * Estado actual de la cita médica.
     * <p>
     * Permite el seguimiento del ciclo de vida de la cita desde su programación
     * hasta su finalización o cancelación. El estado por defecto es PROGRAMADA.
     * </p>
     *
     * <p><b>Estados posibles:</b></p>
     * <ul>
     *   <li>PROGRAMADA: Cita agendada pendiente de realización</li>
     *   <li>COMPLETADA: Cita realizada exitosamente</li>
     *   <li>CANCELADA: Cita cancelada por el paciente o el médico</li>
     * </ul>
     *
     * <p><b>Restricciones JPA:</b></p>
     * <ul>
     *   <li>Enumerated: STRING (se guarda el nombre del enum)</li>
     *   <li>nullable = false</li>
     *   <li>length = 20</li>
     * </ul>
     *
     * @see EstadoCita
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Setter
    private EstadoCita estado;

    /**
     * Observaciones y notas médicas sobre la cita.
     * <p>
     * Campo de texto libre para registrar información relevante sobre la cita,
     * como síntomas del paciente, instrucciones especiales, o notas del médico
     * después de la consulta.
     * </p>
     *
     * <p><b>Restricciones JPA:</b></p>
     * <ul>
     *   <li>length = 1000 caracteres máximo</li>
     *   <li>nullable = true (opcional)</li>
     * </ul>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Durante la serialización CSV, las comas se
     * reemplazan por punto y coma para evitar conflictos con el delimitador.</p>
     */
    @Column(length = 1000)
    @Setter
    private String observaciones;

    /**
     * Constructor privado que recibe un builder para crear instancias de Cita.
     * <p>
     * Este constructor realiza las siguientes operaciones de validación:
     * </p>
     * <ol>
     *   <li>Valida que el paciente no sea nulo</li>
     *   <li>Valida que el médico no sea nulo</li>
     *   <li>Valida que la sala no sea nula</li>
     *   <li>Valida que la fecha y hora no sean nulas</li>
     *   <li>Valida que el costo no sea nulo</li>
     *   <li>Establece el estado por defecto como PROGRAMADA si no se especifica</li>
     *   <li>Inicializa observaciones como String vacío si no se especifican</li>
     * </ol>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Este constructor solo valida valores nulos. Las
     * validaciones de reglas de negocio (fechas pasadas, disponibilidad, especialidad)
     * se realizan en {@link org.example.servicio.CitaManager#programarCita}.</p>
     *
     * @param builder El builder con los datos para construir la cita
     * @throws NullPointerException si paciente, medico, sala, fechaHora o costo son nulos
     */
    private Cita(CitaBuilder builder) {
        this.paciente = Objects.requireNonNull(builder.paciente, "El paciente no puede ser nulo");
        this.medico = Objects.requireNonNull(builder.medico, "El médico no puede ser nulo");
        this.sala = Objects.requireNonNull(builder.sala, "La sala no puede ser nula");
        this.fechaHora = Objects.requireNonNull(builder.fechaHora, "La fecha y hora no pueden ser nulas");
        this.costo = Objects.requireNonNull(builder.costo, "El costo no puede ser nulo");
        this.estado = builder.estado != null ? builder.estado : EstadoCita.PROGRAMADA;
        this.observaciones = builder.observaciones != null ? builder.observaciones : "";
    }

    /**
     * Builder manual para la construcción fluida de instancias de Cita.
     * <p>
     * Este patrón permite crear objetos Cita de manera clara y legible,
     * facilitando la especificación de los atributos necesarios.
     * </p>
     *
     * <h3>Ejemplo de uso:</h3>
     * <pre>{@code
     * Cita cita = Cita.builder()
     *     .paciente(paciente)
     *     .medico(medico)
     *     .sala(sala)
     *     .fechaHora(LocalDateTime.of(2025, 11, 15, 10, 0))
     *     .costo(new BigDecimal("150.00"))
     *     .estado(EstadoCita.PROGRAMADA)
     *     .observaciones("Primera consulta")
     *     .build();
     * }</pre>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Aunque puede construir citas directamente con este builder,
     * se recomienda usar {@link org.example.servicio.CitaManager#programarCita} para
     * garantizar que se validen todas las reglas de negocio.</p>
     */
    public static class CitaBuilder {
        private Paciente paciente;
        private Medico medico;
        private Sala sala;
        private LocalDateTime fechaHora;
        private BigDecimal costo;
        private EstadoCita estado;
        private String observaciones;

        /**
         * Establece el paciente para la cita.
         *
         * @param paciente El paciente que asistirá a la cita
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public CitaBuilder paciente(Paciente paciente) {
            this.paciente = paciente;
            return this;
        }

        /**
         * Establece el médico que atenderá la cita.
         *
         * @param medico El médico asignado a la cita
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public CitaBuilder medico(Medico medico) {
            this.medico = medico;
            return this;
        }

        /**
         * Establece la sala donde se realizará la cita.
         *
         * @param sala La sala asignada para la cita
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public CitaBuilder sala(Sala sala) {
            this.sala = sala;
            return this;
        }

        /**
         * Establece la fecha y hora de la cita.
         *
         * @param fechaHora La fecha y hora programada
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public CitaBuilder fechaHora(LocalDateTime fechaHora) {
            this.fechaHora = fechaHora;
            return this;
        }

        /**
         * Establece el costo de la consulta.
         *
         * @param costo El costo de la cita
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public CitaBuilder costo(BigDecimal costo) {
            this.costo = costo;
            return this;
        }

        /**
         * Establece el estado de la cita.
         *
         * @param estado El estado de la cita (PROGRAMADA, COMPLETADA, CANCELADA)
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public CitaBuilder estado(EstadoCita estado) {
            this.estado = estado;
            return this;
        }

        /**
         * Establece las observaciones de la cita.
         *
         * @param observaciones Notas o comentarios sobre la cita
         * @return Esta instancia del builder para encadenamiento de métodos
         */
        public CitaBuilder observaciones(String observaciones) {
            this.observaciones = observaciones;
            return this;
        }

        /**
         * Construye y valida una nueva instancia de Cita.
         *
         * @return Una nueva instancia de Cita completamente inicializada
         * @throws NullPointerException si algún campo obligatorio es nulo
         */
        public Cita build() {
            return new Cita(this);
        }
    }

    /**
     * Crea y retorna una nueva instancia del builder de Cita.
     * <p>
     * Este es el punto de entrada para usar el patrón Builder con esta clase.
     * </p>
     *
     * @return Una nueva instancia de CitaBuilder
     */
    public static CitaBuilder builder() {
        return new CitaBuilder();
    }

    /**
     * Retorna el médico asignado a esta cita.
     * <p>
     * Este método duplica la funcionalidad del getter generado por Lombok,
     * pero se mantiene para compatibilidad con código existente.
     * </p>
     *
     * @return El médico de la cita
     */
    public Medico getMedico() {
        return medico;
    }

    /**
     * Retorna la sala donde se realizará esta cita.
     * <p>
     * Este método duplica la funcionalidad del getter generado por Lombok,
     * pero se mantiene para compatibilidad con código existente.
     * </p>
     *
     * @return La sala de la cita
     */
    public Sala getSala() {
        return sala;
    }

    /**
     * Retorna la fecha y hora programada para esta cita.
     * <p>
     * Este método duplica la funcionalidad del getter generado por Lombok,
     * pero se mantiene para compatibilidad con código existente.
     * </p>
     *
     * @return La fecha y hora de la cita
     */
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    /**
     * Retorna el costo de la consulta.
     * <p>
     * Este método duplica la funcionalidad del getter generado por Lombok,
     * pero se mantiene para compatibilidad con código existente.
     * </p>
     *
     * @return El costo de la cita
     */
    public BigDecimal getCosto() {
        return costo;
    }

    /**
     * Retorna el estado actual de la cita.
     * <p>
     * Este método duplica la funcionalidad del getter generado por Lombok,
     * pero se mantiene para compatibilidad con código existente.
     * </p>
     *
     * @return El estado de la cita
     */
    public EstadoCita getEstado() {
        return estado;
    }

    /**
     * Establece el estado de la cita con validación de nulidad.
     * <p>
     * Este método personalizado reemplaza al setter generado por Lombok
     * para agregar validación que garantice que el estado nunca sea nulo.
     * </p>
     *
     * @param estado El nuevo estado de la cita
     * @throws NullPointerException si el estado es nulo
     */
    public void setEstado(EstadoCita estado) {
        this.estado = Objects.requireNonNull(estado, "El estado no puede ser nulo");
    }

    /**
     * Retorna las observaciones de la cita.
     * <p>
     * Este método duplica la funcionalidad del getter generado por Lombok,
     * pero se mantiene para compatibilidad con código existente.
     * </p>
     *
     * @return Las observaciones de la cita, nunca null (String vacío si no hay)
     */
    public String getObservaciones() {
        return observaciones;
    }

    /**
     * Establece las observaciones de la cita.
     * <p>
     * Este método personalizado reemplaza al setter generado por Lombok
     * para garantizar que las observaciones nunca sean nulas, usando
     * String vacío como valor por defecto.
     * </p>
     *
     * @param observaciones Las nuevas observaciones (puede ser null)
     */
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones != null ? observaciones : "";
    }

    /**
     * Convierte esta cita a formato CSV para persistencia.
     * <p>
     * El formato CSV generado es:
     * {@code dniPaciente,dniMedico,numeroSala,fechaHora,costo,estado,observaciones}
     * </p>
     *
     * <p><b>⚠️ CRÍTICO:</b> Las comas en las observaciones se reemplazan por punto y coma
     * para evitar conflictos con el delimitador CSV.</p>
     *
     * <h3>Ejemplo de salida:</h3>
     * <pre>
     * 12345678,87654321,S-201,2025-11-15T10:00:00,150.00,PROGRAMADA,Primera consulta
     * </pre>
     *
     * @return String en formato CSV representando esta cita
     * @see #fromCsvString(String, Map, Map, Map)
     */
    public String toCsvString() {
        return String.format("%s,%s,%s,%s,%s,%s,%s",
                paciente.getDni(),
                medico.getDni(),
                sala.getNumero(),
                fechaHora.toString(),
                costo.toString(),
                estado.name(),
                observaciones.replaceAll(",", ";"));
    }

    /**
     * Construye una instancia de Cita a partir de una línea CSV.
     * <p>
     * Este método factory deserializa una línea CSV en una instancia de Cita,
     * resolviendo las referencias a Paciente, Medico y Sala mediante los mapas proporcionados.
     * </p>
     *
     * <p><b>Formato CSV esperado:</b></p>
     * <pre>
     * dniPaciente,dniMedico,numeroSala,fechaHora,costo,estado,observaciones
     * </pre>
     *
     * <p><b>Proceso de deserialización:</b></p>
     * <ol>
     *   <li>Divide la cadena CSV por comas</li>
     *   <li>Valida que haya exactamente 7 campos</li>
     *   <li>Parsea cada campo al tipo correspondiente</li>
     *   <li>Busca las entidades relacionadas en los mapas proporcionados</li>
     *   <li>Valida que todas las entidades existan</li>
     *   <li>Construye y retorna la cita</li>
     * </ol>
     *
     * <p><b>⚠️ CRÍTICO:</b> Los puntos y coma en las observaciones se reconvierten
     * a comas durante la deserialización.</p>
     *
     * <h3>Ejemplo de uso:</h3>
     * <pre>{@code
     * String csvLine = "12345678,87654321,S-201,2025-11-15T10:00:00,150.00,PROGRAMADA,Primera consulta";
     *
     * Map<String, Paciente> pacientes = new HashMap<>();
     * Map<String, Medico> medicos = new HashMap<>();
     * Map<String, Sala> salas = new HashMap<>();
     * // ... poblar los mapas ...
     *
     * Cita cita = Cita.fromCsvString(csvLine, pacientes, medicos, salas);
     * }</pre>
     *
     * @param csvString La línea CSV a deserializar
     * @param pacientes Mapa de DNI a Paciente para resolver referencias
     * @param medicos Mapa de DNI a Medico para resolver referencias
     * @param salas Mapa de número de sala a Sala para resolver referencias
     * @return Una nueva instancia de Cita construida desde el CSV
     * @throws HospitalException.CitaException si el formato CSV es inválido o las entidades no se encuentran
     * @see #toCsvString()
     */
    public static Cita fromCsvString(String csvString,
                                     Map<String, Paciente> pacientes,
                                     Map<String, Medico> medicos,
                                     Map<String, Sala> salas) throws HospitalException.CitaException {
        String[] values = csvString.split(",");
        if (values.length != 7) {
            throw new HospitalException.CitaException("Formato de CSV inválido para Cita: " + csvString);
        }

        String dniPaciente = values[0];
        String dniMedico = values[1];
        String numeroSala = values[2];
        LocalDateTime fechaHora = LocalDateTime.parse(values[3]);
        BigDecimal costo = new BigDecimal(values[4]);
        EstadoCita estado = EstadoCita.valueOf(values[5]);
        String observaciones = values[6].replaceAll(";", ",");

        Paciente paciente = pacientes.get(dniPaciente);
        Medico medico = medicos.get(dniMedico);
        Sala sala = salas.get(numeroSala);

        if (paciente == null) {
            throw new HospitalException.CitaException("Paciente no encontrado: " + dniPaciente);
        }
        if (medico == null) {
            throw new HospitalException.CitaException("Médico no encontrado: " + dniMedico);
        }
        if (sala == null) {
            throw new HospitalException.CitaException("Sala no encontrada: " + numeroSala);
        }

        Cita cita = Cita.builder()
                .paciente(paciente)
                .medico(medico)
                .sala(sala)
                .fechaHora(fechaHora)
                .costo(costo)
                .estado(estado)
                .observaciones(observaciones)
                .build();

        return cita;
    }
}
