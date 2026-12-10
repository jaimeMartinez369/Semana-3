package com.jaime.auth.services;

import com.jaime.auth.dto.LoginRequest;
import com.jaime.auth.dto.TokenResponse;

public  interface AuthService {
    TokenResponse autenticar(

            LoginRequest request) throws Exception;
}