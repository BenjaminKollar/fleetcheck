package com.example.gestion_flota;

import com.example.gestion_flota.entity.Usuario;
import com.example.gestion_flota.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@SpringBootApplication
public class GestionFlotaApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestionFlotaApplication.class, args);
	}

	//Usuario de Prueba

	@Bean
	@ConditionalOnProperty(
			name = "app.init-data.enabled",
			havingValue = "true",
			matchIfMissing = true
	)
	CommandLineRunner initData(
			UsuarioRepository usuarioRepository,
			PasswordEncoder passwordEncoder) {

		return args -> {
			if (usuarioRepository.findByEmail("admin@fleetcheck.com").isEmpty()) {
				Usuario user = new Usuario();
				user.setEmail("admin@fleetcheck.com");
				user.setPassword(passwordEncoder.encode("123456"));
				usuarioRepository.save(user);

				System.out.println("=====================================================");
				System.out.println(">>> USUARIO CREADO: admin@fleetcheck.com / 123456 <<<");
				System.out.println("=====================================================");
			} else {
				System.out.println(">>> EL USUARIO YA EXISTE EN LA BD <<<");
			}
		};
	}
}