package com.example.vault.web.form;

import javax.servlet.http.HttpServletRequest;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;

/** The fields of the first-time "create your account" page. */
public class SetupForm extends ActionForm {
    private static final long serialVersionUID = 1L;

    private String username = "";
    private String password = "";
    private String confirm = "";

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirm() { return confirm; }
    public void setConfirm(String confirm) { this.confirm = confirm; }

    @Override
    public void reset(ActionMapping mapping, HttpServletRequest request) {
        username = "";
        password = "";
        confirm = "";
    }

    @Override
    public ActionErrors validate(ActionMapping mapping, HttpServletRequest request) {
        ActionErrors errors = new ActionErrors();
        if (username == null || username.trim().isEmpty()) {
            errors.add("username", new ActionMessage("Enter a username.", false));
        }
        if (password == null || password.isEmpty()) {
            errors.add("password", new ActionMessage("Enter a password.", false));
        } else if (!password.equals(confirm)) {
            errors.add("confirm", new ActionMessage("The two passwords do not match.", false));
        }
        return errors;
    }
}
