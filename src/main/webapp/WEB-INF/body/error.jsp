<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="empty-state">
  <h2><c:choose>
    <c:when test="${pageContext.response.status == 404}">Not found</c:when>
    <c:otherwise>Something went wrong</c:otherwise></c:choose></h2>
  <%-- The text comes from ApplicationResources.properties (see the <exception> entries in struts-config.xml) --%>
  <html:messages id="m"><p><c:out value="${m}" /></p></html:messages>
  <a class="btn btn-primary" href="${ctx}/entries.do">Back to the vault</a>
</div>
