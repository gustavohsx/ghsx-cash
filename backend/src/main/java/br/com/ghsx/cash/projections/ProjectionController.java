package br.com.ghsx.cash.projections;

import br.com.ghsx.cash.projections.dto.CardPurchaseProjectionRequest;
import br.com.ghsx.cash.projections.dto.CardPurchaseProjectionResult;
import br.com.ghsx.cash.shared.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/projections")
public class ProjectionController {
  private final ProjectionService projectionService;

  public ProjectionController(ProjectionService projectionService) {
    this.projectionService = projectionService;
  }

  @PostMapping("/card-purchase")
  CardPurchaseProjectionResult cardPurchase(
      CurrentUser currentUser,
      @Valid @RequestBody CardPurchaseProjectionRequest request
  ) {
    return projectionService.projectCardPurchase(currentUser.id(), request);
  }
}
