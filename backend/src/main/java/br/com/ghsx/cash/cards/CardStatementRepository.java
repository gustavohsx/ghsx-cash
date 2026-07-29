package br.com.ghsx.cash.cards;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardStatementRepository extends JpaRepository<CardStatement, UUID> {
  Optional<CardStatement> findByCardIdAndReferenceMonth(UUID cardId, LocalDate referenceMonth);
}
