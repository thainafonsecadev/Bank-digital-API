package com.thainafonsecadev.bancodigital.Service;

import com.thainafonsecadev.bancodigital.Model.Endereco;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ViaCepService {

    private final RestTemplate restTemplate;

    public ViaCepService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Endereco buscarEnderecoPorCep(String cep) {
        String cepNormalizado = cep == null ? "" : cep.replaceAll("\\D", "");
        if (!cepNormalizado.matches("\\d{8}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CEP inválido ou não encontrado");
        }

        try {
            String url = "https://viacep.com.br/ws/" + cepNormalizado + "/json/";
            Endereco endereco = restTemplate.getForObject(url, Endereco.class);

            if (endereco == null || endereco.getCep() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CEP inválido ou não encontrado");
            }

            return endereco;
        } catch (ResponseStatusException e) {
            throw e;
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Erro ao consultar o serviço ViaCEP");
        }
    }
}
