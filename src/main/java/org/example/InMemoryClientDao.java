package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryClientDao implements ClientDao {
    private final Map<Long, Client> clients = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public InMemoryClientDao() {
        save(new Client(null, "Иван", "ivan@mail.ru"));
        save(new Client(null, "Анна", "anna@mail.ru"));
        save(new Client(null, "Петр", "petr@mail.ru"));
    }

    @Override
    public List<Client> findAll() {
        List<Client> list = new ArrayList<>(clients.values());
        list.sort(Comparator.comparing(Client::getId));
        return list;
    }

    @Override
    public Optional<Client> findById(Long id) {
        return Optional.ofNullable(clients.get(id));
    }

    @Override
    public Client save(Client client) {
        if (client.getId() == null) {
            client.setId(nextId.getAndIncrement());
        }
        clients.put(client.getId(), client);
        return client;
    }

    @Override
    public boolean deleteById(Long id) {
        return clients.remove(id) != null;
    }
}
