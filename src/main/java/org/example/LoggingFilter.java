package org.example;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

public class LoggingFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        long start = System.currentTimeMillis();
        req.setAttribute("startTime", start);

        HttpSession session = req.getSession(true);
        Integer visits = (Integer) session.getAttribute("visitCount");
        if (visits == null) {
            visits = 0;
        }
        visits = visits + 1;
        session.setAttribute("visitCount", visits);

        AtomicInteger total = (AtomicInteger) req.getServletContext().getAttribute("requestCount");
        int totalCount = total.incrementAndGet();

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - start;
            System.out.println(req.getMethod() + " " + req.getRequestURI()
                    + " start=" + start
                    + " duration=" + duration + "ms"
                    + " session=" + visits
                    + " total=" + totalCount
                    + " thread=" + Thread.currentThread().getName());
        }
    }
}
