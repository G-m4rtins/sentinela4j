package io.github.gm4rtins.sentinela4j.api.pedido;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/pedidos")
class PedidoController {

	record AlteracaoRequest(
			@NotBlank @Size(max = 200) String descricao,
			@NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal valor) {
	}

	record PedidoResponse(Long id, Long usuarioId, String descricao, BigDecimal valor) {

		static PedidoResponse de(Pedido pedido) {
			return new PedidoResponse(pedido.getId(), pedido.getUsuarioId(), pedido.getDescricao(),
					pedido.getValor());
		}

	}

	private final PedidoRepository pedidos;

	PedidoController(PedidoRepository pedidos) {
		this.pedidos = pedidos;
	}

	@GetMapping
	List<PedidoResponse> listar(@AuthenticationPrincipal Jwt token) {
		return pedidos.findByUsuarioIdOrderById(usuarioDo(token)).stream().map(PedidoResponse::de).toList();
	}

	@GetMapping("/{id}")
	PedidoResponse consultar(@PathVariable Long id, @AuthenticationPrincipal Jwt token) {
		return PedidoResponse.de(buscar(id, token));
	}

	@PutMapping("/{id}")
	PedidoResponse alterar(@PathVariable Long id, @Valid @RequestBody AlteracaoRequest alteracao,
			@AuthenticationPrincipal Jwt token) {
		var pedido = buscar(id, token);
		pedido.alterar(alteracao.descricao(), alteracao.valor());
		return PedidoResponse.de(pedidos.save(pedido));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void excluir(@PathVariable Long id, @AuthenticationPrincipal Jwt token) {
		pedidos.delete(buscar(id, token));
	}

	/** Pedido de outro usuário recebe o mesmo 404 de um inexistente, para não revelar que ele existe. */
	private Pedido buscar(Long id, Jwt token) {
		return pedidos.findByIdAndUsuarioId(id, usuarioDo(token))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	private static Long usuarioDo(Jwt token) {
		return Long.valueOf(token.getSubject());
	}

}
