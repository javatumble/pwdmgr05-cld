<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="section-head"><h2>Import / Export</h2></div>

<c:if test="${not empty sessionScope.importResult}">
  <c:set var="importResult" value="${sessionScope.importResult}" />
  <div class="alert alert-ok" role="status">
    Imported <strong>${importResult.imported}</strong> entries
    (${importResult.categoriesCreated} new categories, ${importResult.skippedDuplicates} duplicates skipped,
    ${importResult.skippedInvalid} invalid rows skipped).
    <c:if test="${not empty importResult.problems}">
      <ul class="problems"><c:forEach var="p" items="${importResult.problems}"><li><c:out value="${p}" /></li></c:forEach></ul>
    </c:if>
  </div>
  <c:remove var="importResult" scope="session" />
</c:if>

<div class="card stack">
  <h3>Export</h3>
  <p class="hint">Download your entries. The files contain passwords in plain text, so keep them somewhere safe.</p>
  <div class="link-row">
    <a class="btn btn-ghost" href="${ctx}/export.do?format=csv">All as CSV</a>
    <a class="btn btn-ghost" href="${ctx}/export.do?format=txt">All as text</a>
  </div>
  <c:if test="${not empty categories}">
    <p class="hint">Or one category:</p>
    <c:forEach var="c" items="${categories}">
      <div class="link-row">
        <span><c:out value="${c.name}" /></span>
        <a class="btn btn-ghost btn-sm" href="${ctx}/export.do?format=csv&amp;category=${c.id}">CSV</a>
        <a class="btn btn-ghost btn-sm" href="${ctx}/export.do?format=txt&amp;category=${c.id}">Text</a>
      </div>
    </c:forEach>
  </c:if>
</div>

<%-- The token is in the URL: a filter cannot read the fields of an upload, but it can read the URL --%>
<form class="card stack" method="post" action="${ctx}/import.do?_csrf=${sessionScope.csrfToken}" enctype="multipart/form-data">
  <h3>Import</h3>
  <label>File (.csv or .txt, up to 2 MB)
    <input type="file" name="file" accept=".csv,.txt,text/csv,text/plain">
  </label>
  <label>...or paste the text here
    <textarea name="pasted" rows="6" placeholder="Category,Title,URL,Username,Password,Notes"></textarea>
  </label>
  <label>Format
    <select name="format">
      <option value="auto">Detect automatically</option>
      <option value="csv">CSV</option>
      <option value="txt">Plain text</option>
    </select>
  </label>
  <label class="check"><input type="checkbox" name="skipDuplicates" value="true" ${importForm.skipDuplicates ? 'checked' : ''}> Skip entries that already exist</label>
  <details>
    <summary>What do the files look like?</summary>
    <p>CSV (first row is the header):</p>
<pre>Category,Title,URL,Username,Password,Notes
Banks,First National,https://bank.example.com,john,s3cret!,Checking</pre>
    <p>Plain text:</p>
<pre>=== Banks ===

Title: First National
URL: https://bank.example.com
Username: john
Password: s3cret!
Notes: Checking</pre>
  </details>
  <div class="actions"><button class="btn btn-primary" type="submit">Import</button></div>
</form>
