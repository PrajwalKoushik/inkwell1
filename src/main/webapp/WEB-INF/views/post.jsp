<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/partials/head.jspf" %>
<section class="section">
  <div class="post-layout">
    <article>
      <c:if test="${not post.published}"><div class="note">This is a private draft. Only you and administrators can see it.</div></c:if>
      <div class="chips"><c:forEach var="tagName" items="${post.tags}"><a class="badge" href="${ctx}/?tag=${i:enc(tagName)}">#<c:out value="${tagName}"/></a></c:forEach></div>
      <h1 class="post-title"><c:out value="${post.title}"/></h1>
      <div class="meta">
        <a class="who" href="${ctx}/profile?id=${post.authorId}"><c:out value="${post.authorName}"/></a>
        <span><c:out value="${i:date(post.displayDate)}"/></span><span><c:out value="${post.readMins}"/> min read</span>
        <c:if test="${post.edited}"><span>Edited</span></c:if>
        <c:if test="${post.published}"><span>◉ <c:out value="${post.views}"/> views</span></c:if>
      </div>
      <c:choose><c:when test="${not empty post.coverUrl}"><img class="post-cover" src="<c:out value='${i:imageUrl(post.coverUrl, ctx)}'/>" alt=""></c:when><c:otherwise><c:out value="${i:cover(post.id, 'post-cover')}" escapeXml="false"/></c:otherwise></c:choose>
      <div class="post-body"><c:out value="${postHtml}" escapeXml="false"/></div>
      <div class="actions-row">
        <c:if test="${post.published}">
          <c:choose><c:when test="${not empty sessionScope.user}">
            <form method="post" action="${ctx}/action"><input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="postId" value="${post.id}"><input type="hidden" name="action" value="like"><input type="hidden" name="returnTo" value="/post?id=${post.id}"><button class="btn btn-sm ${post.likedByMe ? 'btn-accent' : ''}" type="submit">♥ <c:out value="${post.likes}"/> ${post.likedByMe ? 'Liked' : 'Like'}</button></form>
            <form method="post" action="${ctx}/action"><input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="postId" value="${post.id}"><input type="hidden" name="action" value="bookmark"><input type="hidden" name="returnTo" value="/post?id=${post.id}"><button class="btn btn-sm" type="submit">${post.bookmarked ? 'Saved ✓' : 'Save for later'}</button></form>
          </c:when><c:otherwise><a class="btn btn-sm" href="${ctx}/login">Sign in to like or save</a></c:otherwise></c:choose>
        </c:if>
        <c:if test="${not empty sessionScope.user and (sessionScope.user.id eq post.authorId or sessionScope.user.admin)}">
          <a class="btn btn-sm" href="${ctx}/edit?id=${post.id}">Edit</a>
          <form method="post" action="${ctx}/action" data-confirm="Delete this story permanently?"><input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="postId" value="${post.id}"><input type="hidden" name="action" value="delete"><button class="btn btn-sm btn-danger" type="submit">Delete</button></form>
        </c:if>
      </div>
      <section class="replies" id="comments">
        <h2>Conversation <span class="muted">· <c:out value="${post.commentCount}"/></span></h2>
        <c:if test="${post.published and not empty sessionScope.user}">
          <form class="reply-form" method="post" action="${ctx}/comment">
            <input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="postId" value="${post.id}">
            <div class="field"><label for="comment">Add to the conversation</label><textarea class="input" id="comment" name="body" maxlength="2000" required placeholder="Share a thoughtful response…"></textarea></div>
            <button class="btn btn-accent btn-sm" type="submit">Comment</button>
          </form>
        </c:if>
        <c:if test="${post.published and empty sessionScope.user}"><p class="muted"> <a class="accent-link" href="${ctx}/login">Sign in</a> to join the conversation.</p></c:if>
        <c:choose><c:when test="${empty comments}"><p class="empty">No comments yet. Be the first to share a thought.</p></c:when><c:otherwise>
          <c:forEach var="comment" items="${comments}">
            <div class="cm">
              <div class="meta"><span><a class="who" href="${ctx}/profile?id=${comment.authorId}"><c:out value="${comment.authorName}"/></a> · <c:out value="${i:date(comment.createdAt)}"/></span>
                <c:if test="${not empty sessionScope.user and (sessionScope.user.id eq comment.authorId or sessionScope.user.id eq post.authorId or sessionScope.user.admin)}">
                  <form method="post" action="${ctx}/action" data-confirm="Delete this comment and its replies?"><input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="action" value="deleteComment"><input type="hidden" name="commentId" value="${comment.id}"><input type="hidden" name="postId" value="${post.id}"><button class="btn btn-sm btn-ghost" type="submit">Delete</button></form>
                </c:if>
              </div>
              <p><c:out value="${comment.body}"/></p>
              <c:if test="${post.published and not empty sessionScope.user}"><details class="reply-form"><summary class="accent-link">Reply</summary><form method="post" action="${ctx}/comment"><input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="postId" value="${post.id}"><input type="hidden" name="parentId" value="${comment.id}"><textarea class="input" name="body" maxlength="2000" required placeholder="Write a reply…"></textarea><button class="btn btn-sm btn-accent" type="submit">Reply</button></form></details></c:if>
              <c:if test="${not empty comment.replies}"><div class="thread"><c:forEach var="reply" items="${comment.replies}"><div class="cm"><div class="meta"><span><a class="who" href="${ctx}/profile?id=${reply.authorId}"><c:out value="${reply.authorName}"/></a> · <c:out value="${i:date(reply.createdAt)}"/></span>
                <c:if test="${not empty sessionScope.user and (sessionScope.user.id eq reply.authorId or sessionScope.user.id eq post.authorId or sessionScope.user.admin)}"><form method="post" action="${ctx}/action" data-confirm="Delete this reply?"><input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="action" value="deleteComment"><input type="hidden" name="commentId" value="${reply.id}"><input type="hidden" name="postId" value="${post.id}"><button class="btn btn-sm btn-ghost" type="submit">Delete</button></form></c:if>
              </div><p><c:out value="${reply.body}"/></p></div></c:forEach></div></c:if>
            </div>
          </c:forEach>
        </c:otherwise></c:choose>
      </section>
    </article>
    <aside class="post-aside">
      <div class="card"><h3>About the writer</h3><p><strong><c:out value="${post.authorName}"/></strong></p><p><c:out value="${post.authorName}"/> shares ideas and stories with the Inkwell community.</p><a class="btn btn-sm" href="${ctx}/profile?id=${post.authorId}">View profile</a></div>
      <a class="btn" href="${ctx}/">← Back to stories</a>
    </aside>
  </div>
</section>
<%@ include file="/WEB-INF/views/partials/foot.jspf" %>
