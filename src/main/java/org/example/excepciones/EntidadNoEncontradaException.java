package org.example.excepciones;

/**
 * Excepción lanzada cuando no se encuentra una entidad solicitada.
 * <p>
 * Se utiliza en operaciones de búsqueda cuando el ID o criterios
 * proporcionados no coinciden con ninguna entidad en el sistema.
 * </p>
 *
 * <h3>Ejemplos de uso:</h3>
 * <ul>
 *   <li>Paciente no encontrado por DNI</li>
 *   <li>Médico no encontrado por matrícula</li>
 *   <li>Sala no encontrada por número</li>
 *   <li>Cita no encontrada por ID</li>
 * </ul>
 *
 * @author Sistema Hospitalario
 * @version 1.0
 * @since 1.0
 */
public class EntidadNoEncontradaException extends HospitalException {

    private static final long serialVersionUID = 1L;

    private final String tipoEntidad;
    private final Object identificador;

    /**
     * Crea una nueva excepción de entidad no encontrada.
     *
     * @param tipoEntidad Tipo de entidad que no se encontró (ej: "Paciente", "Médico")
     * @param identificador Identificador utilizado en la búsqueda (ej: DNI, matrícula)
     */
    public EntidadNoEncontradaException(String tipoEntidad, Object identificador) {
        super(String.format("%s con identificador '%s' no encontrado", tipoEntidad, identificador));
        this.tipoEntidad = tipoEntidad;
        this.identificador = identificador;
    }

    /**
     * Obtiene el tipo de entidad que no se encontró.
     *
     * @return Tipo de entidad
     */
    public String getTipoEntidad() {
        return tipoEntidad;
    }

    /**
     * Obtiene el identificador utilizado en la búsqueda fallida.
     *
     * @return Identificador de búsqueda
     */
    public Object getIdentificador() {
        return identificador;
    }
}
