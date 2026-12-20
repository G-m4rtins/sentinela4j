package io.github.gm4rtins.sentinela4j.api.pedido;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

	List<Pedido> findByUsuarioIdOrderById(Long usuarioId);

	boolean existsByUsuarioId(Long usuarioId);

}
