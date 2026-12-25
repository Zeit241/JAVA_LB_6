package org.example;

import java.util.List;
import java.util.Optional;

public class ClientServiceImpl implements ClientService {
    private final ClientDao clientDao;

    public ClientServiceImpl(ClientDao clientDao) {
        this.clientDao = clientDao;
    }

    @Override
    public List<Client> findAll() {
        return clientDao.findAll();
    }

    @Override
    public Optional<Client> findById(Long id) {
        return clientDao.findById(id);
    }

    @Override
    public Client create(Client client) {
        client.setId(null);
        return clientDao.save(client);
    }

    @Override
    public Optional<Client> update(Long id, Client client) {
        Optional<Client> existing = clientDao.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        Client found = existing.get();
        found.setName(client.getName());
        found.setEmail(client.getEmail());
        return Optional.of(clientDao.save(found));
    }

    @Override
    public boolean delete(Long id) {
        return clientDao.deleteById(id);
    }

    @Override
    public List<Client> analyzeClients() {
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return clientDao.findAll();
    }
}
