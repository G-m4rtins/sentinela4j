package io.github.gm4rtins.sentinela4j.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetAddress;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ApiVulneravelApplicationTests {

	@Value("${server.address}")
	InetAddress endereco;

	@Test
	void contextLoads() {
	}

	@Test
	void soAceitaConexoesLocais() {
		assertThat(endereco.isLoopbackAddress()).isTrue();
	}

}
