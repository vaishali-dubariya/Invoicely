package com.example.Invoicely.repository;

import com.example.Invoicely.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client,Long> {
    List<Client> findByUserId(Long userId);
}
