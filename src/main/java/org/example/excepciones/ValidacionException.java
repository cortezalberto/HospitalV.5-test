package org.example.excepciones;

import java.util.Collections;
import java.util.List;

/**
 * Excepción lanzada cuando falla la validación de una entidad o regla de negocio.
 * <p>
 * Esta excepción puede contener múltiples mensajes de error de validación,
 * permitiendo reportar todos los problemas encontrados en una sola excepción.
 * </p>
 *
 * <h3>Casos de uso:</h3>
 * <ul>
 *   <li>Validación de Bean Validation (@NotNull, @Size, etc.)</li>
 *   <li>Validación de reglas de negocio personalizadas</li>
 *   <li>Validación de restricciones de integridad</li>
 *   <li>Validación de formato de datos (DNI, matrícula, etc.)</li>
 * </ul>
 *
 * @author Sistema Hospitalario
 * @version 1.0
 * @since 1.0
 */
public class ValidacionException extends HospitalException {

    private static final long serialVersionUID = 1L;

    private final List<String> erroresValidacion;

    /**
     * Crea una nueva excepción de validación con un solo mensaje de error.
     *
     * @param mensaje Mensaje de error de validación
     */
    public ValidacionException(String mensaje) {
        super(mensaje);
        this.erroresValidacion = Collections.singletonList(mensaje);
    }

    /**
     * Crea una nueva excepción de validación con múltiples errores.
     *
     * @param errores Lista de mensajes de error de validación
     */
    public ValidacionException(List<String> errores) {
        super(formatearErrores(errores));
        this.erroresValidacion = Collections.unmodifiableList(errores);
    }

    /**
     * Obtiene la lista de todos los errores de validación.
     *
     * @return Lista inmutable de mensajes de error
     */
    public List<String> getErroresValidacion() {
        return erroresValidacion;
    }

    /**
     * Formatea múltiples errores en un solo mensaje.
     *
     * @param errores Lista de mensajes de error
     * @return Mensaje consolidado con todos los errores
     */
    private static String formatearErrores(List<String> errores) {
        if (errores.isEmpty()) {
            return "Errores de validación";
        }
        if (errores.size() == 1) {
            return errores.get(0);
        }
        StringBuilder sb = new StringBuilder("Errores de validación:\n");
        for (int i = 0; i < errores.size(); i++) {
            sb.append(String.format("  %d. %s\n", i + 1, errores.get(i)));
        }
        return sb.toString();
    }
}
