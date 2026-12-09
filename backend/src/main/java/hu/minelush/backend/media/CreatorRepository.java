package hu.minelush.backend.media;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CreatorRepository extends JpaRepository<Creator, Long> {
    // nyilvános lista: csak a látható tartalomgyártók
    List<Creator> findByVisibleTrueOrderBySortOrderAscIdAsc();

    List<Creator> findByVisibleTrueAndTierOrderBySortOrderAscIdAsc(CreatorTier tier);

    Optional<Creator> findByHandleIgnoreCaseAndVisibleTrue(String handle);

    // admin lista: mindenki, a rejtettek is
    List<Creator> findAllByOrderBySortOrderAscIdAsc();

    boolean existsByHandleIgnoreCase(String handle);

    boolean existsByHandleIgnoreCaseAndIdNot(String handle, Long id);
}
