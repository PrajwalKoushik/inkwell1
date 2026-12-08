<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/partials/head.jspf" %>
<section class="hero">
  <div class="hero-left">
    <div class="hero-text">
      <div class="eyebrow">A home for your words.</div>
      <div class="hero-copy">
        <h1>Ideas are better when they’re shared.</h1>
        <p>Discover thoughtful stories from the Inkwell community, or write something of your own.</p>
        <div class="hero-actions">
          <c:choose><c:when test="${not empty sessionScope.user}"><a class="btn btn-accent" href="${ctx}/write">Start writing <span class="circle">→</span></a></c:when><c:otherwise><a class="btn btn-accent" href="${ctx}/register">Join the community <span class="circle">→</span></a></c:otherwise></c:choose>
          <a class="btn" href="#stories">Explore stories</a>
        </div>
      </div>
    </div>
    <div class="stats" style="--cols:3">
      <div class="stat"><b><c:out value="${siteStats.users}"/></b><span>Writers</span></div>
      <div class="stat"><b><c:out value="${siteStats.posts}"/></b><span>Stories shared</span></div>
      <div class="stat"><b><c:out value="${siteStats.comments}"/></b><span>Conversations</span></div>
    </div>
    <form class="hero-find" action="${ctx}/feed" method="get">
      <c:if test="${feedMode eq 'following'}"><input type="hidden" name="mode" value="following"></c:if>
      <label class="lbl" for="search">Find your next read</label>
      <div class="search"><input id="search" class="input" type="search" name="q" maxlength="100" placeholder="Search stories, topics, writers…" value="<c:out value='${q}'/>"><button class="btn btn-accent" type="submit">Search</button></div>
    </form>
  </div>
  <aside class="hero-right">
    <div class="art"><c:out value="${i:heroArt()}" escapeXml="false"/></div>
    <span class="tag">A community of curious minds</span>
    <div class="hero-cta"><h2>Share what you’ve learned.</h2><p>Write in Markdown, organize your stories with tags, and connect with readers.</p><a class="btn btn-accent" href="${ctx}/write">Write your first story</a></div>
  </aside>
</section>
<section class="section" id="stories">
  <div class="sec-head"><div><span class="eyebrow">THE INKWELL COMMUNITY</span><h2><c:out value="${title}"/></h2></div><c:if test="${not empty tag}"><a class="btn btn-sm" href="${ctx}/">Clear topic ×</a></c:if></div>
  <nav class="feed-tabs" aria-label="Story feed">
    <a class="btn btn-sm ${feedMode ne 'following' ? 'btn-accent' : ''}" href="${ctx}/" aria-current="${feedMode ne 'following' ? 'page' : 'false'}">For you</a>
    <c:choose>
      <c:when test="${not empty sessionScope.user}"><a class="btn btn-sm ${feedMode eq 'following' ? 'btn-accent' : ''}" href="${ctx}/feed?mode=following" aria-current="${feedMode eq 'following' ? 'page' : 'false'}">Following</a></c:when>
      <c:otherwise><a class="btn btn-sm" href="${ctx}/login?next=%2Ffeed%3Fmode%3Dfollowing">Following</a></c:otherwise>
    </c:choose>
  </nav>
  <c:if test="${not empty topTags}">
    <div class="filters"><c:forEach var="topic" items="${topTags}"><a class="badge" href="${ctx}/?tag=${i:enc(topic.name)}">#<c:out value="${topic.name}"/> <span class="muted"><c:out value="${topic.count}"/></span></a></c:forEach></div>
  </c:if>
  <c:choose><c:when test="${empty page.items}"><div class="empty"><c:choose><c:when test="${feedMode eq 'following'}">No stories from writers you follow yet. Visit a writer’s profile to follow them, or <a href="${ctx}/">explore all stories</a>.</c:when><c:otherwise>No stories found. Try a different search, or <a href="${ctx}/write">publish the first one</a>.</c:otherwise></c:choose></div></c:when>
    <c:otherwise><div class="grid-3"><c:forEach var="post" items="${page.items}"><%@ include file="/WEB-INF/views/partials/post-card.jspf" %></c:forEach></div><%@ include file="/WEB-INF/views/partials/pager.jspf" %></c:otherwise></c:choose>
</section>
<%@ include file="/WEB-INF/views/partials/foot.jspf" %>
