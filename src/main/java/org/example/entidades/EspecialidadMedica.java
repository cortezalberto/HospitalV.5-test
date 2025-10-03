package org.example.entidades;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enumeración de las especialidades médicas disponibles en el sistema hospitalario.
 * <p>
 * Define las áreas de práctica médica que pueden tener los médicos y los departamentos.
 * Cada especialidad tiene una descripción en español para mostrar en interfaces de usuario.
 * </p>
 *
 * <h2>Uso en el Sistema:</h2>
 * <ul>
 *   <li>Los {@link Medico}s tienen una especialidad que define su área de práctica</li>
 *   <li>Los {@link Departamento}s tienen una especialidad que agrupa médicos del mismo campo</li>
 *   <li>Para programar una {@link Cita}, la especialidad del médico debe coincidir con la del departamento de la sala</li>
 * </ul>
 *
 * <h2>Especialidades Disponibles:</h2>
 * <p>El sistema soporta 12 especialidades médicas comunes:</p>
 * <ul>
 *   <li><b>CARDIOLOGIA:</b> Especializada en el corazón y sistema circulatorio</li>
 *   <li><b>NEUROLOGIA:</b> Especializada en el sistema nervioso</li>
 *   <li><b>PEDIATRIA:</b> Especializada en la salud infantil</li>
 *   <li><b>TRAUMATOLOGIA:</b> Especializada en lesiones del sistema musculoesquelético</li>
 *   <li><b>GINECOLOGIA:</b> Especializada en salud femenina</li>
 *   <li><b>UROLOGIA:</b> Especializada en el sistema urinario</li>
 *   <li><b>OFTALMOLOGIA:</b> Especializada en salud ocular</li>
 *   <li><b>DERMATOLOGIA:</b> Especializada en la piel</li>
 *   <li><b>PSIQUIATRIA:</b> Especializada en salud mental</li>
 *   <li><b>MEDICINA_GENERAL:</b> Atención médica general</li>
 *   <li><b>CIRUGIA_GENERAL:</b> Procedimientos quirúrgicos generales</li>
 *   <li><b>ANESTESIOLOGIA:</b> Especializada en anestesia y manejo del dolor</li>
 * </ul>
 *
 * <h2>Ejemplo de Uso:</h2>
 * <pre>{@code
 * // Crear departamento con especialidad
 * Departamento cardiologia = Departamento.builder()
 *     .nombre("Cardiología")
 *     .especialidad(EspecialidadMedica.CARDIOLOGIA)
 *     .build();
 *
 * // Crear médico con la misma especialidad
 * Medico cardiologo = Medico.builder()
 *     .nombre("Carlos")
 *     .apellido("González")
 *     .especialidad(EspecialidadMedica.CARDIOLOGIA)
 *     // ... otros campos
 *     .build();
 *
 * // Obtener descripción legible
 * String desc = EspecialidadMedica.CARDIOLOGIA.getDescripcion(); // "Cardiología"
 * }</pre>
 *
 * @author Los Cortez Development Team
 * @version 1.0
 * @since 2025-10
 * @see Medico
 * @see Departamento
 * @see Sala
 */
@RequiredArgsConstructor
@Getter
public enum EspecialidadMedica {
    /** Especialidad médica enfocada en el corazón y sistema circulatorio */
    CARDIOLOGIA("Cardiología"),

    /** Especialidad médica enfocada en el sistema nervioso central y periférico */
    NEUROLOGIA("Neurología"),

    /** Especialidad médica enfocada en la salud infantil y adolescente */
    PEDIATRIA("Pediatría"),

    /** Especialidad médica enfocada en lesiones y enfermedades del sistema musculoesquelético */
    TRAUMATOLOGIA("Traumatología"),

    /** Especialidad médica enfocada en la salud reproductiva femenina */
    GINECOLOGIA("Ginecología"),

    /** Especialidad médica enfocada en el sistema urinario y reproductor masculino */
    UROLOGIA("Urología"),

    /** Especialidad médica enfocada en la salud ocular y visual */
    OFTALMOLOGIA("Oftalmología"),

    /** Especialidad médica enfocada en enfermedades de la piel, cabello y uñas */
    DERMATOLOGIA("Dermatología"),

    /** Especialidad médica enfocada en diagnóstico y tratamiento de trastornos mentales */
    PSIQUIATRIA("Psiquiatría"),

    /** Atención médica general y preventiva para pacientes adultos */
    MEDICINA_GENERAL("Medicina General"),

    /** Especialidad quirúrgica que abarca procedimientos abdominales y otros */
    CIRUGIA_GENERAL("Cirugía General"),

    /** Especialidad médica enfocada en anestesia, sedación y manejo del dolor */
    ANESTESIOLOGIA("Anestesiología");

    /**
     * Descripción en español de la especialidad médica.
     * Utilizada para mostrar en interfaces de usuario y reportes.
     */
    private final String descripcion;
}
