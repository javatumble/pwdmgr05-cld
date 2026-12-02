<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="section-head"><h2>Categories</h2></div>
<html:form action="/categoryAdd" method="post" styleClass="card stack">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
  <label>New category
    <span class="pw-row">
      <html:text property="name" styleId="name" maxlength="100" />
      <button class="btn btn-primary" type="submit">Add</button>
    </span>
  </label>
</html:form>
<div class="card">
  <c:if test="${empty categories}"><p class="hint">No categories yet.</p></c:if>
  <c:forEach var="c" items="${categories}">
    <div class="cat-row">
      <span class="cat-count">${c.entryCount}</span>
      <%-- Plain HTML here: the Struts tags cannot use ${...} for a value that changes in every row --%>
      <form class="rename" method="post" action="${ctx}/categoryRename.do?id=${c.id}">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input name="name" value="<c:out value='${c.name}' />" maxlength="100" aria-label="Category name" required>
        <button class="btn btn-ghost btn-sm" type="submit">Rename</button>
      </form>
      <form class="inline" method="post" action="${ctx}/categoryDelete.do?id=${c.id}"
            data-confirm="Delete this category? Its entries are kept and become uncategorized.">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <button class="btn btn-danger btn-sm" type="submit">Delete</button>
      </form>
    </div>
  </c:forEach>
</div>
