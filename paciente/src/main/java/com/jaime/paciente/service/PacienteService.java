package com.jaime.paciente.service;

import com.jaime.commons.dto.pacientes.PacienteRequest;
import com.jaime.commons.dto.pacientes.PacienteResponse;
import com.jaime.commons.service.CrudService;

public interface PacienteService extends CrudService<PacienteRequest, PacienteResponse> {

    PacienteResponse obtenerPacientePorIdSinEstado(Long id);
}
