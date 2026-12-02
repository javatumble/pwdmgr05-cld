package com.example.vault.web.action;

import com.example.vault.model.ImportResult;
import com.example.vault.service.TransferService;
import com.example.vault.service.VaultException;
import com.example.vault.service.VaultService;
import com.example.vault.transfer.TransferFormat;
import com.example.vault.web.VaultAction;
import com.example.vault.web.form.ImportForm;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.upload.FormFile;
import org.apache.struts.upload.MultipartRequestHandler;

/** The Import / Export page, the download link and the upload form. */
public class TransferAction extends VaultAction {

    public ActionForward page(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                              HttpServletResponse response) {
        ((ImportForm) form).setSkipDuplicates(true);   // the box is ticked when the page first opens
        request.setAttribute("categories", bean(request, VaultService.class).listCategories());
        return mapping.findForward("show");
    }

    /** /export.do?format=csv&category=3. Writes the file straight to the browser, so it returns null (no page). */
    public ActionForward export(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                HttpServletResponse response) throws IOException {
        String requested = request.getParameter("format");
        TransferFormat f = TransferFormat.of(requested == null ? "csv" : requested, "");
        String body = bean(request, TransferService.class).export(f, intParam(request, "category"));
        response.setContentType(f.getContentType() + ";charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"vault-" + LocalDate.now() + "." + f.getExtension() + "\"");
        response.setHeader("Cache-Control", "no-store");
        response.getOutputStream().write(("﻿" + body).getBytes(StandardCharsets.UTF_8));
        return null;  // null tells Struts: "the response is already complete"
    }

    /** /import.do (POST, multipart): a chosen file wins over pasted text. */
    public ActionForward importFile(ActionMapping mapping, ActionForm form, HttpServletRequest request,
                                    HttpServletResponse response) throws IOException {
        ImportForm f = (ImportForm) form;
        try {
            if (request.getAttribute(MultipartRequestHandler.ATTRIBUTE_MAX_LENGTH_EXCEEDED) != null) {
                throw new VaultException("The file is larger than 2 MB. Split it into smaller files.");
            }
            String text;
            FormFile file = f.getFile();
            if (file != null && file.getFileSize() > 0) {
                text = new String(file.getFileData(), StandardCharsets.UTF_8);
            } else if (f.getPasted() != null && !f.getPasted().trim().isEmpty()) {
                text = f.getPasted();
            } else {
                throw new VaultException("Choose a file or paste some text first.");
            }
            ImportResult result = bean(request, TransferService.class)
                    .importText(text, TransferFormat.of(f.getFormat(), text), f.isSkipDuplicates());
            flash(request, "importResult", result);
        } catch (VaultException ex) {
            flashError(request, ex.getMessage());
        }
        return redirect("/transfer.do");
    }
}
