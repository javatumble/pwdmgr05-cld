package com.example.vault.web.action;

import com.example.vault.model.Entry;
import com.example.vault.service.VaultService;
import com.example.vault.web.VaultAction;
import com.example.vault.web.form.EntryForm;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

/** List/search, view, add, edit and delete entries. */
public class EntryAction extends VaultAction {

    /** /entries.do?q=bank&category=3   (category=0 means uncategorized) */
    public ActionForward list(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                              HttpServletResponse response) {
        String q = request.getParameter("q");
        Integer category = intParam(request, "category");
        request.setAttribute("entries", bean(request, VaultService.class).searchEntries(q, category));
        request.setAttribute("q", q == null ? "" : q);
        request.setAttribute("selectedCategory", category);
        return mapping.findForward("show");
    }

    /** /entryView.do?id=5 */
    public ActionForward view(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                              HttpServletResponse response) {
        request.setAttribute("entry", bean(request, VaultService.class).getEntry(requiredId(request, "id")));
        return mapping.findForward("show");
    }

    /** /entryNew.do?category=3: an empty form, with the current category pre-selected. */
    public ActionForward newForm(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                 HttpServletResponse response) {
        EntryForm f = (EntryForm) form;
        Integer category = intParam(request, "category");
        f.setCategoryId(category != null && category > 0 ? String.valueOf(category) : "");
        showForm(request, "Add entry");
        return mapping.findForward("show");
    }

    /** /entryEdit.do?id=5: the same form, filled from the database. */
    public ActionForward editForm(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                  HttpServletResponse response) {
        EntryForm f = (EntryForm) form;
        f.load(bean(request, VaultService.class).getEntry(requiredId(request, "id")));
        showForm(request, "Edit entry");
        return mapping.findForward("show");
    }

    /**
     * /entrySave.do (POST): adds or updates. We call validate() ourselves instead of letting Struts do it, because
     * when the form has errors we must also reload the category list before showing the page again.
     */
    public ActionForward save(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                              HttpServletResponse response) {
        EntryForm f = (EntryForm) form;
        VaultService vault = bean(request, VaultService.class);
        ActionErrors errors = f.validate(mapping, request);
        if (!errors.isEmpty()) {
            saveErrors(request, errors);
            showForm(request, f.isEditing() ? "Edit entry" : "Add entry");
            return mapping.findForward("show");
        }
        Entry entry = f.toEntry();
        if (f.isEditing()) {
            vault.updateEntry(entry);
            flashOk(request, "Entry updated.");
            return redirect("/entryView.do?id=" + entry.getId());
        }
        vault.addEntry(entry);
        flashOk(request, "Entry saved.");
        return redirect("/entries.do");
    }

    /** /entryDelete.do?id=5 (POST) */
    public ActionForward delete(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                HttpServletResponse response) {
        bean(request, VaultService.class).deleteEntry(requiredId(request, "id"));
        flashOk(request, "Entry deleted.");
        return redirect("/entries.do");
    }

    private void showForm(HttpServletRequest request, String title) {
        request.setAttribute("categories", bean(request, VaultService.class).listCategories());
        request.setAttribute("formTitle", title);
    }
}
