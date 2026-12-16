package io.github.gm4rtins.sentinela4j.api.autenticacao;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import com.jayway.jsonpath.JsonPath;

import io.github.gm4rtins.sentinela4j.api.TestcontainersConfiguration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class AutenticacaoTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	JwtEncoder jwt;

	@Value("${laboratorio.senha}")
	String senha;

	@ParameterizedTest
	@CsvSource({ "ana@sentinela.local,Ana,COMUM", "bruno@sentinela.local,Bruno,COMUM",
			"admin@sentinela.local,Administrador,ADMIN" })
	void usuarioEntraEUsaOToken(String email, String nome, String papel) throws Exception {
		var corpo = login(email, senha)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token", not(emptyString())))
				.andExpect(jsonPath("$.tipo").value("Bearer"))
				.andReturn().getResponse().getContentAsString();

		consultarEu(JsonPath.read(corpo, "$.token"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value(nome))
				.andExpect(jsonPath("$.papel").value(papel));
	}

	@ParameterizedTest
	@CsvSource({ "ana@sentinela.local", "ninguem@sentinela.local" })
	void recusaCredenciaisInvalidasComAMesmaMensagem(String email) throws Exception {
		login(email, "senha-errada")
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.detail").value("E-mail ou senha inválidos"));
	}

	@Test
	void recusaLoginSemSenha() throws Exception {
		login("ana@sentinela.local", "").andExpect(status().isBadRequest());
	}

	@Test
	void exigeToken() throws Exception {
		mvc.perform(get("/auth/eu")).andExpect(status().isUnauthorized());
	}

	@Test
	void recusaTokenAdulterado() throws Exception {
		var partes = token(Instant.now().plusSeconds(600)).split("\\.");
		var assinatura = (partes[2].charAt(0) == 'A' ? 'B' : 'A') + partes[2].substring(1);
		consultarEu(partes[0] + "." + partes[1] + "." + assinatura).andExpect(status().isUnauthorized());
	}

	@Test
	void recusaTokenExpirado() throws Exception {
		consultarEu(token(Instant.now().plusSeconds(600))).andExpect(status().isOk());
		consultarEu(token(Instant.now().minusSeconds(600))).andExpect(status().isUnauthorized());
	}

	private ResultActions login(String email, String senhaInformada) throws Exception {
		return mvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email": "%s", "senha": "%s"}
						""".formatted(email, senhaInformada)));
	}

	private ResultActions consultarEu(String token) throws Exception {
		return mvc.perform(get("/auth/eu").header("Authorization", "Bearer " + token));
	}

	private String token(Instant expiraEm) {
		var dados = JwtClaimsSet.builder()
				.subject("1")
				.issuedAt(expiraEm.minusSeconds(3600))
				.expiresAt(expiraEm)
				.claim("nome", "Ana")
				.claim("papel", "COMUM")
				.build();
		return jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), dados))
				.getTokenValue();
	}

}
