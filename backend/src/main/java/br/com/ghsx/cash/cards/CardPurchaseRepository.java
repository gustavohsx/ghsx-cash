package br.com.ghsx.cash.cards;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardPurchaseRepository extends JpaRepository<CardPurchase, UUID> {
}
