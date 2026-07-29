package br.com.ghsx.cash.categories;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
  List<Category> findByUserIdOrderByName(UUID userId);

  List<Category> findByUserIdAndTypeOrderByName(UUID userId, CategoryType type);
}
