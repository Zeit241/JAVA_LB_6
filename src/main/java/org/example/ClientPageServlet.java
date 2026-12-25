package org.example;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.util.List;

public class ClientPageServlet extends HttpServlet {
    private ClientService clientService;
    private TemplateEngine templateEngine;

    @Override
    public void init() {
        clientService = (ClientService) getServletContext().getAttribute("clientService");
        templateEngine = (TemplateEngine) getServletContext().getAttribute("templateEngine");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<Client> clients = clientService.findAll();
        Context context = new Context();
        context.setVariable("clients", clients);

        String html = templateEngine.process("clients", context);
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(html);
    }
}
