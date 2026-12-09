package hu.minelush.backend.gameserver;

public record GameServerResponse(
    Long id,
    String name,
    String description,
    String versionLabel,
    String imageUrl,
    boolean online,
    int players
    ) {
    static GameServerResponse from(GameServer server, ServerStatus status) {
        return new GameServerResponse(
            server.getId(),
            server.getName(),
            server.getDescription(),
            server.getVersionLabel(),
            server.getImageUrl(),
            status.online(),
            status.players()
        );
    }
}