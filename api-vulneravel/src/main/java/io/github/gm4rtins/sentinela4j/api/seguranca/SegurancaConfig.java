package io.github.gm4rtins.sentinela4j.api.seguranca;

import java.security.SecureRandom;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import io.github.gm4rtins.sentinela4j.api.laboratorio.LaboratorioProperties;
import io.github.gm4rtins.sentinela4j.api.usuario.UsuarioRepository;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableConfigurationProperties(LaboratorioProperties.class)
class SegurancaConfig {

	@Bean
	SecurityFilterChain filtros(HttpSecurity http) throws Exception {
		return http
				// Sem cookies de sessão: cada requisição leva o token no cabeçalho.
				.csrf(csrf -> csrf.disable())
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(regras -> regras
						.requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
						.requestMatchers("/actuator/health").permitAll()
						// Erros são encaminhados para /error; sem isto, um 400 ou 500 vira 401.
						.requestMatchers("/error").permitAll()
						.anyRequest().authenticated())
				.oauth2ResourceServer(servidor -> servidor.jwt(Customizer.withDefaults()))
				.build();
	}

	@Bean
	PasswordEncoder codificadorDeSenha() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	UserDetailsService usuariosParaLogin(UsuarioRepository usuarios) {
		return email -> usuarios.findByEmail(email)
				.map(u -> User.withUsername(u.getEmail())
						.password(u.getSenhaHash())
						.roles(u.getPapel().name())
						.build())
				.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
	}

	@Bean
	AuthenticationManager autenticador(UserDetailsService usuarios, PasswordEncoder codificador) {
		var provedor = new DaoAuthenticationProvider(usuarios);
		provedor.setPasswordEncoder(codificador);
		return new ProviderManager(provedor);
	}

	/** Gerada a cada inicialização: não há segredo no código, e reiniciar invalida os tokens. */
	@Bean
	SecretKey chaveJwt() {
		byte[] bytes = new byte[32];
		new SecureRandom().nextBytes(bytes);
		return new SecretKeySpec(bytes, "HmacSHA256");
	}

	@Bean
	JwtEncoder codificadorJwt(SecretKey chave) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(chave));
	}

	@Bean
	JwtDecoder decodificadorJwt(SecretKey chave) {
		return NimbusJwtDecoder.withSecretKey(chave).macAlgorithm(MacAlgorithm.HS256).build();
	}

	@Bean
	JwtAuthenticationConverter conversorDePapeis() {
		var papeis = new JwtGrantedAuthoritiesConverter();
		papeis.setAuthoritiesClaimName("papel");
		papeis.setAuthorityPrefix("ROLE_");
		var conversor = new JwtAuthenticationConverter();
		conversor.setJwtGrantedAuthoritiesConverter(papeis);
		return conversor;
	}

}
