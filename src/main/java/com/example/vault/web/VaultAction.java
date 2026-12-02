package com.example.vault.web;

import com.example.vault.model.Category;
import com.example.vault.service.VaultService;
import java.util.Collections;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;
import org.apache.struts.action.ActionMessages;
import org.apache.struts.actions.MappingDispatchAction;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

/**
 * Base class of all our Struts Actions. It is the bridge between the two frameworks:
 * Struts creates the Action objects itself, so they cannot be injected with @Autowired.
 * Instead an Action asks Spring for the beans it needs: {@code bean(request, VaultService.class)}.
 *
 * It extends MappingDispatchAction: the "parameter" of each mapping in struts-config.xml is the NAME OF THE
 * METHOD to run, so one class can serve many addresses (/entrySave.do runs save(), /entryEdit.do runs editForm()...).
 */
public abstract class VaultAction extends MappingDispatchAction {

    /** Finds a Spring bean (service, tracker...) through the Spring context that ContextLoaderListener started. */
    protected <T> T bean(HttpServletRequest request, Class<T> type) {
        ServletContext servletContext = request.getServletContext();
        WebApplicationContext ctx = WebApplicationContextUtils.getRequiredWebApplicationContext(servletContext);
        return ctx.getBean(type);
    }

    /**
     * Runs before every method: when somebody is logged in, put the category list into the request so the
     * sidebar (a Tiles tile on every page) can show it. Then the normal dispatch runs the real method.
     */
    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {
        if (isLoggedIn(request) && !"export".equals(mapping.getParameter())) {
            request.setAttribute("sidebarCategories", bean(request, VaultService.class).listCategories());
        } else {
            request.setAttribute("sidebarCategories", Collections.<Category>emptyList());
        }
        return super.execute(mapping, form, request, response);
    }

    protected boolean isLoggedIn(HttpServletRequest request) {
        return request.getSession(false) != null && request.getSession(false).getAttribute(SessionKeys.USER) != null;
    }

    /** Redirect after a POST, so that reloading the page does not send the form again. Path is relative to the app. */
    protected ActionForward redirect(String path) {
        return new ActionForward(path, true);
    }

    // ---- one-time messages shown on the next page (Struts 1 has no "flash scope", so we use the session) ----

    protected void flashOk(HttpServletRequest request, String message) {
        request.getSession().setAttribute(SessionKeys.FLASH_OK, message);
    }

    protected void flashError(HttpServletRequest request, String message) {
        request.getSession().setAttribute(SessionKeys.FLASH_ERROR, message);
    }

    protected void flash(HttpServletRequest request, String key, Object value) {
        request.getSession().setAttribute(key, value);
    }

    // ---- errors shown next to the form fields (<html:messages property="...">) ----

    /** Saves one error that belongs to the whole page, not to a field. */
    protected void globalError(HttpServletRequest request, String text) {
        ActionErrors errors = new ActionErrors();
        errors.add(ActionMessages.GLOBAL_MESSAGE, new ActionMessage(text, false)); // false = text, not a resource key
        saveErrors(request, errors);
    }

    // ---- reading request parameters ----

    /** An optional whole-number parameter such as ?category=3. Missing or not a number gives null. */
    protected Integer intParam(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** A required id parameter. Missing or not a number means "no such thing": a 404 page. */
    protected int requiredId(HttpServletRequest request, String name) {
        Integer id = intParam(request, name);
        if (id == null) {
            throw new com.example.vault.service.NotFoundException("Not found.");
        }
        return id;
    }
}
