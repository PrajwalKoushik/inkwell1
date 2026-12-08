<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/partials/head.jspf" %>
<section class="section"><div class="card auth">
  <span class="eyebrow">WELCOME BACK</span><h1>Sign in to Inkwell</h1><p class="muted">Pick up where your next great idea left off.</p>
  <form method="post" action="${ctx}/login">
    <input type="hidden" name="_csrf" value="<c:out value='${csrf}'/>">
    <input type="hidden" name="next" value="<c:out value='${param.next}'/>">
    <div class="field"><label for="email">Email</label><input class="input" id="email" name="email" type="email" maxlength="254" autocomplete="email" required value="<c:out value='${param.email}'/>"></div>
    <div class="field"><label for="password">Password</label><input class="input" id="password" name="password" type="password" maxlength="128" autocomplete="current-password" required></div>
    <button class="btn btn-accent" type="submit">Sign in</button>
  </form>
  <p class="muted">New to Inkwell? <a class="accent-link" href="${ctx}/register">Create an account</a></p>
</div></section>
<%@ include file="/WEB-INF/views/partials/foot.jspf" %>
