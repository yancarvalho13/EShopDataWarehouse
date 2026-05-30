package com.eshop.eshopdatawarehouse.repository;

import com.eshop.eshopdatawarehouse.domain.Cliente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Transactional
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Test
    void findByEmail_emailCadastrado_retornaCliente() {
        clienteRepository.save(new Cliente("Ana Silva", "ana@email.com", LocalDate.of(2024, 1, 10)));

        Optional<Cliente> resultado = clienteRepository.findByEmail("ana@email.com");

        assertTrue(resultado.isPresent());
        assertEquals("Ana Silva", resultado.get().getNome());
    }

    @Test
    void findByEmail_emailNaoCadastrado_retornaVazio() {
        Optional<Cliente> resultado = clienteRepository.findByEmail("inexistente@email.com");

        assertTrue(resultado.isEmpty());
    }
}
