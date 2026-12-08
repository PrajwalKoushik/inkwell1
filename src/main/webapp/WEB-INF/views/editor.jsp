<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/partials/head.jspf" %>
<section class="band"><div class="band-row"><div class="band-main"><span class="tag">YOUR WRITING SPACE</span><h1><c:out value="${title}"/></h1><p>Draft privately, then publish when you’re ready. Use Markdown to give your story structure.</p></div></div></section>
<section class="section narrow">
  <c:choose><c:when test="${empty post}"><c:set var="formAction" value="${ctx}/write"/></c:when><c:otherwise><c:set var="formAction" value="${ctx}/edit?id=${post.id}"/></c:otherwise></c:choose>
  <form method="post" enctype="multipart/form-data" action="<c:out value='${formAction}'/>">
    <input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>">
    <div class="field"><label for="title">Title</label><input class="input" id="title" name="title" maxlength="200" required value="<c:out value='${formTitle != null ? formTitle : post.title}'/>"></div>
    <div class="field"><label for="content">Story <small>Markdown supported · up to 100,000 characters</small></label><textarea class="input editor-area" id="content" name="content" maxlength="100000" required placeholder="# Your headline&#10;&#10;Start writing…"><c:out value="${formContent != null ? formContent : post.content}"/></textarea></div>
    <div class="preview"><strong>Live text preview</strong><pre class="preview-text" data-preview></pre></div>
    <div class="field"><label for="tags">Topics <small>comma-separated, up to 5</small></label><input class="input" id="tags" name="tags" maxlength="200" placeholder="java, writing, design" value="<c:out value='${formTags != null ? formTags : post.tagsCsv}'/>"></div>
    <div class="field"><label for="coverImage">Upload a cover image <small>optional · JPEG, PNG, or GIF · up to 5 MB</small></label><input class="input" id="coverImage" name="coverImage" type="file" accept="image/jpeg,image/png,image/gif"></div>
    <div class="field"><label for="coverUrl">Or use a cover image URL <small>optional · http or https · uploaded file takes priority</small></label><input class="input" id="coverUrl" name="coverUrl" type="url" maxlength="500" placeholder="https://example.com/image.jpg" value="<c:out value='${formCoverUrl != null ? formCoverUrl : post.coverUrl}'/>"></div>
    <c:if test="${not empty post.coverUrl}"><div class="field current-cover"><img class="editor-cover-preview" src="<c:out value='${i:imageUrl(post.coverUrl, ctx)}'/>" alt="Current cover image"><label class="remove-cover"><c:choose><c:when test="${removeCover}"><input type="checkbox" name="removeCover" value="true" checked></c:when><c:otherwise><input type="checkbox" name="removeCover" value="true"></c:otherwise></c:choose> Remove current cover when saving</label></div></c:if>
    <div class="actions-row"><button class="btn" type="submit" name="submit" value="draft">Save draft</button><button class="btn btn-accent" type="submit" name="submit" value="publish">Publish story</button><a class="btn btn-ghost" href="${ctx}/profile?id=${sessionScope.user.id}">Cancel</a></div>
  </form>
</section>
<%@ include file="/WEB-INF/views/partials/foot.jspf" %>
