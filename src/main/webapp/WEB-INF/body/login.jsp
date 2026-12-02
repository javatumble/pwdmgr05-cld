<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<h1>&#128274; Vault</h1>
<p class="hint">Sign in to open your vault.</p>
<html:form action="/login" method="post">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
  <html:messages id="msg" property="org.apache.struts.action.GLOBAL_MESSAGE">
    <p class="error" role="alert"><c:out value="${msg}" /></p>
  </html:messages>
  <label>Username
    <html:text property="username" styleId="username" />
    <html:messages id="m" property="username"><p class="field-error"><c:out value="${m}" /></p></html:messages>
  </label>
  <label>Password
    <html:password property="password" styleId="password" redisplay="false" />
    <html:messages id="m" property="password"><p class="field-error"><c:out value="${m}" /></p></html:messages>
  </label>
  <button class="btn btn-primary full" type="submit">Sign in</button>
</html:form>
