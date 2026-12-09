package hu.minelush.backend.gameserver;

// szerver ping eredménye, elérhető-e hányan vannak fent
public record ServerStatus(boolean online, int players) {
    static final ServerStatus OFFLINE = new ServerStatus(false, 0);
}


