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
 * Entidad que representa un Departamento médico en el sistema hospitalario.
 * <p>
 * Un departamento es una unidad organizacional especializada dentro de un hospital,
 * responsable de agrupar médicos y salas según una especialidad médica específica
 * (Cardiología, Pediatría, Traumatología, etc.).
 * </p>
 *
 * <h2>Características Principales:</h2>
 * <ul>
 *   <li>Cada departamento tiene una especialidad médica única asignada</li>
 *   <li>Agrupa médicos con la misma especialidad</li>
 *   <li>Administra las salas (consultorios, quirófanos) asociadas</li>
 *   <li>Mantiene relación bidireccional con Hospital</li>
 *   <li>Operaciones en cascada para médicos y salas</li>
 * </ul>
 *
 * <h2>Patrón Builder Manual:</h2>
 * <p>
 * Utiliza implementación manual del patrón Builder para permitir validaciones
 * personalizadas y correcta inicialización de colecciones.
 * </p>
 *
 * <h2>Ejemplo de Uso:</h2>
 * <pre>{@code
 * Departamento cardiologia = Departamento.builder()
 *     .nombre("Cardiología")
 *     .especialidad(EspecialidadMedica.CARDIOLOGIA)
 *     .build();
 *
 * Medico cardiologo = Medico.builder()
 *     .nombre("Carlos")
 *     .apellido("González")
 *     .dni("12345678")
 *     .numeroMatricula("MP-12345")
 *     .especialidad(EspecialidadMedica.CARDIOLOGIA)
 *     .build();
 *
 * cardiologia.agregarMedico(cardiologo);
 * // La relación bidireccional se mantiene automáticamente
 * }</pre>
 *
 * <h2>Persistencia JPA:</h2>
 * <ul>
 *   <li><b>Tabla:</b> departamentos</li>
 *   <li><b>ID:</b> Generado automáticamente (IDENTITY strategy)</li>
 *   <li><b>Cascade:</b> ALL operations para médicos y salas (orphanRemoval: true)</li>
 *   <li><b>Relaciones:</b>
 *     <ul>
 *       <li>ManyToOne con Hospital (bidireccional)</li>
 *       <li>OneToMany con Medico (bidireccional, cascade ALL)</li>
 *       <li>OneToMany con Sala (bidireccional, cascade ALL)</li>
 *     </ul>
 *   </li>
 * </ul>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Hospital
 * @see Medico
 * @see Sala
 * @see EspecialidadMedica
 */
@Entity
@Table(name = "departamentos")
@Getter
@ToString(exclude = {"hospital", "medicos", "salas"})
@NoArgsConstructor
public class Departamento implements Serializable {
    /**
     * Identificador único del departamento.
     * Generado automáticamente por la base de datos usando estrategia IDENTITY.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre del departamento médico.
     * Campo obligatorio con máximo 150 caracteres.
     * Ejemplos: "Cardiología", "Pediatría", "Traumatología"
     */
    @Column(nullable = false, length = 150)
    private String nombre;

    /**
     * Especialidad médica del departamento.
     * Define el tipo de atención médica que brinda este departamento.
     * Todos los médicos asignados deben tener esta misma especialidad.
     *
     * @see EspecialidadMedica
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private EspecialidadMedica especialidad;

    /**
     * Hospital al que pertenece este departamento.
     * Relación ManyToOne bidireccional con Hospital.
     * Carga lazy para optimizar consultas.
     *
     * @see Hospital
     * @see #setHospital(Hospital)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id")
    private Hospital hospital;

    /**
     * Lista de médicos que trabajan en este departamento.
     * <p>
     * Relación OneToMany bidireccional con Medico.
     * <ul>
     *   <li><b>mappedBy:</b> "departamento" - El lado no propietario</li>
     *   <li><b>cascade:</b> ALL - Todas las operaciones se propagan</li>
     *   <li><b>orphanRemoval:</b> true - Elimina médicos huérfanos</li>
     * </ul>
     * </p>
     * <p><b>IMPORTANTE:</b> Usar {@link #agregarMedico(Medico)} para mantener
     * consistencia bidireccional. NO modificar directamente esta lista.</p>
     *
     * @see #agregarMedico(Medico)
     * @see #getMedicos()
     */
    @OneToMany(mappedBy = "departamento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Medico> medicos = new ArrayList<>();

    /**
     * Lista de salas que pertenecen a este departamento.
     * <p>
     * Relación OneToMany bidireccional con Sala.
     * <ul>
     *   <li><b>mappedBy:</b> "departamento" - El lado no propietario</li>
     *   <li><b>cascade:</b> ALL - Todas las operaciones se propagan</li>
     *   <li><b>orphanRemoval:</b> true - Elimina salas huérfanas</li>
     * </ul>
     * </p>
     *
     * @see #crearSala(String, String)
     * @see #getSalas()
     */
    @OneToMany(mappedBy = "departamento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Sala> salas = new ArrayList<>();

    /**
     * Constructor privado usado por el Builder.
     * <p>
     * Realiza las siguientes operaciones:
     * <ol>
     *   <li>Inicializa las colecciones de médicos y salas vacías</li>
     *   <li>Valida que nombre no sea nulo ni vacío</li>
     *   <li>Valida que especialidad no sea nula</li>
     *   <li>Asigna los valores validados a los campos</li>
     * </ol>
     * </p>
     *
     * @param builder instancia de DepartamentoBuilder con los valores a asignar
     * @throws IllegalArgumentException si el nombre es nulo o vacío
     * @throws NullPointerException si la especialidad es nula
     */
    private Departamento(DepartamentoBuilder builder) {
        // Inicializar colecciones vacías para evitar NullPointerException
        this.medicos = new ArrayList<>();
        this.salas = new ArrayList<>();

        // Validar y asignar campos obligatorios
        this.nombre = validarString(builder.nombre, "El nombre del departamento no puede ser nulo ni vacío");
        this.especialidad = Objects.requireNonNull(builder.especialidad, "La especialidad no puede ser nula");
    }

    /**
     * Builder interno para construcción fluida de instancias de Departamento.
     * <p>
     * Implementación manual del patrón Builder que permite validaciones personalizadas.
     * </p>
     *
     * @see #builder()
     */
    public static class DepartamentoBuilder {
        private String nombre;
        private EspecialidadMedica especialidad;

        /**
         * Establece el nombre del departamento.
         *
         * @param nombre nombre del departamento (será validado en build())
         * @return esta instancia de builder para encadenamiento fluido
         */
        public DepartamentoBuilder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        /**
         * Establece la especialidad médica del departamento.
         *
         * @param especialidad especialidad del departamento (será validada en build())
         * @return esta instancia de builder para encadenamiento fluido
         */
        public DepartamentoBuilder especialidad(EspecialidadMedica especialidad) {
            this.especialidad = especialidad;
            return this;
        }

        /**
         * Construye y retorna la instancia de Departamento con las validaciones aplicadas.
         *
         * @return nueva instancia de Departamento con todos los campos validados
         * @throws IllegalArgumentException si algún campo obligatorio es inválido
         */
        public Departamento build() {
            return new Departamento(this);
        }
    }

    /**
     * Crea y retorna una nueva instancia de DepartamentoBuilder.
     * <p>
     * Punto de entrada para la construcción fluida de objetos Departamento.
     * </p>
     *
     * @return nueva instancia de DepartamentoBuilder
     */
    public static DepartamentoBuilder builder() {
        return new DepartamentoBuilder();
    }

    /**
     * Establece el hospital al que pertenece este departamento.
     * <p>
     * Mantiene la consistencia bidireccional de la relación:
     * <ol>
     *   <li>Si ya pertenecía a otro hospital, se remueve de ese hospital</li>
     *   <li>Establece el nuevo hospital</li>
     *   <li>Se agrega a la lista de departamentos del nuevo hospital</li>
     * </ol>
     * </p>
     * <p><b>Historia de Usuario:</b> HU-003 - Asociar Departamento a Hospital</p>
     *
     * @param hospital el hospital al que pertenecerá este departamento
     */
    public void setHospital(Hospital hospital) {
        if (this.hospital != hospital) {
            // Remover del hospital anterior si existe
            if (this.hospital != null) {
                this.hospital.getInternalDepartamentos().remove(this);
            }
            // Establecer nuevo hospital
            this.hospital = hospital;
            // Agregar al nuevo hospital si no es null
            if (hospital != null) {
                hospital.getInternalDepartamentos().add(this);
            }
        }
    }

    /**
     * Agrega un médico a este departamento manteniendo la relación bidireccional.
     * <p>
     * Este método garantiza que:
     * <ul>
     *   <li>El médico no sea null</li>
     *   <li>No se agreguen médicos duplicados</li>
     *   <li>La relación bidireccional se establezca correctamente (medico.departamento = este departamento)</li>
     * </ul>
     * </p>
     * <p><b>Historia de Usuario:</b> HU-008 - Asociar Médico a Departamento</p>
     *
     * @param medico el médico a agregar (no debe ser null ni estar ya agregado)
     */
    public void agregarMedico(Medico medico) {
        // Validar que el médico no sea null y no esté duplicado
        if (medico != null && !medicos.contains(medico)) {
            // Agregar a la colección interna
            medicos.add(medico);
            // Mantener consistencia bidireccional
            medico.setDepartamento(this);
        }
    }

    /**
     * Factory method que crea y registra una sala en este departamento.
     * <p>
     * Este método:
     * <ol>
     *   <li>Crea una nueva sala usando el builder</li>
     *   <li>Asocia automáticamente la sala a este departamento</li>
     *   <li>Agrega la sala a la lista interna de salas</li>
     *   <li>Retorna la sala creada para su uso inmediato</li>
     * </ol>
     * </p>
     * <p><b>Patrón de Diseño:</b> Factory Method</p>
     * <p><b>Historia de Usuario:</b> HU-012 - Crear Sala en Departamento</p>
     *
     * @param numero identificador único de la sala (ej: "CARD-101", "PED-201")
     * @param tipo tipo de sala (ej: "Consultorio", "Quirófano", "Emergencias")
     * @return la sala recién creada y registrada en este departamento
     */
    public Sala crearSala(String numero, String tipo) {
        // Crear sala usando builder con este departamento
        Sala sala = Sala.builder()
                .numero(numero)
                .tipo(tipo)
                .departamento(this)
                .build();
        // Agregar a la colección interna
        salas.add(sala);
        return sala;
    }

    /**
     * Retorna una lista inmutable de todos los médicos de este departamento.
     * <p>
     * La lista retornada es de solo lectura para proteger la integridad de la colección interna.
     * Para agregar médicos, usar {@link #agregarMedico(Medico)}.
     * </p>
     *
     * @return lista inmutable de médicos
     * @see #agregarMedico(Medico)
     */
    public List<Medico> getMedicos() {
        return Collections.unmodifiableList(medicos);
    }

    /**
     * Retorna una lista inmutable de todas las salas de este departamento.
     * <p>
     * La lista retornada es de solo lectura para proteger la integridad de la colección interna.
     * Para agregar salas, usar {@link #crearSala(String, String)}.
     * </p>
     *
     * @return lista inmutable de salas
     * @see #crearSala(String, String)
     */
    public List<Sala> getSalas() {
        return Collections.unmodifiableList(salas);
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
