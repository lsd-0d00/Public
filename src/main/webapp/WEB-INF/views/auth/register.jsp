<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="学生注册"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<div class="auth-wrap">
    <div class="card auth-card">
        <h1>学生注册</h1>
        <p class="muted">注册后以普通学生身份登录，可浏览活动、报名并与签到。负责人账号由管理员统一创建。</p>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/register" class="form" data-once>
            <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
            <label class="field">学号 / 账号
                <input type="text" id="regUsername" name="username" required maxlength="20" pattern="[A-Za-z0-9_]{4,20}"
                       placeholder="4-20 位字母、数字或下划线" value="<c:out value='${username}'/>">
            </label>
            <label class="field">真实姓名
                <input type="text" name="realName" required maxlength="20" placeholder="用于签到名单展示"
                       value="<c:out value='${realName}'/>">
            </label>
            <label class="field">密码
                <input type="password" id="regPassword" name="password" required minlength="8" maxlength="32"
                       placeholder="8-32 位，同时包含字母和数字" autocomplete="new-password">
            </label>
            <label class="field">确认密码
                <input type="password" id="regConfirm" name="confirmPassword" required minlength="8" maxlength="32"
                       placeholder="请再次输入密码" autocomplete="new-password">
            </label>
            <button type="submit" class="btn btn-primary btn-block">注册</button>
        </form>
        <p class="auth-tip">已有账号？<a href="${pageContext.request.contextPath}/login">返回登录</a></p>
    </div>
</div>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
