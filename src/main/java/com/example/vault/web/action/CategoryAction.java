package com.example.vault.web.action;

import com.example.vault.service.VaultException;
import com.example.vault.service.VaultService;
import com.example.vault.web.VaultAction;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.DynaActionForm;

/** Manage categories. A VaultException (duplicate name...) becomes a message on the page that is shown next. */
public class CategoryAction extends VaultAction {

    public ActionForward list(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                              HttpServletResponse response) {
        request.setAttribute("categories", bean(request, VaultService.class).listCategories());
        return mapping.findForward("show");
    }

    /** /categoryAdd.do (POST). categoryForm is a DynaActionForm: its fields are declared in struts-config.xml. */
    public ActionForward add(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                             HttpServletResponse response) {
        try {
            bean(request, VaultService.class).addCategory(text(form, "name"));
            flashOk(request, "Category added.");
        } catch (VaultException ex) {
            flashError(request, ex.getMessage());
        }
        return redirect("/categories.do");
    }

    /** /categoryRename.do?id=3 (POST), with the new name in the form field "name". */
    public ActionForward rename(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                HttpServletResponse response) {
        try {
            bean(request, VaultService.class).renameCategory(requiredId(request, "id"), text(form, "name"));
            flashOk(request, "Category renamed.");
        } catch (VaultException ex) {
            flashError(request, ex.getMessage());
        }
        return redirect("/categories.do");
    }

    /** /categoryDelete.do?id=3 (POST) */
    public ActionForward delete(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                HttpServletResponse response) {
        bean(request, VaultService.class).deleteCategory(requiredId(request, "id"));
        flashOk(request, "Category deleted. Its entries are now uncategorized.");
        return redirect("/categories.do");
    }

    private static String text(ActionForm form, String property) {
        String value = ((DynaActionForm) form).getString(property);
        return value == null ? "" : value;
    }
}
