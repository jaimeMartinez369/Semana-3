package com.jaime.medicos.service;

import com.jaime.commons.dto.medicos.MedicoRequest;
import com.jaime.commons.dto.medicos.MedicoResponse;
import com.jaime.commons.service.CrudService;

public interface MedicoService extends CrudService<MedicoRequest, MedicoResponse> {

    MedicoResponse obtenerMedicoPorIdSinEstado(Long id);

    void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad);
}
