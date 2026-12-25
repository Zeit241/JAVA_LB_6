package org.example;

import jakarta.servlet.DispatcherType;
import org.eclipse.jetty.ee11.servlet.ServletContextHandler;
import org.eclipse.jetty.ee11.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.EnumSet;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws Exception {
        ClientDao clientDao = new InMemoryClientDao();
        ClientService clientService = new ClientServiceImpl(clientDao);

        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");

        TemplateEngine templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);

        Server server = new Server(8080);
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");

        context.setAttribute("clientService", clientService);
        context.setAttribute("templateEngine", templateEngine);
        context.setAttribute("requestCount", new AtomicInteger(0));

        context.addFilter(LoggingFilter.class, "/*", EnumSet.of(DispatcherType.REQUEST));
        context.addServlet(ClientPageServlet.class, "/clients");

        ServletHolder apiHolder = new ServletHolder(ClientApiServlet.class);
        context.addServlet(apiHolder, "/api/clients");
        context.addServlet(apiHolder, "/api/clients/*");

        server.setHandler(context);
        server.start();
        System.out.println("Server started: http://localhost:8080/clients");
        server.join();
    }
}
