package io.github.gm4rtins.sentinela4j.api.pedido;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("corrigido")
class PedidosCorrigidosTests extends PedidosTests {

	@ParameterizedTest
	@ValueSource(strings = { BRUNO, ADMIN })
	void pedidoDeOutroUsuarioRecebe404ENaoMuda(String email) throws Exception {
		executar(get("/pedidos/{id}", pedidoDaAna), email).andExpect(status().isNotFound());
		executar(alteracao(pedidoDaAna, ALTERACAO), email).andExpect(status().isNotFound());
		executar(delete("/pedidos/{id}", pedidoDaAna), email).andExpect(status().isNotFound());

		assertThat(pedidos.findById(pedidoDaAna).orElseThrow().getDescricao()).isEqualTo("Pedido de teste");
	}

}
