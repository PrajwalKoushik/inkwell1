<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/partials/head.jspf" %>
<section class="band"><div class="band-main"><span class="tag">SITE MANAGEMENT</span><h1>Admin dashboard</h1><p>Review community activity, accounts, and published content.</p></div></section>
<section class="section">
  <div class="stats" style="--cols:3">
    <div class="stat"><b><c:out value="${siteStats.users}"/></b><span>Accounts</span></div>
    <div class="stat"><b><c:out value="${siteStats.posts}"/></b><span>Posts & drafts</span></div>
    <div class="stat"><b><c:out value="${siteStats.comments}"/></b><span>Comments</span></div>
  </div>
</section>
<section class="section">
  <div class="sec-head"><h2>All stories</h2></div>
  <div class="scroll"><table class="table"><thead><tr><th>Title</th><th>Author</th><th>Status</th><th>Views</th><th>Actions</th></tr></thead><tbody>
    <c:forEach var="post" items="${postsPage.items}"><tr><td><a href="${ctx}/post?id=${post.id}"><c:out value="${post.title}"/></a></td><td><a href="${ctx}/profile?id=${post.authorId}"><c:out value="${post.authorName}"/></a></td><td><c:choose><c:when test="${post.published}">Published</c:when><c:otherwise>Draft</c:otherwise></c:choose></td><td><c:out value="${post.views}"/></td><td><form method="post" action="${ctx}/admin" data-confirm="Permanently delete this post?"><input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="action" value="deletePost"><input type="hidden" name="id" value="${post.id}"><button class="btn btn-sm btn-danger" type="submit">Delete</button></form></td></tr></c:forEach>
  </tbody></table></div>
  <%@ include file="/WEB-INF/views/partials/pager.jspf" %>
</section>
<section class="section">
  <div class="sec-head"><h2>Community accounts</h2></div>
  <div class="scroll"><table class="table"><thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Posts</th><th>Joined</th><th>Actions</th></tr></thead><tbody>
    <c:forEach var="member" items="${usersPage.items}"><tr><td><a href="${ctx}/profile?id=${member.id}"><c:out value="${member.name}"/></a></td><td><c:out value="${member.email}"/></td><td><c:out value="${member.role}"/></td><td><c:out value="${member.postCount}"/></td><td><c:out value="${i:date(member.createdAt)}"/></td><td>
      <c:if test="${member.id ne sessionScope.user.id}">
        <form class="admin-inline" method="post" action="${ctx}/admin"><input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="action" value="role"><input type="hidden" name="id" value="${member.id}"><input type="hidden" name="role" value="${member.admin ? 'user' : 'admin'}"><button class="btn btn-sm" type="submit"><c:choose><c:when test="${member.admin}">Make user</c:when><c:otherwise>Make admin</c:otherwise></c:choose></button></form>
        <form class="admin-inline" method="post" action="${ctx}/admin" data-confirm="Deleting this account also deletes their posts and comments. Continue?"><input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="action" value="deleteUser"><input type="hidden" name="id" value="${member.id}"><button class="btn btn-sm btn-danger" type="submit">Delete</button></form>
      </c:if>
    </td></tr></c:forEach>
  </tbody></table></div>
</section>
<%@ include file="/WEB-INF/views/partials/foot.jspf" %>
