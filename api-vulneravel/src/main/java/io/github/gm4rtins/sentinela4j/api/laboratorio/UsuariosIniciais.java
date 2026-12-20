package io.github.gm4rtins.sentinela4j.api.laboratorio;

import io.github.gm4rtins.sentinela4j.api.usuario.Papel;
import io.github.gm4rtins.sentinela4j.api.usuario.Usuario;
import io.github.gm4rtins.sentinela4j.api.usuario.UsuarioRepository;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Cria os usuários fictícios e mantém a senha deles igual à configurada. */
@Component
@Order(1)
class UsuariosIniciais implements ApplicationRunner {

	private final UsuarioRepository usuarios;
	private final PasswordEncoder codificador;
	private final LaboratorioProperties laboratorio;

	UsuariosIniciais(UsuarioRepository usuarios, PasswordEncoder codificador, LaboratorioProperties laboratorio) {
		this.usuarios = usuarios;
		this.codificador = codificador;
		this.laboratorio = laboratorio;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		garantir("Ana", "ana@sentinela.local", Papel.COMUM);
		garantir("Bruno", "bruno@sentinela.local", Papel.COMUM);
		garantir("Administrador", "admin@sentinela.local", Papel.ADMIN);
	}

	private void garantir(String nome, String email, Papel papel) {
		usuarios.findByEmail(email).ifPresentOrElse(usuario -> {
			if (!codificador.matches(laboratorio.senha(), usuario.getSenhaHash())) {
				usuario.trocarSenha(codificador.encode(laboratorio.senha()));
			}
		}, () -> usuarios.save(new Usuario(nome, email, codificador.encode(laboratorio.senha()), papel)));
	}

}
