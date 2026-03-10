package com.example.turnbasedgame.web;

import com.example.turnbasedgame.application.GameService;
import com.example.turnbasedgame.domain.ActionType;
import com.example.turnbasedgame.domain.Character;
import com.example.turnbasedgame.web.dto.AttackResultDTO;
import com.example.turnbasedgame.web.dto.GameStatusDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Esta é a camada de Controller (ou API). Ela expõe a nossa lógica de jogo para
 * o mundo exterior via HTTP.
 *
 * @RestController: Combinação de @Controller e @ResponseBody. Marca a classe
 *                  como um controller
 *                  onde cada método retorna um objeto de domínio em vez de uma
 *                  view. O Spring converte o objeto para JSON.
 *
 *                  @RequestMapping("/api/game"): Mapeia todas as requisições
 *                  que começam com /api/game para este controller.
 */
@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameService gameService;

    /**
     * Injeção de Dependência via Construtor.
     * O Spring vê que o GameController precisa de um GameService, e como
     * GameService está marcado com @Service,
     * o Spring automaticamente "injeta" a instância do serviço aqui.
     * Esta é a forma preferida de injeção de dependência.
     *
     * @param gameService A instância do GameService gerenciada pelo Spring.
     */
    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    /**
     * Endpoint para iniciar um novo jogo.
     * 
     * @PostMapping: Mapeia requisições HTTP POST para /api/game/start.
     *               Usamos POST porque esta ação "muda o estado" do servidor
     *               (inicia um novo jogo).
     *
     * @return Uma resposta com uma mensagem de sucesso.
     */
    @PostMapping("/start")
    public ResponseEntity<String> startGame() {
        gameService.startGame();
        return ResponseEntity.ok("Novo jogo iniciado! Herói vs Goblin.");
    }

    /**
     * Endpoint para verificar o status atual do jogo.
     * 
     * @GetMapping: Mapeia requisições HTTP GET para /api/game/status.
     *              Usamos GET para obter dados sem alterar o estado.
     *
     * @return Um DTO com o status do jogo ou uma mensagem de erro se o jogo não
     *         começou.
     */
    @GetMapping("/status")
    public ResponseEntity<GameStatusDTO> getStatus() {
        Character[] characters = gameService.getGameStatus();
        if (characters == null) {
            return ResponseEntity.badRequest().body(new GameStatusDTO(0, 0, "O jogo ainda não começou."));
        }
        GameStatusDTO status = new GameStatusDTO(characters[0].getCurrentHp(), characters[1].getCurrentHp(),
                "O jogo está em andamento.");
        return ResponseEntity.ok(status);
    }

    /**
     * Endpoint para executar uma rodada de ataque.
     * 
     * @param action A ação escolhida pelo jogador (opcional, padrão é ATTACK).
     * @return Um DTO com o resultado do turno de ataque.
     */
    @PostMapping("/attack")
    public ResponseEntity<AttackResultDTO> attack(@RequestParam(defaultValue = "ATTACK") ActionType action) {
        AttackResultDTO result = gameService.attack(action);
        return ResponseEntity.ok(result);
    }
}
