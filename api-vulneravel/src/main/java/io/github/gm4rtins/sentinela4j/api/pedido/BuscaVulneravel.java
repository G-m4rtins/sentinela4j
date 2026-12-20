package io.github.gm4rtins.sentinela4j.api.pedido;

import java.util.Optional;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * FALHA INTENCIONAL (BOLA/IDOR, CWE-639): busca só pelo ID, sem verificar se o pedido pertence ao
 * usuário do token. Qualquer usuário autenticado consulta, altera e exclui pedidos dos outros.
 */
@Component
@Profile("!corrigido")
class BuscaVulneravel implements BuscaDePedido {

	private final PedidoRepository pedidos;

	BuscaVulneravel(PedidoRepository pedidos) {
		this.pedidos = pedidos;
	}

	@Override
	public Optional<Pedido> buscar(Long id, Long usuarioId) {
		return pedidos.findById(id);
	}

}
