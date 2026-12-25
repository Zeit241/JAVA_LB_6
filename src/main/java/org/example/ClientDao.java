package org.example;

import java.util.List;
import java.util.Optional;

public interface ClientDao {
    List<Client> findAll();

    Optional<Client> findById(Long id);

    Client save(Client client);

    boolean deleteById(Long id);
}
