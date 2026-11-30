package com.uniesp.devops.precofornecedor;

import com.uniesp.devops.produto.Produto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PrecoFornecedorControllerTest {

    @Mock
    private PrecoFornecedorService service;

    @InjectMocks
    private PrecoFornecedorController controller;

    private PrecoFornecedor criarPreco(Long id, Long produtoId, Double precoUnitario) {
        Produto produto = new Produto();
        produto.setId(produtoId);

        PrecoFornecedor pf = new PrecoFornecedor();
        pf.setId(id);
        pf.setProduto(produto);
        pf.setPrecoUnitario(precoUnitario);
        return pf;
    }

    @Test
    void deveRetornarComparativoGeralOrdenadoPorMenorPreco() {
        PrecoFornecedor caro = criarPreco(1L, 1L, 90.0);
        PrecoFornecedor barato = criarPreco(2L, 2L, 50.0);
        PrecoFornecedor nulo = criarPreco(3L, 3L, null);

        Mockito.when(service.listarTodos()).thenReturn(List.of(caro, barato, nulo));

        List<PrecoFornecedor> resultado = controller.comparativoGeral();

        assertEquals(2, resultado.size());
        assertEquals(50.0, resultado.get(0).getPrecoUnitario());
        assertEquals(90.0, resultado.get(1).getPrecoUnitario());
    }

    @Test
    void deveRetornarComparativoPorProdutoOrdenado() {
        PrecoFornecedor p1Caro = criarPreco(1L, 10L, 85.0);
        PrecoFornecedor p1Barato = criarPreco(2L, 10L, 60.0);
        PrecoFornecedor outroProduto = criarPreco(3L, 20L, 10.0);

        Mockito.when(service.listarTodos()).thenReturn(List.of(p1Caro, p1Barato, outroProduto));

        ResponseEntity<List<PrecoFornecedor>> resposta = controller.comparativoPorProduto(10L);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertNotNull(resposta.getBody());
        assertEquals(2, resposta.getBody().size());
        assertEquals(60.0, resposta.getBody().get(0).getPrecoUnitario());
        assertEquals(85.0, resposta.getBody().get(1).getPrecoUnitario());
    }

    @Test
    void deveRetornar404QuandoProdutoNaoTiverPrecos() {
        PrecoFornecedor outroProduto = criarPreco(1L, 20L, 45.0);
        Mockito.when(service.listarTodos()).thenReturn(List.of(outroProduto));

        ResponseEntity<List<PrecoFornecedor>> resposta = controller.comparativoPorProduto(99L);

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
    }
}