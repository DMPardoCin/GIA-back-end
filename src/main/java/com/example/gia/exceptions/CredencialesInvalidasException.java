package com.example.gia.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/*
 * Excepción que se lanza cuando el usuario o la contraseña del login no son
 * correctos. Responde HTTP 401 para que el front pueda distinguirla.
 */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class CredencialesInvalidasException extends Exception {

	private static final long serialVersionUID = 1L;

	public CredencialesInvalidasException(String message) {
		super(message);
	}
}
