package com.jaime.citas.service;

import com.jaime.citas.clients.MedicoClient;
import com.jaime.citas.clients.PacienteClient;
import com.jaime.citas.dto.CitaRequest;
import com.jaime.citas.dto.CitaResponse;
import com.jaime.citas.entity.Cita;
import com.jaime.citas.enums.EstadoCita;
import com.jaime.citas.mapper.CitaMapper;
import com.jaime.citas.repository.CitaRepository;
import com.jaime.commons.dto.medicos.MedicoResponse;
import com.jaime.commons.dto.pacientes.PacienteResponse;
import com.jaime.commons.enums.DisponibilidadMedico;
import com.jaime.commons.enums.EstadoRegistro;
import com.jaime.commons.exceptions.ConflictoException;
import com.jaime.commons.exceptions.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;
    private final CitaMapper citaMapper;
    private final MedicoClient medicoClient;
    private final PacienteClient pacienteClient;

    // LISTAR CITAS

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponse> listar() {

        log.info("Listando todas las citas activas");

        return citaRepository
                .findAllByEstadoRegistro(EstadoRegistro.ACTIVO)
                .stream()
                .map(cita -> citaMapper.entidadAResponse(
                        cita,
                        obtenerPacienteSinEstado(cita.getIdPaciente()),
                        obtenerMedicoSinEstado(cita.getIdMedico())
                )).toList();
    }

    // OBTENER CITA POR ID

    @Override
    @Transactional(readOnly = true)
    public CitaResponse obtenerPorId(Long id) {

        Cita cita = obtenerCitaOException(id);

        return citaMapper.entidadAResponse(
                cita,
                obtenerPacienteSinEstado(cita.getIdPaciente()),
                obtenerMedicoSinEstado(cita.getIdMedico())
        );
    }

    // REGISTRAR CITA

    @Override
    public CitaResponse registrar(CitaRequest request) {

        log.info("Registrando nueva cita...");

        PacienteResponse paciente =
                obtenerPacienteActivo(request.idPaciente());

        MedicoResponse medico =
                obtenerMedicoActivo(request.idMedico());

        validarMedicoActivoDisponible(medico);

        Cita cita = citaMapper.requestAEntidad(request);

        citaRepository.saveAndFlush(cita);

        cambiarDisponibilidadMedicoSegunEstadoCita(
                medico.id(),
                cita.getEstadoCita()
        );

        log.info("Cita registrada");

        return citaMapper.entidadAResponse(
                cita,
                paciente,
                medico
        );
    }

    // ACTUALIZAR CITA

    @Override
    public CitaResponse actualizar(CitaRequest request, Long id) {

        Cita cita = obtenerCitaOException(id);

        // Validar que la cita permita modificaciones

        if (cita.getEstadoCita() == EstadoCita.EN_CURSO
                || cita.getEstadoCita() == EstadoCita.FINALIZADA
                || cita.getEstadoCita() == EstadoCita.CANCELADA) {

            throw new ConflictoException(
                    "La cita no puede actualizarse en su estado actual"
            );
        }

        // Validar paciente activo

        PacienteResponse paciente =
                obtenerPacienteActivo(request.idPaciente());

        // Guardar el ID del médico anterior

        Long idMedicoAnterior = cita.getIdMedico();

        // Consultar al médico solicitado

        MedicoResponse medico =
                obtenerMedicoActivo(request.idMedico());

        // Verificar si se está cambiando de médico

        boolean cambioMedico =
                !idMedicoAnterior.equals(request.idMedico());

        // Validar disponibilidad solamente si cambia el médico

        if (cambioMedico) {
            validarMedicoActivoDisponible(medico);
        }

        log.info("Actualizando cita con id: {}", id);

        cita.actualizar(
                request.idPaciente(),
                request.idMedico(),
                request.fechaCita(),
                request.sintomas()
        );

        citaRepository.saveAndFlush(cita);

        // Actualizar disponibilidad si cambió el médico

        if (cambioMedico) {

            actualizarDisponibilidadMedico(
                    idMedicoAnterior,
                    DisponibilidadMedico.DISPONIBLE.getCodigo()
            );

            cambiarDisponibilidadMedicoSegunEstadoCita(
                    medico.id(),
                    cita.getEstadoCita()
            );
        }

        log.info("Cita con id {} actualizada", id);

        return citaMapper.entidadAResponse(
                cita,
                paciente,
                medico
        );
    }

    // ACTUALIZAR ESTADO DE CITA

    @Override
    public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {

        Cita cita = obtenerCitaOException(idCita);

        log.info("Actualizando estado de la cita con id: {}", idCita);

        cita.actualizarEstadoCita(
                EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita)
        );

        cambiarDisponibilidadMedicoSegunEstadoCita(
                cita.getIdMedico(),
                cita.getEstadoCita()
        );

        log.info("Estado de la cita con id {} actualizado", idCita);
    }

    // ELIMINAR CITA

    @Override
    public void eliminar(Long id) {

        Cita cita = obtenerCitaOException(id);

        log.info("Eliminando cita con id: {}", id);

        cita.eliminar();

        citaRepository.saveAndFlush(cita);

        if (cita.getEstadoCita() == EstadoCita.PENDIENTE) {

            actualizarDisponibilidadMedico(
                    cita.getIdMedico(),
                    DisponibilidadMedico.DISPONIBLE.getCodigo()
            );
        }

        log.info("Cita con id {} marcada como eliminada", id);
    }


    private Cita obtenerCitaOException(Long id) {

        log.info("Buscando cita activa con id: {}", id);

        return citaRepository
                .findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cita activa no encontrada con id: " + id
                ));
    }


    private MedicoResponse obtenerMedicoActivo(Long id) {

        log.info(
                "Buscando medico activo con id {} en el servicio remoto...",
                id
        );

        return medicoClient.obtenerMedicoActivoPorId(id);
    }

    private MedicoResponse obtenerMedicoSinEstado(Long id) {

        log.info(
                "Buscando medico sin estado con id {} en el servicio remoto...",
                id
        );

        return medicoClient.obtenerMedicoSinEstadoPorId(id);
    }

    private void validarMedicoActivoDisponible(MedicoResponse medico) {

        log.info("Validando si el medico activo esta disponible...");

        if (!DisponibilidadMedico.DISPONIBLE.getCodigo()
                .equals(medico.idDisponibilidad())) {

            throw new ConflictoException(
                    "El medico activo no esta disponible para consulta"
            );
        }
    }

    private void actualizarDisponibilidadMedico(
            Long idMedico,
            Long idDisponibilidad) {

        log.info("Actualizando disponibilidad del medico en el servicio remoto...");

        medicoClient.actualizarDisponibilidadMedico(
                idMedico,
                idDisponibilidad
        );

        log.info("Disponibilidad del medico actualizada");
    }

    private void cambiarDisponibilidadMedicoSegunEstadoCita(
            Long idMedico,
            EstadoCita estadoCita) {

        switch (estadoCita) {

            case PENDIENTE, CONFIRMADA ->
                    actualizarDisponibilidadMedico(
                            idMedico,
                            DisponibilidadMedico.NO_DISPONIBLE.getCodigo()
                    );

            case FINALIZADA, CANCELADA ->
                    actualizarDisponibilidadMedico(
                            idMedico,
                            DisponibilidadMedico.DISPONIBLE.getCodigo()
                    );

            case EN_CURSO ->
                    actualizarDisponibilidadMedico(
                            idMedico,
                            DisponibilidadMedico.EN_CONSULTA.getCodigo()
                    );
        }
    }

    // MÉTODOS FEIGN - PACIENTES

    private PacienteResponse obtenerPacienteActivo(Long id) {

        log.info(
                "Buscando paciente activo con id {} en el servicio remoto...",
                id
        );

        return pacienteClient.obtenerPacienteActivoPorId(id);
    }

    private PacienteResponse obtenerPacienteSinEstado(Long id) {

        log.info(
                "Buscando paciente sin estado con id {} en el servicio remoto...",
                id
        );

        return pacienteClient.obtenerPacienteSinEstadoActivoPorId(id);
    }
}