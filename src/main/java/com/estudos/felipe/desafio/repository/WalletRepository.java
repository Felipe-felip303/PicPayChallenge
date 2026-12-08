package com.estudos.felipe.desafio.repository;

import com.estudos.felipe.desafio.domain.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
}