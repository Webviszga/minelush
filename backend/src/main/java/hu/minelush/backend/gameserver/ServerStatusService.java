package hu.minelush.backend.gameserver;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

// 30 másodpercentént lepingeli a szervereket és az eredményt memóriában tartja
@Service
public class ServerStatusService {
    private final GameServerRepository repository;
    private final MinecraftPinger pinger;
    private final Map<Long, ServerStatus> statuses = new ConcurrentHashMap<>();

    public ServerStatusService(GameServerRepository repository, MinecraftPinger pinger) {
        this.repository = repository;
        this.pinger = pinger;
    }

    @Scheduled(fixedDelay = 30, timeUnit = TimeUnit.SECONDS)
    public void refresh() {
        for (GameServer server : repository.findAllByOrderByIdAsc()) {
            statuses.put(server.getId(), pinger.ping(server.getHost(), server.getPort()));
        }
    }

    public ServerStatus statusOf(GameServer server) {
        return statuses.getOrDefault(server.getId(), ServerStatus.OFFLINE);
    }
}


