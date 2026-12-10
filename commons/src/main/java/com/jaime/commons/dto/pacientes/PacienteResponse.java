package com.jaime.commons.dto.pacientes;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un paciente")
public record PacienteResponse(

        @Schema(description = "Identificador único del paciente", example = "1")
        Long id,

        @Schema(description = "Nombre completo del paciente",
                example = "jaime Martínez López")
        String nombre,

        @Schema(description = "Edad del paciente", example = "25")
        Short edad,

        @Schema(description = "Peso del paciente en kilogramos", example = "75.0")
        Double peso,

        @Schema(description = "Estatura del paciente en metros", example = "1.75")
        Double estatura,

        @Schema(description = "Índice de masa corporal del paciente", example = "24.49")
        Double imc,

        @Schema(description = "Correo electrónico del paciente",
                example = "jaime.martinez@example.com")
        String email,

        @Schema(description = "Número telefónico de contacto del paciente",
                example = "5512345678")
        String telefono,

        @Schema(description = "Dirección del paciente", example = "Av. Reforma 256")
        String direccion,

        @Schema(description = "Número de expediente del paciente",
                example = "5X5X1X2X3X4X5X6X7X8X")
        String numExpediente

) {}
