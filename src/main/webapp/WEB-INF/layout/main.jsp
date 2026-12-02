<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
  <title><tiles:getAsString name="title" /> - Vault</title>
  <link rel="stylesheet" href="${ctx}/static/css/style.css">
  <script src="${ctx}/static/js/app.js" defer></script>
</head>
<body>
  <div class="layout">
    <tiles:insert attribute="sidebar" />
    <main class="main">
      <%-- One-time messages saved in the session by VaultAction.flashOk / flashError; shown once, then removed --%>
      <c:if test="${not empty sessionScope.flashOk}">
        <div class="alert alert-ok" role="status"><c:out value="${sessionScope.flashOk}" /></div>
        <c:remove var="flashOk" scope="session" />
      </c:if>
      <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-error" role="alert"><c:out value="${sessionScope.flashError}" /></div>
        <c:remove var="flashError" scope="session" />
      </c:if>
      <tiles:insert attribute="body" />
    </main>
  </div>
</body>
</html>
