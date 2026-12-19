package io.github.gm4rtins.sentinela4j.api.autenticacao;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import io.github.gm4rtins.sentinela4j.api.TestcontainersConfiguration;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Sobe o servidor de verdade: o MockMvc não passa pelo encaminhamento para /error,
 * onde a segurança pode trocar o status do erro original.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ErrosNoServidorTests {

	@Value("${local.server.port}")
	int porta;

	@ParameterizedTest
	@ValueSource(strings = { "{\"email\":\"ana@sentinela.local\",\"senha\":\"\"}", "{json inválido" })
	void pedidoDeLoginMalFormadoRecebe400(String corpo) throws Exception {
		HttpRequest pedido = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + porta + "/auth/login"))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(corpo))
				.build();

		HttpResponse<String> resposta = HttpClient.newHttpClient().send(pedido, HttpResponse.BodyHandlers.ofString());

		assertThat(resposta.statusCode()).isEqualTo(400);
	}

}
