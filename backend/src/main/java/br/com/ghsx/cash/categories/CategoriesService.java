package br.com.ghsx.cash.categories;

import br.com.ghsx.cash.categories.dto.CategoryDto;
import br.com.ghsx.cash.categories.dto.CreateCategoryRequest;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CategoriesService {
  private final CategoryRepository categories;

  public CategoriesService(CategoryRepository categories) {
    this.categories = categories;
  }

  @Transactional
  public CategoryDto create(UUID userId, CreateCategoryRequest request) {
    return toDto(categories.save(new Category(userId, request.name().trim(), request.type())));
  }

  @Transactional(readOnly = true)
  public List<CategoryDto> list(UUID userId, CategoryType type) {
    List<Category> result = type == null
        ? categories.findByUserIdOrderByName(userId)
        : categories.findByUserIdAndTypeOrderByName(userId, type);
    return result.stream().map(this::toDto).toList();
  }

  public Category getOwned(UUID userId, UUID categoryId) {
    return categories.findByIdAndUserId(categoryId, userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
  }

  private CategoryDto toDto(Category category) {
    return new CategoryDto(category.getId(), category.getName(), category.getType(), category.isActive());
  }
}
