package com.example.vault.web.action;

import com.example.vault.service.AuthService;
import com.example.vault.service.VaultException;
import com.example.vault.web.VaultAction;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.DynaActionForm;

/** Change the login password. */
public class AccountAction extends VaultAction {

    public ActionForward page(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                              HttpServletResponse response) {
        request.setAttribute("minLength", bean(request, AuthService.class).getMinLength());
        return mapping.findForward("show");
    }

    /** /accountPassword.do (POST). passwordForm is a DynaActionForm with the fields current, next, confirm. */
    public ActionForward changePassword(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                        HttpServletResponse response) {
        DynaActionForm f = (DynaActionForm) form;
        try {
            if (!text(f, "next").equals(text(f, "confirm"))) {
                throw new VaultException("The two new passwords do not match.");
            }
            bean(request, AuthService.class).changePassword(text(f, "current"), text(f, "next"));
            flashOk(request, "Password changed.");
        } catch (VaultException ex) {
            flashError(request, ex.getMessage());
        }
        return redirect("/account.do");
    }

    private static String text(DynaActionForm f, String property) {
        String value = f.getString(property);
        return value == null ? "" : value;
    }
}
