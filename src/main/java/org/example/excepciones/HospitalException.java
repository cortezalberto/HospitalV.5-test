package org.example.excepciones;

import lombok.experimental.StandardException;
import org.example.servicio.CitaManager;
import org.example.servicio.CitaService;

/**
 * Excepción base para todas las excepciones de negocio del sistema hospitalario.
 * <p>
 * Esta clase sirve como raíz de la jerarquía de excepciones custom del dominio,
 * permitiendo capturar todas las excepciones de negocio con un solo catch block.
 * </p>
 *
 * @author Sistema Hospitalario
 * @version 1.0
 * @since 1.0
 */
public class HospitalException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea una nueva excepción con el mensaje especificado.
     *
     * @param mensaje Mensaje descriptivo del error
     */
    public HospitalException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea una nueva excepción con el mensaje y la causa especificados.
     *
     * @param mensaje Mensaje descriptivo del error
     * @param causa Excepción original que causó este error
     */
    public HospitalException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    /**
     * Excepción específica para errores relacionados con la gestión de citas médicas.
     * <p>
     * Esta excepción se lanza cuando ocurren violaciones de las reglas de negocio
     * durante la programación, modificación o carga de citas. Es una excepción
     * no verificada (unchecked exception) que extiende de {@link HospitalException}.
     * </p>
     *
     * <h2>Casos de uso típicos:</h2>
     * <ul>
     *   <li><b>Validación temporal:</b> Intentar programar citas en fechas pasadas</li>
     *   <li><b>Validación económica:</b> Costo cero o negativo</li>
     *   <li><b>Disponibilidad:</b> Médico o sala no disponibles en el horario solicitado</li>
     *   <li><b>Compatibilidad:</b> Especialidad del médico no coincide con el departamento de la sala</li>
     *   <li><b>Persistencia:</b> Errores al deserializar citas desde CSV (formato inválido, entidades no encontradas)</li>
     * </ul>
     *
     * <h2>Constructores generados por @StandardException:</h2>
     * <p>
     * La anotación {@code @StandardException} de Lombok genera automáticamente
     * los siguientes constructores estándar:
     * </p>
     * <ul>
     *   <li>{@code CitaException()} - Constructor sin argumentos</li>
     *   <li>{@code CitaException(String message)} - Constructor con mensaje de error</li>
     *   <li>{@code CitaException(String message, Throwable cause)} - Constructor con mensaje y causa</li>
     *   <li>{@code CitaException(Throwable cause)} - Constructor con causa</li>
     * </ul>
     *
     * <h2>Ejemplo de uso:</h2>
     * <pre>{@code
     * // En CitaManager.validarCita()
     * if (fechaHora.isBefore(LocalDateTime.now())) {
     *     throw new CitaException("No se puede programar una cita en el pasado.");
     * }
     *
     * // En código cliente
     * try {
     *     Cita cita = manager.programarCita(paciente, medico, sala, fechaHora, costo);
     *     System.out.println("Cita programada exitosamente");
     * } catch (CitaException e) {
     *     System.err.println("Error al programar cita: " + e.getMessage());
     *     // Manejar el error apropiadamente (mostrar mensaje al usuario, log, etc.)
     * }
     *
     * // Durante carga desde CSV
     * try {
     *     manager.cargarCitas("citas.csv", pacientes, medicos, salas);
     * } catch (CitaException e) {
     *     System.err.println("Error en formato CSV o entidad no encontrada: " + e.getMessage());
     * } catch (IOException e) {
     *     System.err.println("Error de lectura del archivo: " + e.getMessage());
     * }
     * }</pre>
     *
     * <h2>Mensajes de error comunes:</h2>
     * <table border="1">
     * <tr><th>Situación</th><th>Mensaje típico</th></tr>
     * <tr><td>Fecha pasada</td><td>"No se puede programar una cita en el pasado."</td></tr>
     * <tr><td>Costo inválido</td><td>"El costo debe ser mayor que cero."</td></tr>
     * <tr><td>Médico no disponible</td><td>"El médico no está disponible en la fecha y hora solicitadas."</td></tr>
     * <tr><td>Sala no disponible</td><td>"La sala no está disponible en la fecha y hora solicitadas."</td></tr>
     * <tr><td>Especialidad incompatible</td><td>"La especialidad del médico no coincide con el departamento de la sala."</td></tr>
     * <tr><td>CSV inválido</td><td>"Formato de CSV inválido para Cita: [línea]"</td></tr>
     * <tr><td>Entidad no encontrada</td><td>"Paciente no encontrado: [DNI]"</td></tr>
     * </table>
     *
     * <h2>Jerarquía de excepciones:</h2>
     * <pre>
     * java.lang.Object
     *   └─ java.lang.Throwable
     *       └─ java.lang.Exception
     *           └─ java.lang.RuntimeException
     *               └─ org.example.excepciones.HospitalException
     *                   └─ org.example.excepciones.HospitalException.CitaException
     * </pre>
     *
     * <p><b>⚠️ NOTA:</b> Ahora es una excepción no verificada (unchecked) que extiende
     * de HospitalException, lo que permite mayor flexibilidad en el manejo de errores.</p>
     *
     * @author Los Cortez Development Team
     * @version 2.0
     * @since 2025-10
     * @see CitaManager
     * @see CitaService
     * @see org.example.entidades.Cita
     * @see HospitalException
     */
    @StandardException
    public static class CitaException extends HospitalException {
    }
}
