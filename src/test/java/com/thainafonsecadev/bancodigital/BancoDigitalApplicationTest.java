package com.thainafonsecadev.bancodigital;

import com.thainafonsecadev.bancodigital.Service.ContaService;
import com.thainafonsecadev.bancodigital.Model.Client;
import com.thainafonsecadev.bancodigital.Model.Conta;
import com.thainafonsecadev.bancodigital.Model.StatusConta;
import com.thainafonsecadev.bancodigital.Repository.ClienteRepository;
import com.thainafonsecadev.bancodigital.Repository.ContaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:bankdigitaltest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "spring.h2.console.enabled=false"
})
class BancoDigitalApplicationTest {

    @Autowired
    private ContaService contaService;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void carregaAplicacaoERegistraServico() {
        assertNotNull(contaService);
    }

    @Test
    void criaContaUsandoRepositorioComLockagem() {
        Client cliente = new Client();
        cliente.setNomeCompleto("Cliente de teste");
        cliente.setCpfCnpj("12345678901");
        cliente.setEmail("teste@example.com");
        cliente.setDataNascimento("1990-01-01");
        cliente = clienteRepository.saveAndFlush(cliente);

        Conta conta = contaService.abrirConta(cliente.getId(), "PF");

        assertEquals(StatusConta.TEMPORARIO, conta.getStatus());
        assertEquals(BigDecimal.ZERO, conta.getSaldo());
        assertEquals(1, contaRepository.count());
    }

    @Test
    void readinessEndpointIsAvailableForLoadBalancer() throws Exception {
        mockMvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
