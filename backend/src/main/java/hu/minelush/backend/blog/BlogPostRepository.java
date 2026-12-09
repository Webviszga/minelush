package hu.minelush.backend.blog;

import java.util.List;

import org.springframework.data.repository.Repository;

public interface BlogPostRepository extends Repository<BlogPost, Long> {
    List<BlogPost> findTop3ByOrderByPublishedAtDescIdDesc();
}