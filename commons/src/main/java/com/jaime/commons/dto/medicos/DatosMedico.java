package com.jaime.commons.dto.medicos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un médico asociado a una cita")
public record DatosMedico(

        @Schema(description = "Nombre completo del médico", example = "Alejandro García Ortiz")
        String nombre,

        @Schema(description = "Cédula profesional del médico", example = "123456789012")
        String cedulaProfesional,

        @Schema(description = "Nombre de la especialidad médica", example = "Cardiología")
        String especialidad

) {}


