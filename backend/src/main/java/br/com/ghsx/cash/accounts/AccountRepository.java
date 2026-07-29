package br.com.ghsx.cash.accounts;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, UUID> {
  List<Account> findByUserIdOrderByName(UUID userId);

  List<Account> findByUserIdAndPersonIdOrderByName(UUID userId, UUID personId);

  Optional<Account> findByIdAndUserId(UUID id, UUID userId);
}
