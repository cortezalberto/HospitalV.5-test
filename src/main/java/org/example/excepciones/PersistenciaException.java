package org.example.excepciones;

/**
 * Excepción lanzada cuando ocurren errores en operaciones de persistencia.
 * <p>
 * Envuelve excepciones de JPA/Hibernate y otros errores relacionados con
 * operaciones de base de datos, proporcionando un mensaje más amigable.
 * </p>
 *
 * <h3>Casos de uso:</h3>
 * <ul>
 *   <li>Violaciones de restricciones de base de datos (UNIQUE, FK, etc.)</li>
 *   <li>Errores de conexión a base de datos</li>
 *   <li>Transacciones fallidas</li>
 *   <li>Problemas de mapeo JPA</li>
 * </ul>
 *
 * @author Sistema Hospitalario
 * @version 1.0
 * @since 1.0
 */
public class PersistenciaException extends HospitalException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea una nueva excepción de persistencia con el mensaje especificado.
     *
     * @param mensaje Mensaje descriptivo del error
     */
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea una nueva excepción de persistencia con el mensaje y la causa especificados.
     *
     * @param mensaje Mensaje descriptivo del error
     * @param causa Excepción original que causó este error
     */
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
