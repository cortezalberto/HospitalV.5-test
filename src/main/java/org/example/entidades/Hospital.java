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
 * Entidad que representa un Hospital en el sistema de gestión hospitalaria.
 * <p>
 * Esta clase actúa como <b>Agregado Raíz (Root Aggregate)</b> según Domain-Driven Design (DDD),
 * siendo responsable de mantener la consistencia de toda la estructura organizacional del hospital,
 * incluyendo sus departamentos y pacientes.
 * </p>
 *
 * <h2>Características Principales:</h2>
 * <ul>
 *   <li>Gestión de múltiples departamentos médicos (Cardiología, Pediatría, etc.)</li>
 *   <li>Registro centralizado de todos los pacientes</li>
 *   <li>Relaciones bidireccionales con Departamento y Paciente</li>
 *   <li>Operaciones en cascada (CascadeType.ALL) para entidades dependientes</li>
 *   <li>Borrado huérfano (orphanRemoval) para mantener integridad referencial</li>
 * </ul>
 *
 * <h2>Patrón Builder:</h2>
 * <p>
 * Utiliza implementación manual del patrón Builder (no @Builder de Lombok) para permitir
 * validaciones personalizadas en el constructor privado.
 * </p>
 *
 * <h2>Ejemplo de Uso:</h2>
 * <pre>{@code
 * Hospital hospital = Hospital.builder()
 *     .nombre("Hospital Central")
 *     .direccion("Av. Libertador 1234")
 *     .telefono("011-4567-8901")
 *     .build();
 *
 * Departamento cardiologia = Departamento.builder()
 *     .nombre("Cardiología")
 *     .especialidad(EspecialidadMedica.CARDIOLOGIA)
 *     .build();
 *
 * hospital.agregarDepartamento(cardiologia);
 * // La relación bidireccional se mantiene automáticamente
 * }</pre>
 *
 * <h2>Persistencia JPA:</h2>
 * <ul>
 *   <li><b>Tabla:</b> hospitales</li>
 *   <li><b>ID:</b> Generado automáticamente (IDENTITY strategy)</li>
 *   <li><b>Cascade:</b> ALL operations para departamentos y pacientes</li>
 *   <li><b>OrphanRemoval:</b> true (elimina entidades huérfanas)</li>
 * </ul>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Departamento
 * @see Paciente
 */
@Entity
@Table(name = "hospitales")
@Getter
@ToString(exclude = {"departamentos", "pacientes"})
@NoArgsConstructor
public class Hospital implements Serializable {
    /**
     * Identificador único del hospital.
     * Generado automáticamente por la base de datos usando estrategia IDENTITY.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre oficial del hospital.
     * Campo obligatorio con máximo 200 caracteres.
     * Ejemplo: "Hospital Central", "Clínica San José"
     */
    @Column(nullable = false, length = 200)
    private String nombre;

    /**
     * Dirección física completa del hospital.
     * Campo obligatorio con máximo 300 caracteres.
     * Debe incluir calle, número, ciudad y código postal cuando sea posible.
     * Ejemplo: "Av. Libertador 1234, Buenos Aires, CP 1020"
     */
    @Column(nullable = false, length = 300)
    private String direccion;

    /**
     * Número de teléfono principal del hospital.
     * Campo obligatorio con máximo 20 caracteres.
     * Permite diferentes formatos: "011-4567-8901", "+54 11 4567-8901"
     */
    @Column(nullable = false, length = 20)
    private String telefono;

    /**
     * Lista de departamentos médicos que pertenecen a este hospital.
     * <p>
     * Relación OneToMany bidireccional con Departamento.
     * <ul>
     *   <li><b>mappedBy:</b> "hospital" - El lado no propietario de la relación</li>
     *   <li><b>cascade:</b> ALL - Todas las operaciones se propagan a departamentos</li>
     *   <li><b>orphanRemoval:</b> true - Elimina departamentos que ya no están asociados</li>
     * </ul>
     * </p>
     * <p><b>IMPORTANTE:</b> Usar {@link #agregarDepartamento(Departamento)} para mantener
     * consistencia bidireccional. NO modificar directamente esta lista.</p>
     *
     * @see #agregarDepartamento(Departamento)
     * @see #getDepartamentos()
     */
    @OneToMany(mappedBy = "hospital", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Departamento> departamentos = new ArrayList<>();

    /**
     * Lista de pacientes registrados en este hospital.
     * <p>
     * Relación OneToMany bidireccional con Paciente.
     * <ul>
     *   <li><b>mappedBy:</b> "hospital" - El lado no propietario de la relación</li>
     *   <li><b>cascade:</b> ALL - Todas las operaciones se propagan a pacientes</li>
     *   <li><b>orphanRemoval:</b> true - Elimina pacientes que ya no están asociados</li>
     * </ul>
     * </p>
     * <p><b>IMPORTANTE:</b> Usar {@link #agregarPaciente(Paciente)} para mantener
     * consistencia bidireccional. NO modificar directamente esta lista.</p>
     *
     * @see #agregarPaciente(Paciente)
     * @see #getPacientes()
     */
    @OneToMany(mappedBy = "hospital", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Paciente> pacientes = new ArrayList<>();

    /**
     * Constructor privado usado por el Builder.
     * <p>
     * Realiza las siguientes operaciones:
     * <ol>
     *   <li>Inicializa las colecciones de departamentos y pacientes</li>
     *   <li>Valida que nombre, dirección y teléfono no sean nulos ni vacíos</li>
     *   <li>Asigna los valores validados a los campos correspondientes</li>
     * </ol>
     * </p>
     *
     * @param builder instancia de HospitalBuilder con los valores a asignar
     * @throws IllegalArgumentException si algún campo obligatorio es nulo o vacío
     */
    private Hospital(HospitalBuilder builder) {
        // Inicializar colecciones vacías para evitar NullPointerException
        this.departamentos = new ArrayList<>();
        this.pacientes = new ArrayList<>();

        // Validar y asignar campos obligatorios
        this.nombre = validarString(builder.nombre, "El nombre del hospital no puede ser nulo ni vacío");
        this.direccion = validarString(builder.direccion, "La dirección no puede ser nula ni vacía");
        this.telefono = validarString(builder.telefono, "El teléfono no puede ser nulo ni vacío");
    }

    /**
     * Builder interno para construcción fluida de instancias de Hospital.
     * <p>
     * Implementación manual del patrón Builder que permite:
     * <ul>
     *   <li>Construcción fluida e intuitiva de objetos Hospital</li>
     *   <li>Validaciones personalizadas en el método build()</li>
     *   <li>Código más legible y mantenible</li>
     * </ul>
     * </p>
     *
     * @see #builder()
     */
    public static class HospitalBuilder {
        private String nombre;
        private String direccion;
        private String telefono;

        /**
         * Establece el nombre del hospital.
         *
         * @param nombre nombre del hospital (será validado en build())
         * @return esta instancia de builder para encadenamiento fluido
         */
        public HospitalBuilder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        /**
         * Establece la dirección del hospital.
         *
         * @param direccion dirección completa del hospital (será validada en build())
         * @return esta instancia de builder para encadenamiento fluido
         */
        public HospitalBuilder direccion(String direccion) {
            this.direccion = direccion;
            return this;
        }

        /**
         * Establece el teléfono del hospital.
         *
         * @param telefono número de teléfono (será validado en build())
         * @return esta instancia de builder para encadenamiento fluido
         */
        public HospitalBuilder telefono(String telefono) {
            this.telefono = telefono;
            return this;
        }

        /**
         * Construye y retorna la instancia de Hospital con las validaciones aplicadas.
         *
         * @return nueva instancia de Hospital con todos los campos validados
         * @throws IllegalArgumentException si algún campo obligatorio es inválido
         */
        public Hospital build() {
            return new Hospital(this);
        }
    }

    /**
     * Crea y retorna una nueva instancia de HospitalBuilder.
     * <p>
     * Punto de entrada para la construcción fluida de objetos Hospital.
     * </p>
     *
     * @return nueva instancia de HospitalBuilder
     */
    public static HospitalBuilder builder() {
        return new HospitalBuilder();
    }

    /**
     * Agrega un departamento a este hospital manteniendo la relación bidireccional.
     * <p>
     * Este método garantiza que:
     * <ul>
     *   <li>El departamento no sea null</li>
     *   <li>No se agreguen departamentos duplicados</li>
     *   <li>La relación bidireccional se establezca correctamente (departamento.hospital = este hospital)</li>
     * </ul>
     * </p>
     * <p><b>Historia de Usuario:</b> HU-003 - Asociar Departamento a Hospital</p>
     *
     * @param departamento el departamento a agregar (no debe ser null ni estar ya agregado)
     */
    public void agregarDepartamento(Departamento departamento) {
        // Validar que el departamento no sea null y no esté duplicado
        if (departamento != null && !departamentos.contains(departamento)) {
            // Mantener consistencia bidireccional
            // setHospital() se encarga de agregar a la colección interna
            departamento.setHospital(this);
        }
    }

    /**
     * Agrega un paciente a este hospital manteniendo la relación bidireccional.
     * <p>
     * Este método garantiza que:
     * <ul>
     *   <li>El paciente no sea null</li>
     *   <li>No se agreguen pacientes duplicados</li>
     *   <li>La relación bidireccional se establezca correctamente (paciente.hospital = este hospital)</li>
     * </ul>
     * </p>
     * <p><b>Historia de Usuario:</b> HU-011 - Asociar Paciente a Hospital</p>
     *
     * @param paciente el paciente a agregar (no debe ser null ni estar ya agregado)
     */
    public void agregarPaciente(Paciente paciente) {
        // Validar que el paciente no sea null y no esté duplicado
        if (paciente != null && !pacientes.contains(paciente)) {
            // Mantener consistencia bidireccional
            // setHospital() se encarga de agregar a la colección interna
            paciente.setHospital(this);
        }
    }

    /**
     * Retorna una lista inmutable de todos los departamentos de este hospital.
     * <p>
     * La lista retornada es de solo lectura para proteger la integridad de la colección interna.
     * Para agregar departamentos, usar {@link #agregarDepartamento(Departamento)}.
     * </p>
     *
     * @return lista inmutable de departamentos
     * @see #agregarDepartamento(Departamento)
     */
    public List<Departamento> getDepartamentos() {
        return Collections.unmodifiableList(departamentos);
    }

    /**
     * Retorna una lista inmutable de todos los pacientes registrados en este hospital.
     * <p>
     * La lista retornada es de solo lectura para proteger la integridad de la colección interna.
     * Para agregar pacientes, usar {@link #agregarPaciente(Paciente)}.
     * </p>
     *
     * @return lista inmutable de pacientes
     * @see #agregarPaciente(Paciente)
     */
    public List<Paciente> getPacientes() {
        return Collections.unmodifiableList(pacientes);
    }

    /**
     * Retorna acceso directo a la lista mutable interna de departamentos.
     * <p>
     * <b>PACKAGE-PRIVATE:</b> Este método es solo para uso interno por entidades relacionadas
     * que necesitan mantener la consistencia bidireccional (ej: Departamento.setHospital()).
     * </p>
     * <p><b>⚠️ NO USAR</b> desde código de aplicación. Usar {@link #agregarDepartamento(Departamento)} en su lugar.</p>
     *
     * @return lista mutable interna de departamentos
     */
    List<Departamento> getInternalDepartamentos() {
        return departamentos;
    }

    /**
     * Retorna acceso directo a la lista mutable interna de pacientes.
     * <p>
     * <b>PACKAGE-PRIVATE:</b> Este método es solo para uso interno por entidades relacionadas
     * que necesitan mantener la consistencia bidireccional (ej: Paciente.setHospital()).
     * </p>
     * <p><b>⚠️ NO USAR</b> desde código de aplicación. Usar {@link #agregarPaciente(Paciente)} en su lugar.</p>
     *
     * @return lista mutable interna de pacientes
     */
    List<Paciente> getInternalPacientes() {
        return pacientes;
    }

    /**
     * Valida que un String no sea nulo ni vacío (sin considerar espacios en blanco).
     * <p>
     * Este método utilitario:
     * <ol>
     *   <li>Verifica que el valor no sea null usando Objects.requireNonNull()</li>
     *   <li>Verifica que después de trim() no quede vacío</li>
     *   <li>Retorna el valor original si pasa las validaciones</li>
     * </ol>
     * </p>
     *
     * @param valor el string a validar
     * @param mensajeError mensaje personalizado para la excepción si falla la validación
     * @return el valor original si es válido
     * @throws NullPointerException si valor es null
     * @throws IllegalArgumentException si valor está vacío (solo espacios)
     */
    private String validarString(String valor, String mensajeError) {
        // Validar que no sea null
        Objects.requireNonNull(valor, mensajeError);

        // Validar que no esté vacío (sin espacios)
        if (valor.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }

        return valor;
    }
}
