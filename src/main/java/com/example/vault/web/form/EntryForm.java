package com.example.vault.web.form;

import com.example.vault.model.Entry;
import javax.servlet.http.HttpServletRequest;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;

/**
 * The fields of the add / edit page. A Struts form holds only Strings, exactly as the browser sent them, so a
 * typed number can be wrong without breaking anything; toEntry() converts to our real model class.
 */
public class EntryForm extends ActionForm {
    private static final long serialVersionUID = 1L;

    private String id = "";
    private String categoryId = "";
    private String title = "";
    private String url = "";
    private String username = "";
    private String password = "";
    private String notes = "";

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public void reset(ActionMapping mapping, HttpServletRequest request) {
        id = "";
        categoryId = "";
        title = "";
        url = "";
        username = "";
        password = "";
        notes = "";
    }

    /** True when this form edits an existing entry (the hidden id field is filled). */
    public boolean isEditing() {
        return id != null && !id.trim().isEmpty();
    }

    @Override
    public ActionErrors validate(ActionMapping mapping, HttpServletRequest request) {
        ActionErrors errors = new ActionErrors();
        if (title == null || title.trim().isEmpty()) {
            errors.add("title", new ActionMessage("Enter a title.", false));
        } else if (title.trim().length() > 255) {
            errors.add("title", new ActionMessage("The title can have at most 255 characters.", false));
        }
        tooLong(errors, "url", url, 2048);
        tooLong(errors, "username", username, 255);
        tooLong(errors, "password", password, 512);
        tooLong(errors, "notes", notes, 4000);
        return errors;
    }

    private static void tooLong(ActionErrors errors, String field, String value, int max) {
        if (value != null && value.length() > max) {
            errors.add(field, new ActionMessage("At most " + max + " characters.", false));
        }
    }

    /** Copies the form into an Entry. The id is only set when editing; a bad number becomes "no category". */
    public Entry toEntry() {
        Entry e = new Entry();
        e.setId(isEditing() ? toInt(id) : null);
        e.setCategoryId(toInt(categoryId));
        e.setTitle(title);
        e.setUrl(url);
        e.setUsername(username);
        e.setPassword(password);
        e.setNotes(notes);
        return e;
    }

    /** Fills the form from a saved entry (for the edit page). */
    public void load(Entry e) {
        id = String.valueOf(e.getId());
        categoryId = e.getCategoryId() == null ? "" : String.valueOf(e.getCategoryId());
        title = e.getTitle();
        url = e.getUrl();
        username = e.getUsername();
        password = e.getPassword();
        notes = e.getNotes();
    }

    private static Integer toInt(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(s.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
