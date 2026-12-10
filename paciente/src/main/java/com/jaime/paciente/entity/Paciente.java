package com.jaime.paciente.entity;

import com.jaime.commons.enums.EstadoRegistro;
import com.jaime.commons.exceptions.ConflictoException;
import com.jaime.commons.utils.StringCustomUtils;
import com.jaime.commons.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "PACIENTES")
@AllArgsConstructor
@NoArgsConstructor
@Builder @Getter
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PACIENTE")
    private Long id;

    @Column(name = "NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", length = 50, nullable = false)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", length = 50, nullable = false)
    private String apellidoMaterno;

    @Column(name = "EDAD", nullable = false)
    private Short edad;

    @Column(name = "PESO", nullable = false)
    private Double peso;

    @Column(name = "ESTATURA", nullable = false)
    private Double estatura;

    @Column(name = "IMC", nullable = false)
    private Double imc;

    @Column(name = "EMAIL", length = 100, nullable = false)
    private String email;

    @Column(name = "NUM_EXPEDIENTE", length = 20, nullable = false)
    private String numExpediente;

    @Column(name = "TELEFONO", length = 10, nullable = false)
    private String telefono;

    @Column(name = "DIRECCION", length = 150, nullable = false)
    private String direccion;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "ESTADO_REGISTRO",
            columnDefinition = "estado_registro",
            nullable = false)
    private EstadoRegistro estadoRegistro;

    public String obtenerNombreCompleto() {
        return String.join(" ",
                this.getNombre(),
                this.getApellidoPaterno(),
                this.getApellidoMaterno());
    }

    public static void validarDatos(
            String nombre, String apellidoPaterno,
            String apellidoMaterno, Short edad,
            Double peso, Double estatura,
            String email, String telefono, String direccion) {

        StringCustomUtils.validarTamanio(nombre, 1, 50,
                "El nombre es requerido y debe contener entre 1 y 50 caracteres");

        StringCustomUtils.validarTamanio(apellidoPaterno, 1, 50,
                "El apellido paterno es requerido y debe contener entre 1 y 50 caracteres");

        StringCustomUtils.validarTamanio(apellidoMaterno, 1, 50,
                "El apellido materno es requerido y debe contener entre 1 y 50 caracteres");

        StringCustomUtils.validarTamanio(direccion, 1, 150,
                "La dirección es requerida y debe contener entre 1 y 150 caracteres");

        StringCustomUtils.validarEmail(email,
                "El email es requerido y debe tener un formato válido");

        StringCustomUtils.validarTelefono(telefono,
                "El teléfono es requerido y debe contener exactamente 10 dígitos numéricos");

        ValoresNumericosUtils.validarRangoShort(
                edad, (short) 1, (short) 100,
                "La edad es requerida y debe estar entre 1 y 100 años");

        ValoresNumericosUtils.validarRangoDouble(peso, 0.1, 200.0,
                "El peso es requerido y debe estar entre 0.1 y 200 kg");

        ValoresNumericosUtils.validarRangoDouble(estatura, 1.0, 2.0,
                "La estatura es requerida y debe estar entre 1.0 y 2.0 metros");
    }

    private void validarNoEliminado() {
        if (this.estadoRegistro == EstadoRegistro.ELIMINADO)
            throw new ConflictoException("El paciente ya está eliminado");
    }

    public void eliminar() {
        validarNoEliminado();
        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    private static Double calcularIMC(Double peso, Double estatura) {

        Double imc = peso / Math.pow(estatura, 2);

        ValoresNumericosUtils.validarRangoDouble(imc, 10.0, 50.0,
                "El IMC debe estar entre 10.0 y 50.0");

        return imc;
    }

    private static String generarNumExpediente(String telefono) {
        return String.join("X", telefono.split("")) + "X";
    }

    public void actualizar(
            String nombre, String apellidoPaterno,
            String apellidoMaterno, Short edad,
            Double peso, Double estatura,
            String email, String telefono, String direccion) {

        validarNoEliminado();

        validarDatos(nombre, apellidoPaterno, apellidoMaterno,
                edad, peso, estatura, email, telefono, direccion);

        Double nuevoImc = calcularIMC(peso, estatura);

        this.nombre = nombre.trim();
        this.apellidoPaterno = apellidoPaterno.trim();
        this.apellidoMaterno = apellidoMaterno.trim();
        this.edad = edad;
        this.peso = peso;
        this.estatura = estatura;
        this.imc = nuevoImc;
        this.email = email.trim().toLowerCase();
        this.telefono = telefono.trim();
        this.numExpediente = generarNumExpediente(telefono.trim());
        this.direccion = direccion.trim();
    }

    public static Paciente crear(
            String nombre, String apellidoPaterno,
            String apellidoMaterno, Short edad,
            Double peso, Double estatura,
            String email, String telefono, String direccion) {

        validarDatos(nombre, apellidoPaterno, apellidoMaterno,
                edad, peso, estatura, email, telefono, direccion);

        return Paciente.builder()
                .nombre(nombre.trim())
                .apellidoPaterno(apellidoPaterno.trim())
                .apellidoMaterno(apellidoMaterno.trim())
                .edad(edad)
                .peso(peso)
                .estatura(estatura)
                .imc(calcularIMC(peso, estatura))
                .email(email.trim().toLowerCase())
                .telefono(telefono.trim())
                .numExpediente(generarNumExpediente(telefono.trim()))
                .direccion(direccion.trim())
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }
}
