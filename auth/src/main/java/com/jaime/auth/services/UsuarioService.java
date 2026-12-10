package com.jaime.auth.services;

import com.jaime.auth.dto.UsuarioRequest;
import com.jaime.auth.dto.UsuarioResponse;
import com.jaime.auth.dto.UsuarioUpdateRequest;

import java.util.Set;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse actualizar(String username, UsuarioUpdateRequest request);

    void eliminar(String username);
}