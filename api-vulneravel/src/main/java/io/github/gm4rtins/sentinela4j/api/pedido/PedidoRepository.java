package io.github.gm4rtins.sentinela4j.api.pedido;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

	List<Pedido> findByUsuarioIdOrderById(Long usuarioId);

	Optional<Pedido> findByIdAndUsuarioId(Long id, Long usuarioId);

	boolean existsByUsuarioId(Long usuarioId);

}
