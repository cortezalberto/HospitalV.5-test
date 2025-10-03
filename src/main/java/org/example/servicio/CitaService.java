package org.example.servicio;


import org.example.entidades.*;
import org.example.excepciones.HospitalException;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Interface que define el contrato para los servicios de gestión de citas médicas.
 * <p>
 * Esta interface establece las operaciones fundamentales para el manejo del ciclo
 * de vida completo de las citas médicas, incluyendo programación, consulta y
 * persistencia. Implementa el patrón Service Layer, separando la lógica de negocio
 * de la capa de presentación y la capa de persistencia.
 * </p>
 *
 * <h2>Operaciones principales:</h2>
 * <ul>
 *   <li><b>Programación:</b> Crear nuevas citas con validación de reglas de negocio</li>
 *   <li><b>Consulta:</b> Recuperar citas por paciente, médico o sala</li>
 *   <li><b>Persistencia:</b> Guardar y cargar citas desde archivos CSV</li>
 * </ul>
 *
 * <h2>Implementación:</h2>
 * <p>
 * La implementación de referencia es {@link CitaManager}, que proporciona:
 * </p>
 * <ul>
 *   <li>Validación completa de reglas de negocio</li>
 *   <li>Gestión de disponibilidad de médicos y salas</li>
 *   <li>Índices en memoria para consultas eficientes</li>
 *   <li>Serialización/deserialización CSV</li>
 * </ul>
 *
 * <h2>Reglas de negocio validadas:</h2>
 * <ol>
 *   <li>No se permiten citas en fechas pasadas</li>
 *   <li>El costo debe ser mayor a cero</li>
 *   <li>La especialidad del médico debe coincidir con el departamento de la sala</li>
 *   <li>El médico debe estar disponible (buffer de 2 horas entre citas)</li>
 *   <li>La sala debe estar disponible (buffer de 2 horas entre citas)</li>
 * </ol>
 *
 * <h2>Ejemplo de uso:</h2>
 * <pre>{@code
 * // Crear instancia del servicio
 * CitaService servicio = new CitaManager();
 *
 * // Programar una cita
 * try {
 *     Cita cita = servicio.programarCita(
 *         paciente,
 *         medico,
 *         sala,
 *         LocalDateTime.of(2025, 11, 15, 10, 0),
 *         new BigDecimal("150.00")
 *     );
 *     System.out.println("Cita programada: " + cita.getId());
 * } catch (CitaException e) {
 *     System.err.println("Error al programar cita: " + e.getMessage());
 * }
 *
 * // Consultar citas de un paciente
 * List<Cita> citasPaciente = servicio.getCitasPorPaciente(paciente);
 *
 * // Guardar citas a CSV
 * servicio.guardarCitas("citas.csv");
 * }</pre>
 *
 * <h2>Patrón de diseño:</h2>
 * <p>
 * Esta interface implementa el patrón <b>Service Layer</b>, que encapsula la lógica
 * de negocio en una capa de servicios separada. Esto proporciona:
 * </p>
 * <ul>
 *   <li>Separación de responsabilidades (SoC)</li>
 *   <li>Facilidad para testing con mocks</li>
 *   <li>Posibilidad de múltiples implementaciones</li>
 *   <li>API clara y bien definida</li>
 * </ul>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see CitaManager
 * @see Cita
 * @see HospitalException.CitaException
 */
public interface CitaService {
    /**
     * Programa una nueva cita médica con validación completa de reglas de negocio.
     * <p>
     * Este método es la operación principal del servicio. Valida todas las reglas
     * de negocio antes de crear la cita, incluyendo disponibilidad de médico y sala,
     * compatibilidad de especialidades, y restricciones temporales.
     * </p>
     *
     * <h3>Validaciones realizadas:</h3>
     * <ol>
     *   <li>La fecha y hora no puede ser en el pasado</li>
     *   <li>El costo debe ser mayor que cero</li>
     *   <li>La especialidad del médico debe coincidir con el departamento de la sala</li>
     *   <li>El médico debe estar disponible (sin citas en ±2 horas)</li>
     *   <li>La sala debe estar disponible (sin citas en ±2 horas)</li>
     * </ol>
     *
     * @param paciente El paciente que asistirá a la cita
     * @param medico El médico que atenderá la cita
     * @param sala La sala donde se realizará la cita
     * @param fechaHora La fecha y hora programada
     * @param costo El costo de la consulta
     * @return La cita creada y registrada en el sistema
     * @throws HospitalException.CitaException si alguna validación falla
     */
    Cita programarCita(Paciente paciente, Medico medico, Sala sala,
                       LocalDateTime fechaHora, BigDecimal costo) throws HospitalException.CitaException;

    /**
     * Retorna todas las citas programadas para un paciente específico.
     * <p>
     * Este método permite consultar el historial de citas de un paciente,
     * incluyendo citas pasadas, presentes y futuras.
     * </p>
     *
     * @param paciente El paciente cuyas citas se desean consultar
     * @return Lista inmutable de citas del paciente, puede estar vacía pero nunca null
     */
    List<Cita> getCitasPorPaciente(Paciente paciente);

    /**
     * Retorna todas las citas asignadas a un médico específico.
     * <p>
     * Este método permite consultar la agenda de un médico, útil para
     * verificar disponibilidad y gestionar horarios.
     * </p>
     *
     * @param medico El médico cuyas citas se desean consultar
     * @return Lista inmutable de citas del médico, puede estar vacía pero nunca null
     */
    List<Cita> getCitasPorMedico(Medico medico);

    /**
     * Retorna todas las citas programadas en una sala específica.
     * <p>
     * Este método permite consultar la ocupación de una sala, útil para
     * gestión de recursos y planificación de infraestructura.
     * </p>
     *
     * @param sala La sala cuyas citas se desean consultar
     * @return Lista inmutable de citas de la sala, puede estar vacía pero nunca null
     */
    List<Cita> getCitasPorSala(Sala sala);

    /**
     * Guarda todas las citas registradas en un archivo CSV.
     * <p>
     * Este método serializa todas las citas del sistema a formato CSV,
     * permitiendo persistencia simple sin base de datos. Útil para backups
     * y migración de datos.
     * </p>
     *
     * <p><b>Formato CSV:</b></p>
     * <pre>
     * dniPaciente,dniMedico,numeroSala,fechaHora,costo,estado,observaciones
     * </pre>
     *
     * @param filename La ruta del archivo donde guardar las citas
     * @throws IOException si ocurre un error de I/O durante la escritura
     * @see Cita#toCsvString()
     */
    void guardarCitas(String filename) throws IOException;

    /**
     * Carga citas desde un archivo CSV al sistema.
     * <p>
     * Este método deserializa citas desde formato CSV, resolviendo las referencias
     * a pacientes, médicos y salas mediante los mapas proporcionados. Las citas
     * existentes se reemplazan completamente por las cargadas del archivo.
     * </p>
     *
     * <p><b>⚠️ IMPORTANTE:</b> Este método limpia todas las citas existentes antes
     * de cargar las nuevas. Use con precaución.</p>
     *
     * <p><b>Formato CSV esperado:</b></p>
     * <pre>
     * dniPaciente,dniMedico,numeroSala,fechaHora,costo,estado,observaciones
     * </pre>
     *
     * @param filename La ruta del archivo desde donde cargar las citas
     * @param pacientes Mapa de DNI a Paciente para resolver referencias
     * @param medicos Mapa de DNI a Medico para resolver referencias
     * @param salas Mapa de número de sala a Sala para resolver referencias
     * @throws IOException si ocurre un error de I/O durante la lectura
     * @throws ClassNotFoundException si hay problemas con la deserialización
     * @throws HospitalException.CitaException si el formato CSV es inválido o las entidades no se encuentran
     * @see Cita#fromCsvString(String, Map, Map, Map)
     */
    void cargarCitas(String filename, Map<String, Paciente> pacientes,
                     Map<String, Medico> medicos, Map<String, Sala> salas)
            throws IOException, ClassNotFoundException, HospitalException.CitaException;
}