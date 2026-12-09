package hu.minelush.backend.media;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MediaVideoRepository extends JpaRepository<MediaVideo, Long> {

    // nyilvános lista: nem rejtett videók, rejtett tartalomgyártó videói sem jelennek meg
    @Query(value = """
        select v from MediaVideo v left join fetch v.creator c
        where v.hidden = false
          and (c is null or c.visible = true)
          and (cast(:handle as String) is null or lower(c.handle) = lower(cast(:handle as String)))
          and (:featuredOnly = false or v.featured = true)
        order by v.publishedAt desc nulls last, v.id desc
        """,
        countQuery = """
        select count(v) from MediaVideo v left join v.creator c
        where v.hidden = false
          and (c is null or c.visible = true)
          and (cast(:handle as String) is null or lower(c.handle) = lower(cast(:handle as String)))
          and (:featuredOnly = false or v.featured = true)
        """)
    Page<MediaVideo> findPublic(String handle, boolean featuredOnly, Pageable pageable);

    // admin lista: minden videó, opcionálisan egy tartalomgyártóé
    @Query(value = """
        select v from MediaVideo v left join fetch v.creator c
        where (cast(:creatorId as Long) is null or c.id = cast(:creatorId as Long))
        order by v.createdAt desc, v.id desc
        """,
        countQuery = """
        select count(v) from MediaVideo v left join v.creator c
        where (cast(:creatorId as Long) is null or c.id = cast(:creatorId as Long))
        """)
    Page<MediaVideo> findForAdmin(Long creatorId, Pageable pageable);

    boolean existsByPlatformAndExternalId(Platform platform, String externalId);

    boolean existsByPlatformAndExternalIdAndIdNot(Platform platform, String externalId, Long id);
}
