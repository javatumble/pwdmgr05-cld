package com.example.vault.web.form;

import javax.servlet.http.HttpServletRequest;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;

/** The fields of the login page. Struts fills it from the request and calls validate() before the Action. */
public class LoginForm extends ActionForm {
    private static final long serialVersionUID = 1L;

    private String username = "";
    private String password = "";

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    /** Struts reuses nothing between requests for request-scope forms, but reset() is the place to clear fields. */
    @Override
    public void reset(ActionMapping mapping, HttpServletRequest request) {
        username = "";
        password = "";
    }

    /** An empty ActionErrors means "all fine". Otherwise Struts shows the input page again (see struts-config.xml). */
    @Override
    public ActionErrors validate(ActionMapping mapping, HttpServletRequest request) {
        ActionErrors errors = new ActionErrors();
        if (username == null || username.trim().isEmpty()) {
            errors.add("username", new ActionMessage("Enter your username.", false));
        }
        if (password == null || password.isEmpty()) {
            errors.add("password", new ActionMessage("Enter your password.", false));
        }
        return errors;
    }
}
