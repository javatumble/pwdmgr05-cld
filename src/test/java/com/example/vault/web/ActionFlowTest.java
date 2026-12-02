package com.example.vault.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.vault.config.RootConfig;
import com.example.vault.model.Entry;
import com.example.vault.model.ImportResult;
import com.example.vault.service.AuthService;
import com.example.vault.service.NotFoundException;
import com.example.vault.service.VaultService;
import com.example.vault.web.action.AuthAction;
import com.example.vault.web.action.CategoryAction;
import com.example.vault.web.action.EntryAction;
import com.example.vault.web.action.TransferAction;
import com.example.vault.web.form.EntryForm;
import com.example.vault.web.form.ImportForm;
import com.example.vault.web.form.LoginForm;
import com.example.vault.web.form.SetupForm;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.apache.struts.Globals;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessages;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Runs the Struts Actions and the two security filters directly, with Spring's mock request and response objects:
 * no web server and no Struts servlet are needed. Spring services and the H2 database are real.
 * Each test starts with a rolled-back database.
 */
@SpringJUnitWebConfig(RootConfig.class)
@TestPropertySource(properties = {
    "db.driver=org.h2.Driver",
    "db.url=jdbc:h2:mem:vaultstruts;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "db.username=sa",
    "db.password=",
    "app.password.min-length=8",
    "app.login.max-attempts=3"
})
@Transactional
class ActionFlowTest {
    @Autowired private WebApplicationContext wac;
    @Autowired private AuthService auth;
    @Autowired private VaultService vault;

    private final AuthAction authAction = new AuthAction();
    private final EntryAction entryAction = new EntryAction();
    private final CategoryAction categoryAction = new CategoryAction();
    private final TransferAction transferAction = new TransferAction();

    @BeforeEach
    void publishSpringContext() {
        // In a real server ContextLoaderListener does this; VaultAction.bean() looks the context up here.
        wac.getServletContext().setAttribute(WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE, wac);
    }

    // ---------- helpers ----------

    private MockHttpServletRequest request(String method, String ip, boolean loggedIn) {
        MockHttpServletRequest r = new MockHttpServletRequest(wac.getServletContext(), method, "/x.do");
        MockHttpSession s = new MockHttpSession(wac.getServletContext());
        if (loggedIn) {
            s.setAttribute(SessionKeys.USER, "admin");
        }
        s.setAttribute(SessionKeys.CSRF, "tok");
        r.setSession(s);
        r.setRemoteAddr(ip);
        return r;
    }

    private MockHttpServletRequest loggedIn() {
        return request("GET", "10.0.0.1", true);
    }

    /** Like a mapping in struts-config.xml: the parameter names the method, and "show" is a page. */
    private ActionMapping mapping(String method) {
        ActionMapping m = new ActionMapping();
        m.setPath("/test");
        m.setParameter(method);
        m.addForwardConfig(new ActionForward("show", "/WEB-INF/pages/page.jsp", false));
        return m;
    }

    private static EntryForm entryForm(String title) {
        EntryForm f = new EntryForm();
        f.setTitle(title);
        f.setUrl("https://bank.example");
        f.setUsername("jane");
        f.setPassword("p@ss");
        return f;
    }

    private static ActionMessages errorsOf(MockHttpServletRequest r) {
        return (ActionMessages) r.getAttribute(Globals.ERROR_KEY);
    }

    // ---------- login and setup ----------

    @Test
    @DisplayName("before the first account exists the login page sends you to setup")
    void loginFormRedirectsToSetup() throws Exception {
        ActionForward f = authAction.execute(mapping("loginForm"), new LoginForm(),
                request("GET", "10.0.0.1", false), new MockHttpServletResponse());
        assertTrue(f.getRedirect());
        assertEquals("/setupForm.do", f.getPath());
    }

    @Test
    @DisplayName("setup creates the account and logs it in")
    void setupCreatesAccount() throws Exception {
        SetupForm form = new SetupForm();
        form.setUsername("admin");
        form.setPassword("longenough1");
        form.setConfirm("longenough1");
        MockHttpServletRequest r = request("POST", "10.0.0.1", false);
        ActionForward f = authAction.execute(mapping("setup"), form, r, new MockHttpServletResponse());
        assertEquals("/entries.do", f.getPath());
        assertTrue(auth.isSetUp());
        assertEquals("admin", r.getSession().getAttribute(SessionKeys.USER));
    }

    @Test
    @DisplayName("a too short password on setup shows the page again with a message")
    void setupTooShort() throws Exception {
        SetupForm form = new SetupForm();
        form.setUsername("admin");
        form.setPassword("short");
        form.setConfirm("short");
        MockHttpServletRequest r = request("POST", "10.0.0.1", false);
        ActionForward f = authAction.execute(mapping("setup"), form, r, new MockHttpServletResponse());
        assertEquals("show", f.getName());
        assertFalse(auth.isSetUp());
        assertTrue(errorsOf(r).size() > 0);
    }

    @Test
    @DisplayName("SetupForm.validate catches a mismatch and empty fields")
    void setupFormValidation() {
        SetupForm form = new SetupForm();
        form.setUsername(" ");
        form.setPassword("longenough1");
        form.setConfirm("different");
        ActionMessages errors = form.validate(mapping("setup"), request("POST", "10.0.0.1", false));
        assertEquals(1, errors.size("username"));
        assertEquals(1, errors.size("confirm"));
    }

    @Test
    @DisplayName("wrong passwords are refused, and the third one locks the client out")
    void loginAndLockout() throws Exception {
        auth.setUp("admin", "longenough1");
        LoginForm bad = new LoginForm();
        bad.setUsername("admin");
        bad.setPassword("wrong-password");

        for (int i = 0; i < 3; i++) {
            MockHttpServletRequest r = request("POST", "10.9.9.9", false);
            ActionForward f = authAction.execute(mapping("login"), bad, r, new MockHttpServletResponse());
            assertEquals("show", f.getName());
            assertNull(r.getSession().getAttribute(SessionKeys.USER));
        }
        // Now even the right password is refused for that address ...
        LoginForm good = new LoginForm();
        good.setUsername("admin");
        good.setPassword("longenough1");
        MockHttpServletRequest locked = request("POST", "10.9.9.9", false);
        assertEquals("show", authAction.execute(mapping("login"), good, locked, new MockHttpServletResponse()).getName());
        assertNull(locked.getSession().getAttribute(SessionKeys.USER));
        // ... but another address can still log in.
        MockHttpServletRequest other = request("POST", "10.1.1.1", false);
        ActionForward ok = authAction.execute(mapping("login"), good, other, new MockHttpServletResponse());
        assertEquals("/entries.do", ok.getPath());
        assertEquals("admin", other.getSession().getAttribute(SessionKeys.USER));
    }

    @Test
    @DisplayName("logout forgets the session")
    void logout() throws Exception {
        MockHttpServletRequest r = loggedIn();
        ActionForward f = authAction.execute(mapping("logout"), null, r, new MockHttpServletResponse());
        assertEquals("/loginForm.do", f.getPath());
        assertTrue(((MockHttpSession) r.getSession()).isInvalid());
    }

    // ---------- entries ----------

    @Test
    @DisplayName("saving without a title shows the form again with an error and the category list")
    void saveValidationError() throws Exception {
        MockHttpServletRequest r = request("POST", "10.0.0.1", true);
        ActionForward f = entryAction.execute(mapping("save"), entryForm("  "), r, new MockHttpServletResponse());
        assertEquals("show", f.getName());
        assertEquals(1, errorsOf(r).size("title"));
        assertNotNull(r.getAttribute("categories"));
        assertEquals("Add entry", r.getAttribute("formTitle"));
        assertTrue(vault.searchEntries(null, null).isEmpty());
    }

    @Test
    @DisplayName("save adds a new entry, then edits it")
    void saveCreatesAndUpdates() throws Exception {
        MockHttpServletRequest create = request("POST", "10.0.0.1", true);
        ActionForward f = entryAction.execute(mapping("save"), entryForm("Credit Union"), create,
                new MockHttpServletResponse());
        assertEquals("/entries.do", f.getPath());
        assertEquals("Entry saved.", create.getSession().getAttribute(SessionKeys.FLASH_OK));
        List<Entry> all = vault.searchEntries(null, null);
        assertEquals(1, all.size());

        EntryForm edit = entryForm("Credit Union (main)");
        edit.setId(String.valueOf(all.get(0).getId()));
        MockHttpServletRequest update = request("POST", "10.0.0.1", true);
        ActionForward g = entryAction.execute(mapping("save"), edit, update, new MockHttpServletResponse());
        assertEquals("/entryView.do?id=" + all.get(0).getId(), g.getPath());
        assertEquals("Credit Union (main)", vault.getEntry(all.get(0).getId()).getTitle());
    }

    @Test
    @DisplayName("the edit page fills the form from the database")
    void editFormLoadsEntry() throws Exception {
        Entry e = new Entry();
        e.setTitle("Mail");
        e.setPassword("secret");
        vault.addEntry(e);
        int id = vault.searchEntries(null, null).get(0).getId();

        MockHttpServletRequest r = loggedIn();
        r.setParameter("id", String.valueOf(id));
        EntryForm form = new EntryForm();
        entryAction.execute(mapping("editForm"), form, r, new MockHttpServletResponse());
        assertEquals("Mail", form.getTitle());
        assertEquals("secret", form.getPassword());
        assertTrue(form.isEditing());
        assertEquals("Edit entry", r.getAttribute("formTitle"));
    }

    @Test
    @DisplayName("list searches, and puts the categories for the sidebar into the request")
    void listAndSearch() throws Exception {
        vault.addCategory("Banks");
        Entry a = new Entry();
        a.setTitle("Credit Union");
        vault.addEntry(a);
        Entry b = new Entry();
        b.setTitle("Streaming");
        vault.addEntry(b);

        MockHttpServletRequest r = loggedIn();
        r.setParameter("q", "credit");
        entryAction.execute(mapping("list"), null, r, new MockHttpServletResponse());
        assertEquals(1, ((List<?>) r.getAttribute("entries")).size());
        assertEquals(1, ((List<?>) r.getAttribute("sidebarCategories")).size());
    }

    @Test
    @DisplayName("an unknown entry id throws NotFoundException (Struts turns it into the 404 page)")
    void viewUnknown() {
        MockHttpServletRequest r = loggedIn();
        r.setParameter("id", "99999");
        assertThrows(NotFoundException.class,
                () -> entryAction.execute(mapping("view"), null, r, new MockHttpServletResponse()));
        MockHttpServletRequest junk = loggedIn();
        junk.setParameter("id", "abc");
        assertThrows(NotFoundException.class,
                () -> entryAction.execute(mapping("view"), null, junk, new MockHttpServletResponse()));
    }

    @Test
    @DisplayName("delete removes the entry")
    void delete() throws Exception {
        Entry e = new Entry();
        e.setTitle("Old");
        vault.addEntry(e);
        int id = vault.searchEntries(null, null).get(0).getId();
        MockHttpServletRequest r = request("POST", "10.0.0.1", true);
        r.setParameter("id", String.valueOf(id));
        ActionForward f = entryAction.execute(mapping("delete"), null, r, new MockHttpServletResponse());
        assertEquals("/entries.do", f.getPath());
        assertTrue(vault.searchEntries(null, null).isEmpty());
    }

    @Test
    @DisplayName("deleting a category keeps its entries")
    void deleteCategory() throws Exception {
        vault.addCategory("Temp");
        int cat = vault.listCategories().get(0).getId();
        MockHttpServletRequest r = request("POST", "10.0.0.1", true);
        r.setParameter("id", String.valueOf(cat));
        ActionForward f = categoryAction.execute(mapping("delete"), null, r, new MockHttpServletResponse());
        assertEquals("/categories.do", f.getPath());
        assertTrue(vault.listCategories().isEmpty());
    }

    // ---------- import and export ----------

    @Test
    @DisplayName("export sends a CSV download and returns null (the Action wrote the response itself)")
    void export() throws Exception {
        Entry e = new Entry();
        e.setTitle("Mail");
        e.setUsername("jane");
        vault.addEntry(e);
        MockHttpServletRequest r = loggedIn();
        r.setParameter("format", "csv");
        MockHttpServletResponse resp = new MockHttpServletResponse();
        ActionForward f = transferAction.execute(mapping("export"), null, r, resp);
        assertNull(f);
        assertTrue(resp.getHeader("Content-Disposition").startsWith("attachment; filename=\"vault-"));
        String body = new String(resp.getContentAsByteArray(), StandardCharsets.UTF_8);
        assertTrue(body.contains("Mail"));
        assertTrue(body.contains("jane"));
    }

    @Test
    @DisplayName("importing pasted CSV text saves the rows and leaves a result for the next page")
    void importPasted() throws Exception {
        ImportForm form = new ImportForm();
        form.setPasted("Category,Title,URL,Username,Password,Notes\nBanks,Credit Union,https://cu.example,jane,pw,\n");
        form.setFormat("auto");
        form.setSkipDuplicates(true);
        MockHttpServletRequest r = request("POST", "10.0.0.1", true);
        ActionForward f = transferAction.execute(mapping("importFile"), form, r, new MockHttpServletResponse());
        assertEquals("/transfer.do", f.getPath());
        ImportResult result = (ImportResult) r.getSession().getAttribute("importResult");
        assertEquals(1, result.getImported());
        assertEquals(1, vault.searchEntries(null, null).size());
    }

    @Test
    @DisplayName("importing nothing leaves an error message")
    void importNothing() throws Exception {
        MockHttpServletRequest r = request("POST", "10.0.0.1", true);
        transferAction.execute(mapping("importFile"), new ImportForm(), r, new MockHttpServletResponse());
        assertEquals("Choose a file or paste some text first.", r.getSession().getAttribute(SessionKeys.FLASH_ERROR));
    }

    // ---------- the two security filters ----------

    @Test
    @DisplayName("AuthFilter lets public addresses through and sends everything else to the login page")
    void authFilter() throws Exception {
        AuthFilter filter = new AuthFilter();

        MockHttpServletRequest publicPage = request("GET", "10.0.0.1", false);
        publicPage.setServletPath("/loginForm.do");
        MockFilterChain open = new MockFilterChain();
        filter.doFilter(publicPage, new MockHttpServletResponse(), open);
        assertNotNull(open.getRequest());

        MockHttpServletRequest secret = request("GET", "10.0.0.1", false);
        secret.setServletPath("/entries.do");
        MockHttpServletResponse resp = new MockHttpServletResponse();
        MockFilterChain closed = new MockFilterChain();
        filter.doFilter(secret, resp, closed);
        assertNull(closed.getRequest());
        assertTrue(resp.getRedirectedUrl().endsWith("/loginForm.do"));

        MockHttpServletRequest member = loggedIn();
        member.setServletPath("/entries.do");
        MockFilterChain through = new MockFilterChain();
        filter.doFilter(member, new MockHttpServletResponse(), through);
        assertNotNull(through.getRequest());
    }

    @Test
    @DisplayName("CsrfFilter rejects a POST without the right token and accepts one with it")
    void csrfFilter() throws Exception {
        CsrfFilter filter = new CsrfFilter();

        MockHttpServletRequest noToken = request("POST", "10.0.0.1", true);
        MockHttpServletResponse denied = new MockHttpServletResponse();
        MockFilterChain blocked = new MockFilterChain();
        filter.doFilter(noToken, denied, blocked);
        assertEquals(403, denied.getStatus());
        assertNull(blocked.getRequest());

        MockHttpServletRequest withToken = request("POST", "10.0.0.1", true);
        withToken.setParameter("_csrf", "tok");
        MockFilterChain passed = new MockFilterChain();
        filter.doFilter(withToken, new MockHttpServletResponse(), passed);
        assertNotNull(passed.getRequest());

        MockHttpServletRequest get = request("GET", "10.0.0.1", true);
        MockFilterChain getPassed = new MockFilterChain();
        filter.doFilter(get, new MockHttpServletResponse(), getPassed);
        assertNotNull(getPassed.getRequest());
    }
}
