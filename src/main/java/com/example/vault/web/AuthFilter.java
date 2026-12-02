package com.example.vault.web;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Runs before every *.do request except the four public ones: no session user means go to the login page. */
public class AuthFilter implements Filter {
    private static final Set<String> PUBLIC = new HashSet<>(
            Arrays.asList("/loginForm.do", "/login.do", "/setupForm.do", "/setup.do"));

    @Override
    public void init(FilterConfig filterConfig) { }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute(SessionKeys.USER) != null;
        if (loggedIn || PUBLIC.contains(request.getServletPath())) {
            chain.doFilter(req, res);   // carry on to Struts
        } else {
            response.sendRedirect(request.getContextPath() + "/loginForm.do");  // stop here: no Action is called
        }
    }

    @Override
    public void destroy() { }
}
