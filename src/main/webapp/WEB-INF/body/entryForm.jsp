<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="section-head"><h2><c:out value="${formTitle}" /></h2></div>
<html:form action="/entrySave" method="post" styleClass="card stack">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
  <html:hidden property="id" />
  <label>Title
    <html:text property="title" styleId="title" maxlength="255" />
    <html:messages id="m" property="title"><p class="field-error"><c:out value="${m}" /></p></html:messages>
  </label>
  <label>Category
    <html:select property="categoryId">
      <html:option value="">Uncategorized</html:option>
      <html:optionsCollection name="categories" label="name" value="id" />
    </html:select>
  </label>
  <label>Website URL
    <html:text property="url" styleId="url" maxlength="2048" />
    <html:messages id="m" property="url"><p class="field-error"><c:out value="${m}" /></p></html:messages>
  </label>
  <div class="row2">
    <label>Username / email
      <html:text property="username" styleId="username" maxlength="255" />
      <html:messages id="m" property="username"><p class="field-error"><c:out value="${m}" /></p></html:messages>
    </label>
    <label>Password
      <span class="pw-row">
        <html:text property="password" styleId="password" maxlength="512" />
        <button class="btn btn-ghost" type="button" data-generate="password">Generate</button>
      </span>
      <html:messages id="m" property="password"><p class="field-error"><c:out value="${m}" /></p></html:messages>
    </label>
  </div>
  <label>Notes
    <html:textarea property="notes" styleId="notes" rows="4" />
    <html:messages id="m" property="notes"><p class="field-error"><c:out value="${m}" /></p></html:messages>
  </label>
  <div class="actions">
    <a class="btn btn-ghost" href="${ctx}/entries.do">Cancel</a>
    <button class="btn btn-primary" type="submit">Save</button>
  </div>
</html:form>
