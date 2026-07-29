package br.com.ghsx.cash.categories;

import br.com.ghsx.cash.categories.dto.CategoryDto;
import br.com.ghsx.cash.categories.dto.CreateCategoryRequest;
import br.com.ghsx.cash.shared.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/categories")
public class CategoriesController {
  private final CategoriesService categoriesService;

  public CategoriesController(CategoriesService categoriesService) {
    this.categoriesService = categoriesService;
  }

  @PostMapping
  CategoryDto create(CurrentUser currentUser, @Valid @RequestBody CreateCategoryRequest request) {
    return categoriesService.create(currentUser.id(), request);
  }

  @GetMapping
  List<CategoryDto> list(CurrentUser currentUser, @RequestParam(required = false) CategoryType type) {
    return categoriesService.list(currentUser.id(), type);
  }
}
