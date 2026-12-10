package com.jaime.citas.service;

import com.jaime.citas.dto.CitaRequest;
import com.jaime.citas.dto.CitaResponse;
import com.jaime.commons.service.CrudService;

public interface CitaService extends CrudService<CitaRequest, CitaResponse> {

    void actualizarEstadoCita(Long idCita, Long idEstadoCita );
}
