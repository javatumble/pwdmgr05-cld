package com.example.vault.web.form;

import javax.servlet.http.HttpServletRequest;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.upload.FormFile;

/** The fields of the Import box. {@code file} is Struts' wrapper for an uploaded file. */
public class ImportForm extends ActionForm {
    private static final long serialVersionUID = 1L;

    private transient FormFile file;
    private String pasted = "";
    private String format = "auto";
    private boolean skipDuplicates;

    public FormFile getFile() { return file; }
    public void setFile(FormFile file) { this.file = file; }
    public String getPasted() { return pasted; }
    public void setPasted(String pasted) { this.pasted = pasted; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public boolean isSkipDuplicates() { return skipDuplicates; }
    public void setSkipDuplicates(boolean skipDuplicates) { this.skipDuplicates = skipDuplicates; }

    /**
     * A browser sends nothing for an unchecked checkbox, so Struts needs reset() to turn the value back to false
     * before it copies the request into the form. Without it, "unchecked" would never be noticed.
     */
    @Override
    public void reset(ActionMapping mapping, HttpServletRequest request) {
        file = null;
        pasted = "";
        format = "auto";
        skipDuplicates = false;
    }
}
