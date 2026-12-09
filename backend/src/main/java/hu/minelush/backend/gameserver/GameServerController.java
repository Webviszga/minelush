package hu.minelush.backend.gameserver;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/servers")
public class GameServerController {
    private final GameServerRepository repository;
    private final ServerStatusService statusService;

    public GameServerController(GameServerRepository repository, ServerStatusService statusService) {
        this.repository = repository;
        this.statusService = statusService;
    }

    @GetMapping
    public List<GameServerResponse> listServers() {
        return repository.findAllByOrderByIdAsc().stream()
            .map(server -> GameServerResponse.from(server, statusService.statusOf(server)))
            .toList();
    }
}


