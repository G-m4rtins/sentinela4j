package io.github.gm4rtins.sentinela4j.api.laboratorio;

import java.math.BigDecimal;

import io.github.gm4rtins.sentinela4j.api.pedido.Pedido;
import io.github.gm4rtins.sentinela4j.api.pedido.PedidoRepository;
import io.github.gm4rtins.sentinela4j.api.usuario.UsuarioRepository;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Dá pedidos fictícios a cada usuário comum que estiver sem nenhum. */
@Component
@Order(2) // Depois de UsuariosIniciais, que cria os donos.
class PedidosIniciais implements ApplicationRunner {

	private final UsuarioRepository usuarios;
	private final PedidoRepository pedidos;

	PedidosIniciais(UsuarioRepository usuarios, PedidoRepository pedidos) {
		this.usuarios = usuarios;
		this.pedidos = pedidos;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		garantir("ana@sentinela.local", "Teclado mecânico", "349.90", "Cadeira de escritório", "899.00");
		garantir("bruno@sentinela.local", "Monitor 27 polegadas", "1299.00", "Fone de ouvido", "199.90");
	}

	private void garantir(String email, String descricao1, String valor1, String descricao2, String valor2) {
		var donoId = usuarios.findByEmail(email).orElseThrow().getId();
		if (!pedidos.existsByUsuarioId(donoId)) {
			pedidos.save(new Pedido(donoId, descricao1, new BigDecimal(valor1)));
			pedidos.save(new Pedido(donoId, descricao2, new BigDecimal(valor2)));
		}
	}

}
