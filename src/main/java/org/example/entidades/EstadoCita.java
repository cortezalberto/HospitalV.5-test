package org.example.entidades;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enumeración de los posibles estados de una cita médica en el sistema.
 * <p>
 * Define el ciclo de vida de una {@link Cita}, desde su programación inicial
 * hasta su finalización o cancelación. Permite hacer seguimiento del estado
 * de las citas y generar estadísticas.
 * </p>
 *
 * <h2>Estados Disponibles:</h2>
 * <ul>
 *   <li><b>PROGRAMADA:</b> Cita agendada, pendiente de realizarse (estado inicial por defecto)</li>
 *   <li><b>EN_CURSO:</b> Cita que está siendo atendida en este momento</li>
 *   <li><b>COMPLETADA:</b> Cita finalizada exitosamente</li>
 *   <li><b>CANCELADA:</b> Cita cancelada por el paciente o el médico</li>
 *   <li><b>NO_ASISTIO:</b> El paciente no se presentó a la cita programada</li>
 * </ul>
 *
 * <h2>Flujo Típico de Estados:</h2>
 * <pre>
 * PROGRAMADA → EN_CURSO → COMPLETADA (flujo normal)
 * PROGRAMADA → CANCELADA (cancelación anticipada)
 * PROGRAMADA → NO_ASISTIO (paciente no se presenta)
 * </pre>
 *
 * <h2>Uso en el Sistema:</h2>
 * <ul>
 *   <li>Toda {@link Cita} tiene un estado (por defecto PROGRAMADA)</li>
 *   <li>El estado puede actualizarse a través de {@link Cita#setEstado(EstadoCita)}</li>
 *   <li>Se usa para filtrar y generar reportes de citas</li>
 *   <li>Almacenado como String en la base de datos (EnumType.STRING)</li>
 * </ul>
 *
 * <h2>Ejemplo de Uso:</h2>
 * <pre>{@code
 * // Crear cita (estado inicial: PROGRAMADA)
 * Cita cita = Cita.builder()
 *     .paciente(paciente)
 *     .medico(medico)
 *     .sala(sala)
 *     .fechaHora(LocalDateTime.now().plusDays(1))
 *     .costo(new BigDecimal("150000"))
 *     .build();  // Estado automático: PROGRAMADA
 *
 * // Durante la consulta
 * cita.setEstado(EstadoCita.EN_CURSO);
 *
 * // Al finalizar
 * cita.setEstado(EstadoCita.COMPLETADA);
 *
 * // Consultar estadísticas
 * long citasCompletadas = em.createQuery(
 *     "SELECT COUNT(c) FROM Cita c WHERE c.estado = :estado", Long.class)
 *     .setParameter("estado", EstadoCita.COMPLETADA)
 *     .getSingleResult();
 * }</pre>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Cita
 * @see Cita#getEstado()
 * @see Cita#setEstado(EstadoCita)
 */
@RequiredArgsConstructor
@Getter
public enum EstadoCita {
    /** Cita agendada que aún no ha sido atendida (estado inicial por defecto) */
    PROGRAMADA("Programada"),

    /** Cita que está siendo atendida actualmente */
    EN_CURSO("En Curso"),

    /** Cita finalizada exitosamente */
    COMPLETADA("Completada"),

    /** Cita cancelada antes de su realización */
    CANCELADA("Cancelada"),

    /** El paciente no se presentó a la cita programada */
    NO_ASISTIO("No Asistió");

    /**
     * Descripción legible del estado de la cita.
     * Utilizada para mostrar en interfaces de usuario y reportes.
     */
    private final String descripcion;
}
