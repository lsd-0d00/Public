<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="登录"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<div class="auth-wrap">
    <div class="card auth-card">
        <h1>欢迎回来</h1>
        <p class="muted">学生使用学号或注册账号登录；负责人与管理员使用管理员分配的账号登录。</p>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/login" class="form" data-once>
            <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
            <input type="hidden" name="redirect" value="<c:out value='${redirect}'/>">
            <label class="field">账号
                <input type="text" name="username" required maxlength="32" autocomplete="username"
                       placeholder="请输入账号" value="<c:out value='${username}'/>">
            </label>
            <label class="field">密码
                <input type="password" name="password" required maxlength="64" autocomplete="current-password"
                       placeholder="请输入密码">
            </label>
            <button type="submit" class="btn btn-primary btn-block">登录</button>
        </form>
        <p class="auth-tip">还没有账号？<a href="${pageContext.request.contextPath}/register">学生自助注册</a></p>
        <div class="demo-tip">演示账号（仅本地验收）：学生 student01 / Student@123；负责人 leader01 / Leader@123；管理员 admin / Admin@123。</div>
    </div>
</div>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
