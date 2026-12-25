package org.example;

import java.util.List;
import java.util.Optional;

public interface ClientService {
    List<Client> findAll();

    Optional<Client> findById(Long id);

    Client create(Client client);

    Optional<Client> update(Long id, Client client);

    boolean delete(Long id);

    List<Client> analyzeClients();
}
