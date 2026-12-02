<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="section-head"><h2>Account</h2></div>
<p class="hint">Signed in as <strong><c:out value="${sessionScope.loggedInUser}" /></strong>.</p>
<html:form action="/accountPassword" method="post" styleClass="card stack">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
  <h3>Change login password</h3>
  <label>Current password <html:password property="current" redisplay="false" /></label>
  <label>New password (at least ${minLength} characters) <html:password property="next" redisplay="false" /></label>
  <label>Confirm new password <html:password property="confirm" redisplay="false" /></label>
  <div class="actions"><button class="btn btn-primary" type="submit">Change password</button></div>
</html:form>
