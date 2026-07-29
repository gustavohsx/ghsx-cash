package br.com.ghsx.cash.people;

import br.com.ghsx.cash.people.dto.CreatePersonRequest;
import br.com.ghsx.cash.people.dto.PersonDto;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PeopleService {
  private final PersonRepository people;

  public PeopleService(PersonRepository people) {
    this.people = people;
  }

  @Transactional
  public PersonDto create(UUID userId, CreatePersonRequest request) {
    return toDto(people.save(new Person(userId, request.name().trim(), request.relation())));
  }

  @Transactional(readOnly = true)
  public List<PersonDto> list(UUID userId) {
    return people.findByUserIdOrderByName(userId).stream().map(this::toDto).toList();
  }

  public Person getOwned(UUID userId, UUID personId) {
    return people.findByIdAndUserId(personId, userId)
        .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
            org.springframework.http.HttpStatus.NOT_FOUND, "Person not found"));
  }

  private PersonDto toDto(Person person) {
    return new PersonDto(person.getId(), person.getName(), person.getRelation(), person.isActive());
  }
}
