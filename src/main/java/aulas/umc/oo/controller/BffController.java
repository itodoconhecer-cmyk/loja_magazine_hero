package aulas.umc.oo.controller;

import aulas.umc.oo.DTO.ProdutoResponse;
import aulas.umc.oo.UseCase.ProdutoUseCase;
import java.util.List;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Browser-specific API boundary. Domain operations intentionally remain in use cases.
 * Orders are not exposed until principal-to-customer ownership is implemented.
 */
@RestController
@RequestMapping("/bff")
@ConditionalOnProperty(name = "app.bff.enabled", havingValue = "true")
public class BffController {
    private final ProdutoUseCase produtos;

    public BffController(ProdutoUseCase produtos) {
        this.produtos = produtos;
    }

    @GetMapping("/catalogo/produtos")
    public List<ProdutoResponse> catalogo() {
        return produtos.listar().stream().filter(ProdutoResponse::ativo).toList();
    }

    @GetMapping("/sessao")
    public ResponseEntity<Map<String, Object>> sessao(Authentication authentication, CsrfToken csrfToken) {
        boolean autenticado = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of(
                        "autenticado", autenticado,
                        "csrfToken", csrfToken.getToken()));
    }
}
