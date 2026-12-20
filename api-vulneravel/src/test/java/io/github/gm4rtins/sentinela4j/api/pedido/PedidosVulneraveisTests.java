package io.github.gm4rtins.sentinela4j.api.pedido;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PedidosVulneraveisTests extends PedidosTests {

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

}
