package com.example.gia.config;

import java.sql.Connection;
import java.util.Arrays;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.example.gia.entities.RolUsuario;

import lombok.extern.slf4j.Slf4j;

/*
 * Hibernate (ddl-auto=update) crea la restriccion CHECK de empleado.rol con los
 * valores del enum RolUsuario la primera vez, pero nunca la actualiza. Al agregar
 * un rol nuevo (por ejemplo CONTADOR) la base lo rechazaria. Este componente
 * regenera la restriccion al arrancar para que siempre coincida con el enum.
 */
@Slf4j
@Component
public class RolCheckConstraintSync implements ApplicationRunner {

	private static final String TABLA = "empleado";
	private static final String RESTRICCION = "empleado_rol_check";

	private final DataSource dataSource;
	private final JdbcTemplate jdbc;

	public RolCheckConstraintSync(DataSource dataSource) {
		this.dataSource = dataSource;
		this.jdbc = new JdbcTemplate(dataSource);
	}

	@Override
	public void run(ApplicationArguments args) {
		try {
			if (!esPostgres()) {
				return;
			}
			String valores = Arrays.stream(RolUsuario.values())
					.map(rol -> "'" + rol.name() + "'")
					.collect(Collectors.joining(", "));
			jdbc.execute("ALTER TABLE " + TABLA + " DROP CONSTRAINT IF EXISTS " + RESTRICCION);
			jdbc.execute("ALTER TABLE " + TABLA + " ADD CONSTRAINT " + RESTRICCION
					+ " CHECK (rol IS NULL OR rol IN (" + valores + "))");
			log.info("Restriccion {} sincronizada con los roles: {}", RESTRICCION, valores);
		} catch (Exception ex) {
			log.warn("No se pudo sincronizar la restriccion {}: {}", RESTRICCION, ex.getMessage());
		}
	}

	private boolean esPostgres() throws Exception {
		try (Connection con = dataSource.getConnection()) {
			return con.getMetaData().getDatabaseProductName().toLowerCase().contains("postgres");
		}
	}
}
