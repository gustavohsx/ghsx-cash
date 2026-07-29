package br.com.ghsx.cash.people;

import br.com.ghsx.cash.people.dto.CreatePersonRequest;
import br.com.ghsx.cash.people.dto.PersonDto;
import br.com.ghsx.cash.shared.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/people")
public class PeopleController {
  private final PeopleService peopleService;

  public PeopleController(PeopleService peopleService) {
    this.peopleService = peopleService;
  }

  @PostMapping
  PersonDto create(CurrentUser currentUser, @Valid @RequestBody CreatePersonRequest request) {
    return peopleService.create(currentUser.id(), request);
  }

  @GetMapping
  List<PersonDto> list(CurrentUser currentUser) {
    return peopleService.list(currentUser.id());
  }
}
