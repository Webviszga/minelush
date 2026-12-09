package hu.minelush.backend.media;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreatorApplicationRepository extends JpaRepository<CreatorApplication, Long> {
    // spam limit: hány jelentkezés jött erről az IP-ről egy időpont óta
    long countByIpHashAndCreatedAtAfter(String ipHash, Instant since);

    // ugyanarra a csatornára ne legyen két függő jelentkezés
    boolean existsByChannelUrlIgnoreCaseAndStatus(String channelUrl, ApplicationStatus status);

    Page<CreatorApplication> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<CreatorApplication> findByStatusOrderByCreatedAtDesc(ApplicationStatus status, Pageable pageable);
}
