package io.github.gm4rtins.sentinela4j.api.pedido;

import java.util.Optional;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Só encontra pedidos do usuário do token. O de outro usuário recebe o mesmo 404 de um inexistente,
 * para não revelar que ele existe.
 */
@Component
@Profile("corrigido")
class BuscaCorrigida implements BuscaDePedido {

	private final PedidoRepository pedidos;

	BuscaCorrigida(PedidoRepository pedidos) {
		this.pedidos = pedidos;
	}

	@Override
	public Optional<Pedido> buscar(Long id, Long usuarioId) {
		return pedidos.findByIdAndUsuarioId(id, usuarioId);
	}

}
