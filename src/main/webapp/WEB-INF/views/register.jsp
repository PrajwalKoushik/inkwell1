<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/partials/head.jspf" %>
<section class="section"><div class="card auth">
  <span class="eyebrow">YOUR WORDS BELONG HERE</span><h1>Join the community</h1><p class="muted">Create an account to publish stories, leave comments, and save what inspires you.</p>
  <form method="post" action="${ctx}/register">
    <input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>">
    <div class="field"><label for="name">Name</label><input class="input" id="name" name="name" maxlength="60" autocomplete="name" required value="<c:out value='${param.name}'/>"></div>
    <div class="field"><label for="email">Email</label><input class="input" id="email" name="email" type="email" maxlength="254" autocomplete="email" required value="<c:out value='${param.email}'/>"></div>
    <div class="field"><label for="password">Password <small>at least 8 characters</small></label><input class="input" id="password" name="password" type="password" minlength="8" maxlength="128" autocomplete="new-password" required></div>
    <button class="btn btn-accent" type="submit">Create account</button>
  </form>
  <p class="muted">Already a member? <a class="accent-link" href="${ctx}/login">Sign in</a></p>
</div></section>
<%@ include file="/WEB-INF/views/partials/foot.jspf" %>
