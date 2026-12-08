<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/partials/head.jspf" %>
<section class="band"><div class="band-main"><span class="tag">YOUR PERSONAL LIBRARY</span><h1>Your reading list</h1><p>Stories you’ve saved to come back to later.</p></div></section>
<section class="section">
  <c:choose><c:when test="${empty page.items}"><div class="empty">Your reading list is empty. Save a story from its page to keep it here. <a href="${ctx}/">Explore stories</a>.</div></c:when>
    <c:otherwise><div class="grid-3"><c:forEach var="post" items="${page.items}"><%@ include file="/WEB-INF/views/partials/post-card.jspf" %></c:forEach></div><%@ include file="/WEB-INF/views/partials/pager.jspf" %></c:otherwise></c:choose>
</section>
<%@ include file="/WEB-INF/views/partials/foot.jspf" %>
