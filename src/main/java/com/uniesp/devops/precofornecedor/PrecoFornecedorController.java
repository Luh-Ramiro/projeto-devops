package com.uniesp.devops.precofornecedor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/precos")
public class PrecoFornecedorController {

    @Autowired
    private PrecoFornecedorService service;

    @GetMapping
    public List<PrecoFornecedor> listar() {
        return service.listarTodos();
    }

    @PostMapping
    public PrecoFornecedor criar(@RequestBody PrecoFornecedor precoFornecedor) {
        return service.guardar(precoFornecedor);
    }

    @GetMapping("/comparativo")
    public List<PrecoFornecedor> comparativoGeral() {
        return service.listarTodos().stream()
                .filter(p -> p.getPrecoUnitario() != null)
                .sorted(Comparator.comparing(PrecoFornecedor::getPrecoUnitario))
                .toList();
    }

    @GetMapping("/comparativo/{produtoId}")
    public ResponseEntity<List<PrecoFornecedor>> comparativoPorProduto(@PathVariable Long produtoId) {
        List<PrecoFornecedor> precosDoProduto = service.listarTodos().stream()
                .filter(p -> p.getProduto() != null
                        && produtoId.equals(p.getProduto().getId())
                        && p.getPrecoUnitario() != null)
                .sorted(Comparator.comparing(PrecoFornecedor::getPrecoUnitario))
                .toList();

        if (precosDoProduto.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(precosDoProduto);
    }
}