<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/partials/head.jspf" %>
<section class="band">
  <div class="band-row profile-head">
    <div class="profile-avatar"><c:choose><c:when test="${not empty profile.avatarUrl}"><img class="av av60" src="<c:out value='${profile.avatarUrl}'/>" alt=""></c:when><c:otherwise><span class="av av60"><c:out value="${i:initial(profile.name)}"/></span></c:otherwise></c:choose></div>
    <div class="band-main"><span class="tag">INKWELL WRITER</span><h1><c:out value="${profile.name}"/></h1><p><c:out value="${profile.bio}"/></p><div class="meta"><span>Member since <c:out value="${i:date(profile.createdAt)}"/></span><span><c:out value="${page.total}"/> stories</span><span><c:out value="${followerCount}"/> followers</span><span><c:out value="${followingCount}"/> following</span></div></div>
    <c:if test="${canFollow}"><form class="follow-action" method="post" action="${ctx}/follow"><input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>"><input type="hidden" name="targetId" value="${profile.id}"><input type="hidden" name="action" value="${viewerFollows ? 'unfollow' : 'follow'}"><button class="btn ${viewerFollows ? '' : 'btn-accent'}" type="submit"><c:choose><c:when test="${viewerFollows}">Following · Unfollow</c:when><c:otherwise>Follow writer</c:otherwise></c:choose></button></form></c:if>
    <c:if test="${isOwner}"><a class="btn btn-accent" href="#edit-profile">Edit profile</a></c:if>
  </div>
</section>
<c:if test="${isOwner}">
  <section class="section"><div class="stats profile-stats" style="--cols:4">
    <div class="stat"><b><c:out value="${profileStats.posts}"/></b><span>Published</span></div>
    <div class="stat"><b><c:out value="${profileStats.drafts}"/></b><span>Drafts</span></div>
    <div class="stat"><b><c:out value="${profileStats.comments}"/></b><span>Comments received</span></div>
    <div class="stat"><b><c:out value="${profileStats.likes}"/></b><span>Likes received</span></div>
  </div></section>
</c:if>
<section class="section">
  <div class="sec-head"><h2><c:choose><c:when test="${isOwner}">Your stories & drafts</c:when><c:otherwise>Stories by <c:out value="${profile.name}"/></c:otherwise></c:choose></h2>
    <c:if test="${isOwner}"><a class="btn btn-accent btn-sm" href="${ctx}/write">Write a story</a></c:if>
  </div>
  <c:choose><c:when test="${empty page.items}"><div class="empty">No stories published yet.<c:if test="${isOwner}"> <a href="${ctx}/write">Write your first story</a>.</c:if></div></c:when>
    <c:otherwise><div class="grid-3"><c:forEach var="post" items="${page.items}"><%@ include file="/WEB-INF/views/partials/post-card.jspf" %></c:forEach></div><%@ include file="/WEB-INF/views/partials/pager.jspf" %></c:otherwise></c:choose>
</section>
<c:if test="${isOwner}">
  <section class="section" id="edit-profile"><div class="card narrow">
    <h2>Edit your profile</h2>
    <form method="post" action="${ctx}/profile">
      <input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>">
      <div class="field"><label for="profile-name">Name</label><input id="profile-name" class="input" name="name" maxlength="60" required value="<c:out value='${profile.name}'/>"></div>
      <div class="field"><label for="bio">Bio</label><textarea id="bio" class="input" name="bio" maxlength="500"><c:out value="${profile.bio}"/></textarea></div>
      <div class="field"><label for="avatar">Avatar URL <small>optional · http or https</small></label><input id="avatar" class="input" type="url" name="avatarUrl" maxlength="500" value="<c:out value='${profile.avatarUrl}'/>"></div>
      <button class="btn btn-accent" type="submit">Save profile</button>
    </form>
  </div></section>
</c:if>
<%@ include file="/WEB-INF/views/partials/foot.jspf" %>
