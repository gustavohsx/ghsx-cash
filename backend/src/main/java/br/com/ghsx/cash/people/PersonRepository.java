package br.com.ghsx.cash.people;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, UUID> {
  List<Person> findByUserIdOrderByName(UUID userId);

  Optional<Person> findByIdAndUserId(UUID id, UUID userId);
}
