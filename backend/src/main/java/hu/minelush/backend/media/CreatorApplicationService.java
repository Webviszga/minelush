package hu.minelush.backend.media;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CreatorApplicationService {
    // ennyi jelentkezés jöhet egy IP-ről 24 óra alatt
    static final int MAX_PER_IP_PER_DAY = 3;

    private final CreatorApplicationRepository repository;
    private final String ipHashSalt;

    public CreatorApplicationService(
        CreatorApplicationRepository repository,
        @Value("${minelush.ip-hash-salt}") String ipHashSalt) {
        this.repository = repository;
        this.ipHashSalt = ipHashSalt;
    }

    @Transactional
    public CreatorApplication submit(CreatorApplicationRequest request, String ip) {
        String ipHash = hashIp(ip);
        Instant dayAgo = Instant.now().minus(Duration.ofDays(1));
        if (repository.countByIpHashAndCreatedAtAfter(ipHash, dayAgo) >= MAX_PER_IP_PER_DAY) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                "Túl sok jelentkezés innen, próbáld újra holnap.");
        }
        if (repository.existsByChannelUrlIgnoreCaseAndStatus(request.channelUrl().trim(), ApplicationStatus.PENDING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Erre a csatornára már van elbírálás alatt lévő jelentkezés.");
        }
        return repository.save(new CreatorApplication(request, ipHash));
    }

    // Az IP-t nem tároljuk, csak a sózott SHA-256 hash-ét: így meg lehet számolni
    // a jelentkezéseket IP-nként, de az IP nem olvasható vissza.
    private String hashIp(String ip) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((ipHashSalt + ":" + ip).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
