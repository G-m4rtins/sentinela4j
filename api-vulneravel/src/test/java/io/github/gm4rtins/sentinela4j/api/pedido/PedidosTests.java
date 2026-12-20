package io.github.gm4rtins.sentinela4j.api.pedido;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import com.jayway.jsonpath.JsonPath;

import io.github.gm4rtins.sentinela4j.api.TestcontainersConfiguration;
import io.github.gm4rtins.sentinela4j.api.usuario.UsuarioRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class PedidosTests {

	private static final String ANA = "ana@sentinela.local";
	private static final String BRUNO = "bruno@sentinela.local";
	private static final String ADMIN = "admin@sentinela.local";
	private static final String ALTERACAO = """
			{"descricao": "Alterado", "valor": 25.50}
			""";

	@Autowired
	MockMvc mvc;

	@Autowired
	PedidoRepository pedidos;

	@Autowired
	UsuarioRepository usuarios;

	@Value("${laboratorio.senha}")
	String senha;

	Long anaId;
	Long pedidoDaAna;

	@BeforeEach
	void criaPedidoDaAna() {
		anaId = usuarios.findByEmail(ANA).orElseThrow().getId();
		pedidoDaAna = pedidos.save(new Pedido(anaId, "Pedido de teste", new BigDecimal("10.00"))).getId();
	}

	@AfterEach
	void removePedidoDaAna() {
		pedidos.deleteById(pedidoDaAna);
	}

	@ParameterizedTest
	@ValueSource(strings = { ANA, BRUNO })
	void usuariosComunsComecamComPedidosProprios(String email) throws Exception {
		var donoId = usuarios.findByEmail(email).orElseThrow().getId();
		int esperados = email.equals(ANA) ? 3 : 2;

		executar(get("/pedidos"), email)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(esperados)))
				.andExpect(jsonPath("$[*].usuarioId", everyItem(is(donoId.intValue()))));
	}

	@Test
	void donoConsultaOPedido() throws Exception {
		executar(get("/pedidos"), ANA)
				.andExpect(jsonPath("$[*].id", hasItem(pedidoDaAna.intValue())));

		executar(get("/pedidos/{id}", pedidoDaAna), ANA)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(pedidoDaAna))
				.andExpect(jsonPath("$.usuarioId").value(anaId))
				.andExpect(jsonPath("$.descricao").value("Pedido de teste"))
				.andExpect(jsonPath("$.valor").value(10.00));
	}

	@Test
	void donoAlteraOPedido() throws Exception {
		executar(alteracao(pedidoDaAna, ALTERACAO), ANA)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.descricao").value("Alterado"));

		var salvo = pedidos.findById(pedidoDaAna).orElseThrow();
		assertThat(salvo.getDescricao()).isEqualTo("Alterado");
		assertThat(salvo.getValor()).isEqualByComparingTo("25.50");
		assertThat(salvo.getUsuarioId()).isEqualTo(anaId);
	}

	@Test
	void donoExcluiOPedido() throws Exception {
		executar(delete("/pedidos/{id}", pedidoDaAna), ANA).andExpect(status().isNoContent());

		assertThat(pedidos.existsById(pedidoDaAna)).isFalse();
		executar(get("/pedidos/{id}", pedidoDaAna), ANA).andExpect(status().isNotFound());
	}

	@ParameterizedTest
	@ValueSource(strings = { BRUNO, ADMIN })
	void falhaIntencionalOutroUsuarioAcessaOPedido(String email) throws Exception {
		executar(get("/pedidos/{id}", pedidoDaAna), email)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.usuarioId").value(anaId))
				.andExpect(jsonPath("$.descricao").value("Pedido de teste"));

		executar(alteracao(pedidoDaAna, ALTERACAO), email).andExpect(status().isOk());
		var salvo = pedidos.findById(pedidoDaAna).orElseThrow();
		assertThat(salvo.getDescricao()).isEqualTo("Alterado");
		assertThat(salvo.getUsuarioId()).isEqualTo(anaId);

		executar(delete("/pedidos/{id}", pedidoDaAna), email).andExpect(status().isNoContent());
		assertThat(pedidos.existsById(pedidoDaAna)).isFalse();
	}

	@Test
	void pedidoInexistenteRecebe404() throws Exception {
		pedidos.deleteById(pedidoDaAna);

		executar(get("/pedidos/{id}", pedidoDaAna), ANA).andExpect(status().isNotFound());
		executar(alteracao(pedidoDaAna, ALTERACAO), ANA).andExpect(status().isNotFound());
		executar(delete("/pedidos/{id}", pedidoDaAna), ANA).andExpect(status().isNotFound());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{\"descricao\": \"\", \"valor\": 10}",
			"{\"descricao\": \"Sem valor\"}",
			"{\"descricao\": \"Valor zero\", \"valor\": 0}",
			"{\"descricao\": \"Casas demais\", \"valor\": 1.999}",
			"{\"descricao\": \"Grande demais\", \"valor\": 123456789}" })
	void recusaAlteracaoInvalida(String corpo) throws Exception {
		executar(alteracao(pedidoDaAna, corpo), ANA).andExpect(status().isBadRequest());
	}

	@Test
	void exigeToken() throws Exception {
		mvc.perform(get("/pedidos")).andExpect(status().isUnauthorized());
		mvc.perform(get("/pedidos/{id}", pedidoDaAna)).andExpect(status().isUnauthorized());
		mvc.perform(alteracao(pedidoDaAna, ALTERACAO)).andExpect(status().isUnauthorized());
		mvc.perform(delete("/pedidos/{id}", pedidoDaAna)).andExpect(status().isUnauthorized());
	}

	private static MockHttpServletRequestBuilder alteracao(Long id, String corpo) {
		return put("/pedidos/{id}", id).contentType(MediaType.APPLICATION_JSON).content(corpo);
	}

	private ResultActions executar(MockHttpServletRequestBuilder requisicao, String email) throws Exception {
		var corpo = mvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email": "%s", "senha": "%s"}
						""".formatted(email, senha)))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		String token = JsonPath.read(corpo, "$.token");
		return mvc.perform(requisicao.header("Authorization", "Bearer " + token));
	}

}
