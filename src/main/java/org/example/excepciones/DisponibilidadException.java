package org.example.excepciones;

import java.time.LocalDateTime;

/**
 * Excepción lanzada cuando hay conflictos de disponibilidad de recursos.
 * <p>
 * Se utiliza principalmente en el módulo de gestión de citas cuando:
 * <ul>
 *   <li>Un médico no está disponible en el horario solicitado</li>
 *   <li>Una sala está ocupada en el horario solicitado</li>
 *   <li>Un paciente ya tiene una cita programada en ese horario</li>
 * </ul>
 * </p>
 *
 * @see org.example.servicio.CitaManager
 * @see org.example.entidades.Cita
 *
 * @author Sistema Hospitalario
 * @version 1.0
 * @since 1.0
 */
public class DisponibilidadException extends HospitalException {

    private static final long serialVersionUID = 1L;

    private final String tipoRecurso;
    private final String identificadorRecurso;
    private final LocalDateTime fechaHoraConflicto;

    /**
     * Crea una nueva excepción de disponibilidad.
     *
     * @param tipoRecurso Tipo de recurso no disponible ("Médico", "Sala", "Paciente")
     * @param identificadorRecurso Identificador del recurso (DNI, número de sala, etc.)
     * @param fechaHoraConflicto Fecha y hora del conflicto
     */
    public DisponibilidadException(String tipoRecurso, String identificadorRecurso, LocalDateTime fechaHoraConflicto) {
        super(String.format("%s '%s' no disponible el %s", tipoRecurso, identificadorRecurso, fechaHoraConflicto));
        this.tipoRecurso = tipoRecurso;
        this.identificadorRecurso = identificadorRecurso;
        this.fechaHoraConflicto = fechaHoraConflicto;
    }

    /**
     * Crea una nueva excepción de disponibilidad con mensaje personalizado.
     *
     * @param mensaje Mensaje descriptivo del conflicto
     */
    public DisponibilidadException(String mensaje) {
        super(mensaje);
        this.tipoRecurso = null;
        this.identificadorRecurso = null;
        this.fechaHoraConflicto = null;
    }

    /**
     * Obtiene el tipo de recurso que no está disponible.
     *
     * @return Tipo de recurso
     */
    public String getTipoRecurso() {
        return tipoRecurso;
    }

    /**
     * Obtiene el identificador del recurso no disponible.
     *
     * @return Identificador del recurso
     */
    public String getIdentificadorRecurso() {
        return identificadorRecurso;
    }

    /**
     * Obtiene la fecha y hora del conflicto de disponibilidad.
     *
     * @return Fecha y hora del conflicto
     */
    public LocalDateTime getFechaHoraConflicto() {
        return fechaHoraConflicto;
    }
}
