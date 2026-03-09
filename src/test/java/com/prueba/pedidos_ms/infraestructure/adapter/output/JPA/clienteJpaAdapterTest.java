package com.prueba.pedidos_ms.infraestructure.adapter.output.JPA;


import com.prueba.pedidos_ms.domain.model.cliente;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.entity.clientEntity;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.implement.clienteJpaAdapter;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.mapper.clienteMapper;
import com.prueba.pedidos_ms.infrastructure.adapter.output.JPA.repository.clienteJPARepository;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({clienteJpaAdapter.class, clienteMapper.class})
public class clienteJpaAdapterTest {


    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private clienteJPARepository jpaRepository;

    @Autowired
    private clienteMapper mapper;

    @Autowired
    private clienteJpaAdapter adapter;

    @Test
    public void findById_debeRetornarClienteCuandoExiste() {
        // Guardar entidad directamente
        clientEntity entity = new clientEntity();
        entity.setId("CLI-TEST");
        entity.setActivo(true);
        jpaRepository.save(entity);

        Optional<cliente> result = adapter.findById("CLI-TEST");

        assertTrue(result.isPresent());
        assertEquals("CLI-TEST", result.get().getId());
        assertTrue(result.get().isActivo());
    }

    @Test
    public void findById_debeRetornarEmptyCuandoNoExiste() {
        Optional<cliente> result = adapter.findById("NO-EXISTE");
        assertFalse(result.isPresent());
    }


}
