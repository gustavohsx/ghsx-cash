package br.com.ghsx.cash.cards;

import br.com.ghsx.cash.cards.dto.CardPurchaseDto;
import br.com.ghsx.cash.cards.dto.CreateCardPurchaseRequest;
import br.com.ghsx.cash.cards.dto.CreateCreditCardRequest;
import br.com.ghsx.cash.cards.dto.CreditCardDto;
import br.com.ghsx.cash.shared.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cards")
public class CardsController {
  private final CardService cardService;

  public CardsController(CardService cardService) {
    this.cardService = cardService;
  }

  @PostMapping
  CreditCardDto create(CurrentUser currentUser, @Valid @RequestBody CreateCreditCardRequest request) {
    return cardService.create(currentUser.id(), request);
  }

  @GetMapping
  List<CreditCardDto> list(CurrentUser currentUser) {
    return cardService.list(currentUser.id());
  }

  @PostMapping("/{cardId}/purchases")
  CardPurchaseDto purchase(
      CurrentUser currentUser,
      @PathVariable UUID cardId,
      @Valid @RequestBody CreateCardPurchaseRequest request
  ) {
    return cardService.purchase(currentUser.id(), cardId, request);
  }
}
