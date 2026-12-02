package com.example.vault.web.action;

import com.example.vault.service.AuthService;
import com.example.vault.service.LoginAttemptTracker;
import com.example.vault.service.VaultException;
import com.example.vault.web.SessionKeys;
import com.example.vault.web.VaultAction;
import com.example.vault.web.form.LoginForm;
import com.example.vault.web.form.SetupForm;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

/**
 * First-time setup, login and logout. struts-config.xml maps five addresses to this one class, and the
 * "parameter" of each mapping names the method to run.
 */
public class AuthAction extends VaultAction {

    /** /loginForm.do: show the login page. */
    public ActionForward loginForm(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                   HttpServletResponse response) {
        if (!bean(request, AuthService.class).isSetUp()) {
            return redirect("/setupForm.do");
        }
        if (isLoggedIn(request)) {
            return redirect("/entries.do");
        }
        return mapping.findForward("show");
    }

    /** /login.do: check the password. Struts has already called LoginForm.validate(). */
    public ActionForward login(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                               HttpServletResponse response) {
        AuthService auth = bean(request, AuthService.class);
        LoginAttemptTracker attempts = bean(request, LoginAttemptTracker.class);
        if (!auth.isSetUp()) {
            return redirect("/setupForm.do");
        }
        LoginForm f = (LoginForm) form;
        String client = request.getRemoteAddr();
        if (attempts.isLocked(client)) {
            globalError(request, "Too many attempts. Try again in " + attempts.minutesLeft(client) + " minute(s).");
            return mapping.findForward("show");
        }
        if (!auth.authenticate(f.getUsername(), f.getPassword())) {
            attempts.recordFailure(client);
            globalError(request, "Wrong username or password.");
            f.setPassword("");
            return mapping.findForward("show");
        }
        attempts.reset(client);
        request.changeSessionId(); // new session id after login blocks "session fixation"
        request.getSession().setAttribute(SessionKeys.USER, f.getUsername().trim());
        return redirect("/entries.do");
    }

    /** /setupForm.do: show the "create your account" page (only while there is no account). */
    public ActionForward setupForm(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                   HttpServletResponse response) {
        if (bean(request, AuthService.class).isSetUp()) {
            return redirect("/loginForm.do");
        }
        return mapping.findForward("show");
    }

    /** /setup.do: create the one account and log it in. */
    public ActionForward setup(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                               HttpServletResponse response) {
        AuthService auth = bean(request, AuthService.class);
        if (auth.isSetUp()) {
            return redirect("/loginForm.do");
        }
        SetupForm f = (SetupForm) form;
        try {
            auth.setUp(f.getUsername(), f.getPassword());   // may throw VaultException: password too short...
        } catch (VaultException ex) {
            globalError(request, ex.getMessage());
            return mapping.findForward("show");
        }
        request.changeSessionId();
        request.getSession().setAttribute(SessionKeys.USER, f.getUsername().trim());
        return redirect("/entries.do");
    }

    /** /logout.do (POST): forget the session. */
    public ActionForward logout(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                HttpServletResponse response) {
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }
        return redirect("/loginForm.do");
    }
}
