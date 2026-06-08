package com.gamestore.cliente.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.gamestore.cliente.dto.ProdutoDTO;
import com.gamestore.cliente.model.Cliente;
import com.gamestore.cliente.repository.ClienteRepository;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository repository;

    @Autowired
    private RestTemplate restTemplate;

    private final String PRODUTO_SERVICE_URL = "http://localhost:8082/produtos";

    public Cliente cadastrar(Cliente cliente) {
        // Verifica se email já existe
        if (repository.findByEmail(cliente.getEmail()).isPresent()) {
            throw new RuntimeException("Email já cadastrado");
        }
        return repository.save(cliente);
    }

    public Optional<Cliente> login(String email, String senha) {
        return repository.findByEmailAndSenha(email, senha);
    }

    public Cliente atualizar(Long id, Cliente dadosAtualizados) {
        Cliente existente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
        existente.setNome(dadosAtualizados.getNome());
        existente.setEndereco(dadosAtualizados.getEndereco());
        return repository.save(existente);
    }

    public Optional<Cliente> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public List<ProdutoDTO> listarProdutosDisponiveis() {
        try {
            ProdutoDTO[] produtos = restTemplate.getForObject(PRODUTO_SERVICE_URL, ProdutoDTO[].class);
            return Arrays.asList(produtos);
        } catch (Exception e) {
            throw new RuntimeException("Serviço de produtos indisponível: " + e.getMessage());
        }
    }

    public ProdutoDTO buscarProduto(Long produtoId) {
        String url = PRODUTO_SERVICE_URL + "/" + produtoId;
        try {
            return restTemplate.getForObject(url, ProdutoDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Produto não encontrado ou serviço indisponível");
        }
    }
}
