package io.github.gm4rtins.sentinela4j.api.pedido;

import java.util.Optional;

/** Busca usada na consulta, alteração e exclusão por ID. É a única diferença entre as duas versões da API. */
interface BuscaDePedido {

	Optional<Pedido> buscar(Long id, Long usuarioId);

}
