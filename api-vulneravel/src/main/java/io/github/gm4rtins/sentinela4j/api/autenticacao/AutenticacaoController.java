package io.github.gm4rtins.sentinela4j.api.autenticacao;

import java.time.Instant;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import io.github.gm4rtins.sentinela4j.api.laboratorio.LaboratorioProperties;
import io.github.gm4rtins.sentinela4j.api.usuario.Papel;
import io.github.gm4rtins.sentinela4j.api.usuario.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
class AutenticacaoController {

	record LoginRequest(@NotBlank String email, @NotBlank String senha) {
	}

	record LoginResponse(String token, String tipo, Instant expiraEm) {
	}

	record UsuarioAtual(Long id, String nome, Papel papel) {
	}

	private final AuthenticationManager autenticador;
	private final UsuarioRepository usuarios;
	private final JwtEncoder jwt;
	private final LaboratorioProperties laboratorio;

	AutenticacaoController(AuthenticationManager autenticador, UsuarioRepository usuarios, JwtEncoder jwt,
			LaboratorioProperties laboratorio) {
		this.autenticador = autenticador;
		this.usuarios = usuarios;
		this.jwt = jwt;
		this.laboratorio = laboratorio;
	}

	@PostMapping("/login")
	LoginResponse login(@Valid @RequestBody LoginRequest pedido) {
		autenticador.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(pedido.email(), pedido.senha()));
		var usuario = usuarios.findByEmail(pedido.email()).orElseThrow();

		var agora = Instant.now();
		var expiraEm = agora.plus(laboratorio.validadeToken());
		var dados = JwtClaimsSet.builder()
				.subject(usuario.getId().toString())
				.issuedAt(agora)
				.expiresAt(expiraEm)
				.claim("nome", usuario.getNome())
				.claim("papel", usuario.getPapel().name())
				.build();
		var cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
		var token = jwt.encode(JwtEncoderParameters.from(cabecalho, dados)).getTokenValue();
		return new LoginResponse(token, "Bearer", expiraEm);
	}

	@GetMapping("/eu")
	UsuarioAtual eu(@AuthenticationPrincipal Jwt token) {
		return new UsuarioAtual(Long.valueOf(token.getSubject()), token.getClaimAsString("nome"),
				Papel.valueOf(token.getClaimAsString("papel")));
	}

	/** Mesma resposta para e-mail inexistente e senha errada. */
	@ExceptionHandler(AuthenticationException.class)
	ProblemDetail credenciaisInvalidas() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos");
	}

}
