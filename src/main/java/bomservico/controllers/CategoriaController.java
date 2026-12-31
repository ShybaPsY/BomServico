package bomservico.controllers;

import bomservico.dto.Pedidos;
import bomservico.dto.Respostas.DadosCategoria;
import bomservico.services.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Todo mundo le, so o administrador altera (regra em SegurancaConfig). */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {
    private final CategoriaService categorias;

    public CategoriaController(CategoriaService categorias) {
        this.categorias = categorias;
    }

    @GetMapping
    public List<DadosCategoria> listar() {
        return categorias.listar().stream().map(DadosCategoria::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DadosCategoria criar(@Valid @RequestBody Pedidos.DadosCategoria pedido) {
        return DadosCategoria.de(categorias.criar(pedido.nome()));
    }

    @PutMapping("/{id}")
    public DadosCategoria alterar(@PathVariable Long id, @Valid @RequestBody Pedidos.DadosCategoria pedido) {
        return DadosCategoria.de(categorias.alterar(id, pedido.nome()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@PathVariable Long id) {
        categorias.apagar(id);
    }
}
