package com.example.gia.exceptions;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.exc.InvalidFormatException;

/*
 * Convierte las excepciones en respuestas JSON con la forma que espera el
 * front: { "message": "texto para el usuario" } y el código HTTP adecuado.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(EntityNotFoundException.class)
	public ResponseEntity<Map<String, String>> notFound(EntityNotFoundException ex) {
		return body(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(IllegalOperationException.class)
	public ResponseEntity<Map<String, String>> illegalOperation(IllegalOperationException ex) {
		return body(HttpStatus.CONFLICT, ex.getMessage());
	}

	@ExceptionHandler(CredencialesInvalidasException.class)
	public ResponseEntity<Map<String, String>> credenciales(CredencialesInvalidasException ex) {
		return body(HttpStatus.UNAUTHORIZED, ex.getMessage());
	}

	// UNIQUE, FK RESTRICT o CHECK de la base de datos
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, String>> integridad(DataIntegrityViolationException ex) {
		log.warn("Violacion de integridad: {}", ex.getMostSpecificCause().getMessage());
		String detalle = String.valueOf(ex.getMostSpecificCause().getMessage()).toLowerCase();
		String mensaje;
		if (detalle.contains("duplicate") || detalle.contains("duplicad") || detalle.contains("unique")) {
			mensaje = "Ya existe un registro con esos datos (correo, teléfono, cédula, NIT o identificación repetidos).";
		} else if (detalle.contains("check constraint") || detalle.contains("restricción «check»")) {
			mensaje = checkMensaje(detalle);
		} else if (detalle.contains("foreign key") || detalle.contains("llave foránea")
				|| detalle.contains("clave foránea")) {
			mensaje = "No se puede completar la operación porque el registro está relacionado con otros datos.";
		} else {
			mensaje = "Los datos no cumplen las restricciones de la base de datos.";
		}
		return body(HttpStatus.CONFLICT, mensaje);
	}

	// JSON con un valor que no se puede convertir, por ejemplo un rol que no existe en el enum
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, String>> jsonInvalido(HttpMessageNotReadableException ex) {
		if (ex.getMostSpecificCause() instanceof InvalidFormatException formato && !formato.getPath().isEmpty()) {
			String campo = formato.getPath().get(formato.getPath().size() - 1).getPropertyName();
			String mensaje = "El valor '" + formato.getValue() + "' no es válido para el campo " + campo + ".";
			Class<?> tipo = formato.getTargetType();
			if (tipo != null && tipo.isEnum()) {
				String permitidos = Arrays.stream(tipo.getEnumConstants()).map(String::valueOf)
						.collect(Collectors.joining(", "));
				mensaje += " Valores permitidos: " + permitidos + ".";
			}
			return body(HttpStatus.BAD_REQUEST, mensaje);
		}
		return body(HttpStatus.BAD_REQUEST, "Datos inválidos o con un formato incorrecto.");
	}

	@ExceptionHandler({ MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class })
	public ResponseEntity<Map<String, String>> peticionInvalida(Exception ex) {
		return body(HttpStatus.BAD_REQUEST, "Datos inválidos o con un formato incorrecto.");
	}

	// Mensajes para las restricciones CHECK conocidas de la base de datos
	private String checkMensaje(String detalle) {
		if (detalle.contains("ck_modelo_referencia_formato")) {
			return "La referencia del modelo debe tener el formato MOD-000 (por ejemplo, MOD-003).";
		}
		if (detalle.contains("ck_caja_fuerte_serial_formato")) {
			return "El serial de la caja fuerte debe tener el formato CF-0000.";
		}
		return "Los datos no cumplen las restricciones de la base de datos.";
	}

	private ResponseEntity<Map<String, String>> body(HttpStatus status, String message) {
		return ResponseEntity.status(status).body(Map.of("message", message == null ? status.getReasonPhrase() : message));
	}
}
