package org.example.servicio;

import org.example.entidades.Cita;
import org.example.entidades.Medico;
import org.example.entidades.Paciente;
import org.example.entidades.Sala;
import org.example.excepciones.HospitalException;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación concreta de {@link CitaService} que gestiona el ciclo de vida completo
 * de las citas médicas.
 * <p>
 * CitaManager es el componente central del sistema de gestión de citas, proporcionando
 * funcionalidades para programar, consultar y persistir citas médicas. Implementa
 * validaciones exhaustivas de reglas de negocio y mantiene índices en memoria para
 * consultas eficientes.
 * </p>
 *
 * <h2>Características principales:</h2>
 * <ul>
 *   <li><b>Validación completa:</b> Aplica todas las reglas de negocio del sistema</li>
 *   <li><b>Gestión de disponibilidad:</b> Verifica disponibilidad de médicos y salas</li>
 *   <li><b>Índices en memoria:</b> Mapas para consultas rápidas por paciente, médico y sala</li>
 *   <li><b>Persistencia CSV:</b> Serialización y deserialización de citas</li>
 *   <li><b>Thread-safety:</b> Usa ConcurrentHashMap para operaciones concurrentes</li>
 * </ul>
 *
 * <h2>Reglas de negocio implementadas:</h2>
 * <ol>
 *   <li><b>Validación temporal:</b> No se permiten citas en fechas pasadas</li>
 *   <li><b>Validación económica:</b> El costo debe ser mayor a cero</li>
 *   <li><b>Compatibilidad de especialidad:</b> La especialidad del médico debe coincidir
 *       con la especialidad del departamento de la sala</li>
 *   <li><b>Disponibilidad de médico:</b> Buffer de 2 horas entre citas del mismo médico</li>
 *   <li><b>Disponibilidad de sala:</b> Buffer de 2 horas entre citas en la misma sala</li>
 * </ol>
 *
 * <h2>Estructura de datos:</h2>
 * <p>
 * CitaManager mantiene cuatro estructuras de datos en memoria:
 * </p>
 * <ul>
 *   <li><b>Lista principal:</b> Todas las citas del sistema</li>
 *   <li><b>Índice por paciente:</b> Mapea pacientes a sus citas</li>
 *   <li><b>Índice por médico:</b> Mapea médicos a sus citas</li>
 *   <li><b>Índice por sala:</b> Mapea salas a sus citas</li>
 * </ul>
 *
 * <h2>Ejemplo de uso:</h2>
 * <pre>{@code
 * // Crear instancia del manager
 * CitaManager manager = new CitaManager();
 *
 * // Programar una cita
 * try {
 *     Cita cita = manager.programarCita(
 *         paciente,
 *         medico,
 *         sala,
 *         LocalDateTime.of(2025, 11, 15, 10, 0),
 *         new BigDecimal("150.00")
 *     );
 *     System.out.println("Cita programada exitosamente");
 * } catch (CitaException e) {
 *     System.err.println("Error: " + e.getMessage());
 * }
 *
 * // Consultar citas de un paciente
 * List<Cita> citasPaciente = manager.getCitasPorPaciente(paciente);
 * System.out.println("El paciente tiene " + citasPaciente.size() + " citas");
 *
 * // Guardar todas las citas a CSV
 * try {
 *     manager.guardarCitas("citas_backup.csv");
 * } catch (IOException e) {
 *     System.err.println("Error al guardar: " + e.getMessage());
 * }
 * }</pre>
 *
 * <h2>Thread-safety:</h2>
 * <p>
 * Los índices utilizan {@link ConcurrentHashMap} para permitir operaciones concurrentes
 * seguras. Sin embargo, el método {@link #programarCita} no es atómico, por lo que
 * puede requerir sincronización externa en entornos altamente concurrentes.
 * </p>
 *
 * <p><b>⚠️ IMPORTANTE:</b> El buffer de 2 horas entre citas se implementa comparando
 * directamente las fechas (líneas 76 y 88). Esta implementación es funcional pero
 * podría mejorarse usando Duration para mayor claridad.</p>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see CitaService
 * @see Cita
 * @see HospitalException.CitaException
 */
public class CitaManager implements CitaService {
    /**
     * Lista principal que contiene todas las citas del sistema.
     * <p>
     * Esta lista es la fuente de verdad para todas las citas. Los índices
     * (citasPorPaciente, citasPorMedico, citasPorSala) son vistas secundarias
     * que apuntan a las mismas instancias de Cita.
     * </p>
     */
    private final List<Cita> citas = new ArrayList<>();

    /**
     * Índice que mapea pacientes a sus citas programadas.
     * <p>
     * Permite consultas eficientes de todas las citas de un paciente específico.
     * Usa ConcurrentHashMap para operaciones thread-safe.
     * </p>
     *
     * @see #getCitasPorPaciente(Paciente)
     * @see #actualizarIndicePaciente(Paciente, Cita)
     */
    private final Map<Paciente, List<Cita>> citasPorPaciente = new ConcurrentHashMap<>();

    /**
     * Índice que mapea médicos a sus citas programadas.
     * <p>
     * Permite consultas eficientes de la agenda de un médico y verificación
     * de disponibilidad. Usa ConcurrentHashMap para operaciones thread-safe.
     * </p>
     *
     * @see #getCitasPorMedico(Medico)
     * @see #actualizarIndiceMedico(Medico, Cita)
     * @see #esMedicoDisponible(Medico, LocalDateTime)
     */
    private final Map<Medico, List<Cita>> citasPorMedico = new ConcurrentHashMap<>();

    /**
     * Índice que mapea salas a sus citas programadas.
     * <p>
     * Permite consultas eficientes de la ocupación de una sala y verificación
     * de disponibilidad. Usa ConcurrentHashMap para operaciones thread-safe.
     * </p>
     *
     * @see #getCitasPorSala(Sala)
     * @see #actualizarIndiceSala(Sala, Cita)
     * @see #esSalaDisponible(Sala, LocalDateTime)
     */
    private final Map<Sala, List<Cita>> citasPorSala = new ConcurrentHashMap<>();

    /**
     * {@inheritDoc}
     * <p>
     * Este método ejecuta el siguiente flujo de validación y creación:
     * </p>
     * <ol>
     *   <li>Valida restricciones temporales y económicas básicas</li>
     *   <li>Verifica disponibilidad del médico (±2 horas)</li>
     *   <li>Verifica disponibilidad de la sala (±2 horas)</li>
     *   <li>Verifica compatibilidad de especialidades</li>
     *   <li>Crea la instancia de Cita</li>
     *   <li>Agrega la cita a la lista principal</li>
     *   <li>Actualiza los tres índices (paciente, médico, sala)</li>
     *   <li>Actualiza las relaciones bidireccionales en las entidades</li>
     *   <li>Retorna la cita creada</li>
     * </ol>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Este método NO es atómico. En entornos concurrentes,
     * múltiples hilos podrían validar disponibilidad simultáneamente y crear citas
     * conflictivas. Considere usar sincronización externa si es necesario.</p>
     *
     * @throws HospitalException.CitaException si la fecha es pasada, el costo es cero o negativo,
     *         el médico o sala no están disponibles, o las especialidades no coinciden
     */
    @Override
    public Cita programarCita(Paciente paciente, Medico medico, Sala sala,
                              LocalDateTime fechaHora, BigDecimal costo) throws HospitalException.CitaException {

        // Validación de restricciones básicas
        validarCita(fechaHora, costo);

        // Validación de disponibilidad del médico
        if (!esMedicoDisponible(medico, fechaHora)) {
            throw new HospitalException.CitaException("El médico no está disponible en la fecha y hora solicitadas.");
        }

        // Validación de disponibilidad de la sala
        if (!esSalaDisponible(sala, fechaHora)) {
            throw new HospitalException.CitaException("La sala no está disponible en la fecha y hora solicitadas.");
        }

        // Validación de compatibilidad de especialidades
        if (!medico.getEspecialidad().equals(sala.getDepartamento().getEspecialidad())) {
            throw new HospitalException.CitaException("La especialidad del médico no coincide con el departamento de la sala.");
        }

        // Crear la cita
        Cita cita = Cita.builder()
                .paciente(paciente)
                .medico(medico)
                .sala(sala)
                .fechaHora(fechaHora)
                .costo(costo)
                .build();
        citas.add(cita);

        // Actualizar índices
        actualizarIndicePaciente(paciente, cita);
        actualizarIndiceMedico(medico, cita);
        actualizarIndiceSala(sala, cita);

        // Actualizar relaciones bidireccionales en entidades
        paciente.addCita(cita);
        medico.addCita(cita);
        sala.addCita(cita);

        return cita;
    }

    /**
     * Valida las restricciones básicas de una cita: fecha futura y costo positivo.
     * <p>
     * Este método realiza validaciones fundamentales antes de verificar
     * disponibilidad o compatibilidad de especialidades.
     * </p>
     *
     * <h3>Validaciones realizadas:</h3>
     * <ul>
     *   <li>La fecha y hora no puede ser anterior a la actual</li>
     *   <li>El costo debe ser mayor que cero</li>
     * </ul>
     *
     * @param fechaHora La fecha y hora propuesta para la cita
     * @param costo El costo propuesto para la cita
     * @throws HospitalException.CitaException si la fecha es pasada o el costo no es positivo
     */
    private void validarCita(LocalDateTime fechaHora, BigDecimal costo) throws HospitalException.CitaException {
        if (fechaHora.isBefore(LocalDateTime.now())) {
            throw new HospitalException.CitaException("No se puede programar una cita en el pasado.");
        }

        if (costo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new HospitalException.CitaException("El costo debe ser mayor que cero.");
        }
    }

    /**
     * Verifica si un médico está disponible en una fecha y hora específica.
     * <p>
     * Un médico se considera disponible si no tiene citas programadas en un
     * rango de ±2 horas alrededor de la fecha y hora propuesta. Este buffer
     * permite tiempo adecuado para consultas y descansos entre pacientes.
     * </p>
     *
     * <p><b>⚠️ IMPORTANTE:</b> La implementación actual compara directamente
     * las fechas usando {@code compareTo()}. El resultado absoluto menor a 2
     * indica diferencia menor a 2 en el ordenamiento temporal, lo que aproxima
     * un buffer de 2 horas pero no es exacto. Considere usar {@code Duration}
     * para una implementación más precisa.</p>
     *
     * @param medico El médico cuya disponibilidad se verifica
     * @param fechaHora La fecha y hora propuesta
     * @return true si el médico está disponible, false en caso contrario
     */
    private boolean esMedicoDisponible(Medico medico, LocalDateTime fechaHora) {
        List<Cita> citasExistentes = citasPorMedico.get(medico);
        if (citasExistentes != null) {
            for (Cita citaExistente : citasExistentes) {
                // Verificar si hay conflicto de horario (buffer de 2 horas)
                long horasDiferencia = Math.abs(java.time.Duration.between(citaExistente.getFechaHora(), fechaHora).toHours());
                if (horasDiferencia < 2) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Verifica si una sala está disponible en una fecha y hora específica.
     * <p>
     * Una sala se considera disponible si no tiene citas programadas en un
     * rango de ±2 horas alrededor de la fecha y hora propuesta. Este buffer
     * permite tiempo adecuado para limpieza y preparación entre citas.
     * </p>
     *
     * <p><b>⚠️ IMPORTANTE:</b> La implementación actual compara directamente
     * las fechas usando {@code compareTo()}. Ver nota en
     * {@link #esMedicoDisponible(Medico, LocalDateTime)} sobre precisión.</p>
     *
     * @param sala La sala cuya disponibilidad se verifica
     * @param fechaHora La fecha y hora propuesta
     * @return true si la sala está disponible, false en caso contrario
     */
    private boolean esSalaDisponible(Sala sala, LocalDateTime fechaHora) {
        List<Cita> citasExistentes = citasPorSala.get(sala);
        if (citasExistentes != null) {
            for (Cita citaExistente : citasExistentes) {
                // Verificar si hay conflicto de horario (buffer de 2 horas)
                long horasDiferencia = Math.abs(java.time.Duration.between(citaExistente.getFechaHora(), fechaHora).toHours());
                if (horasDiferencia < 2) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Actualiza el índice de citas por paciente agregando una nueva cita.
     * <p>
     * Si es la primera cita del paciente, crea una nueva lista en el mapa.
     * Este método mantiene sincronizado el índice con la lista principal de citas.
     * </p>
     *
     * @param paciente El paciente al que pertenece la cita
     * @param cita La cita a agregar al índice
     */
    private void actualizarIndicePaciente(Paciente paciente, Cita cita) {
        List<Cita> citasPaciente = citasPorPaciente.get(paciente);
        if (citasPaciente == null) {
            citasPaciente = new ArrayList<>();
            citasPorPaciente.put(paciente, citasPaciente);
        }
        citasPaciente.add(cita);
    }

    /**
     * Actualiza el índice de citas por médico agregando una nueva cita.
     * <p>
     * Si es la primera cita del médico, crea una nueva lista en el mapa.
     * Este método mantiene sincronizado el índice con la lista principal de citas.
     * </p>
     *
     * @param medico El médico al que pertenece la cita
     * @param cita La cita a agregar al índice
     */
    private void actualizarIndiceMedico(Medico medico, Cita cita) {
        List<Cita> citasMedico = citasPorMedico.get(medico);
        if (citasMedico == null) {
            citasMedico = new ArrayList<>();
            citasPorMedico.put(medico, citasMedico);
        }
        citasMedico.add(cita);
    }

    /**
     * Actualiza el índice de citas por sala agregando una nueva cita.
     * <p>
     * Si es la primera cita de la sala, crea una nueva lista en el mapa.
     * Este método mantiene sincronizado el índice con la lista principal de citas.
     * </p>
     *
     * @param sala La sala a la que pertenece la cita
     * @param cita La cita a agregar al índice
     */
    private void actualizarIndiceSala(Sala sala, Cita cita) {
        List<Cita> citasSala = citasPorSala.get(sala);
        if (citasSala == null) {
            citasSala = new ArrayList<>();
            citasPorSala.put(sala, citasSala);
        }
        citasSala.add(cita);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Cita> getCitasPorPaciente(Paciente paciente) {
        List<Cita> citasPaciente = citasPorPaciente.get(paciente);
        if (citasPaciente != null) {
            return Collections.unmodifiableList(citasPaciente);
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Cita> getCitasPorMedico(Medico medico) {
        List<Cita> citasMedico = citasPorMedico.get(medico);
        if (citasMedico != null) {
            return Collections.unmodifiableList(citasMedico);
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Cita> getCitasPorSala(Sala sala) {
        List<Cita> citasSala = citasPorSala.get(sala);
        if (citasSala != null) {
            return Collections.unmodifiableList(citasSala);
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Implementación que utiliza {@link PrintWriter} para escribir cada cita
     * en una línea separada del archivo CSV. El archivo se crea o sobrescribe
     * si ya existe.
     * </p>
     *
     * <h3>Ejemplo de contenido generado:</h3>
     * <pre>
     * 12345678,87654321,S-201,2025-11-15T10:00:00,150.00,PROGRAMADA,Primera consulta
     * 23456789,87654321,S-202,2025-11-15T14:00:00,180.00,COMPLETADA,Control de rutina
     * </pre>
     */
    @Override
    public void guardarCitas(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Cita cita : citas) {
                writer.println(cita.toCsvString());
            }
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * <b>⚠️ CRÍTICO:</b> Este método elimina TODAS las citas existentes en
     * memoria (lista principal y tres índices) antes de cargar las nuevas
     * desde el archivo. Use con precaución.
     * </p>
     *
     * <p>
     * El método lee el archivo línea por línea, deserializa cada cita usando
     * {@link Cita#fromCsvString}, y reconstruye todos los índices. Si una línea
     * es inválida, se lanza CitaException y se detiene el procesamiento, dejando
     * el sistema en un estado parcialmente cargado.
     * </p>
     *
     * <h3>Proceso de carga:</h3>
     * <ol>
     *   <li>Limpia todas las estructuras de datos (citas, índices)</li>
     *   <li>Abre el archivo CSV</li>
     *   <li>Lee cada línea y deserializa una Cita</li>
     *   <li>Agrega la cita a la lista principal</li>
     *   <li>Actualiza los tres índices</li>
     *   <li>Repite hasta fin de archivo</li>
     * </ol>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Si la carga falla a mitad del proceso, el sistema
     * quedará con datos parciales. Considere implementar una transacción para
     * rollback en caso de error.</p>
     *
     * @throws HospitalException.CitaException si una línea CSV es inválida o una entidad no se encuentra,
     *         además de imprimir el error en System.err
     */
    @Override
    public void cargarCitas(String filename, Map<String, Paciente> pacientes,
                            Map<String, Medico> medicos, Map<String, Sala> salas)
            throws IOException, ClassNotFoundException, HospitalException.CitaException {
        // Limpiar todas las estructuras de datos
        citas.clear();
        citasPorPaciente.clear();
        citasPorMedico.clear();
        citasPorSala.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    // Deserializar cita desde CSV
                    Cita cita = Cita.fromCsvString(line, pacientes, medicos, salas);

                    // Agregar a lista principal
                    citas.add(cita);

                    // Reconstruir índices
                    actualizarIndicePaciente(cita.getPaciente(), cita);
                    actualizarIndiceMedico(cita.getMedico(), cita);
                    actualizarIndiceSala(cita.getSala(), cita);
                } catch (HospitalException.CitaException e) {
                    System.err.println("Error al cargar cita desde CSV: " + line + " - " + e.getMessage());
                    throw e;
                }
            }
        }
    }
}
