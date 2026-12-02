package com.example.vault.web;

import com.example.vault.service.NotFoundException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ExceptionHandler;
import org.apache.struts.config.ExceptionConfig;

/**
 * Called by Struts when an Action throws an exception that struts-config.xml has an {@code <exception>} entry for.
 * It sets the right HTTP status and logs unexpected errors, then lets Struts show the error page.
 */
public class VaultExceptionHandler extends ExceptionHandler {
    private static final Logger LOG = Logger.getLogger(VaultExceptionHandler.class.getName());

    @Override
    public ActionForward execute(Exception ex, ExceptionConfig config, ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request, HttpServletResponse response) throws ServletException {
        if (ex instanceof NotFoundException) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } else {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            LOG.log(Level.SEVERE, "Unexpected error in " + mapping.getPath(), ex); // details only in the server log
        }
        return super.execute(ex, config, mapping, form, request, response);
    }
}
