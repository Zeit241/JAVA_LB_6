package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ClientApiServlet extends HttpServlet {
    private ClientService clientService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init() {
        clientService = (ClientService) getServletContext().getAttribute("clientService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            writeJson(response, 200, clientService.findAll());
            return;
        }
        if (pathInfo.equals("/analyze")) {
            System.out.println("analyze start thread=" + Thread.currentThread().getName()
                    + " time=" + LocalDateTime.now());
            List<Client> clients = clientService.analyzeClients();
            System.out.println("analyze end thread=" + Thread.currentThread().getName()
                    + " time=" + LocalDateTime.now());
            writeJson(response, 200, clients);
            return;
        }

        Long id = parseId(pathInfo);
        if (id == null) {
            response.setStatus(400);
            return;
        }

        Optional<Client> client = clientService.findById(id);
        if (client.isPresent()) {
            writeJson(response, 200, client.get());
        } else {
            response.setStatus(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Client client = readClient(request, response);
        if (client == null) {
            return;
        }
        Client created = clientService.create(client);
        writeJson(response, 201, created);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = parseId(request.getPathInfo());
        if (id == null) {
            response.setStatus(400);
            return;
        }

        Client client = readClient(request, response);
        if (client == null) {
            return;
        }

        Optional<Client> updated = clientService.update(id, client);
        if (updated.isPresent()) {
            writeJson(response, 200, updated.get());
        } else {
            response.setStatus(404);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        Long id = parseId(request.getPathInfo());
        if (id == null) {
            response.setStatus(400);
            return;
        }

        if (clientService.delete(id)) {
            response.setStatus(204);
        } else {
            response.setStatus(404);
        }
    }

    private Client readClient(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Client client = mapper.readValue(request.getInputStream(), Client.class);
            if (client.getName() == null || client.getName().isBlank()
                    || client.getEmail() == null || client.getEmail().isBlank()) {
                response.setStatus(400);
                return null;
            }
            return client;
        } catch (Exception e) {
            response.setStatus(400);
            return null;
        }
    }

    private Long parseId(String pathInfo) {
        if (pathInfo == null || pathInfo.equals("/")) {
            return null;
        }
        try {
            return Long.parseLong(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void writeJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        mapper.writeValue(response.getWriter(), body);
    }
}
