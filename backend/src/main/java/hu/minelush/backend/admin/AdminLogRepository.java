package hu.minelush.backend.admin;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminLogRepository extends JpaRepository<AdminLog, Long> {
    Page<AdminLog> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    Page<AdminLog> findByEntityOrderByCreatedAtDescIdDesc(String entity, Pageable pageable);
}
