<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${param.pageTitle}"/> - 青藤社团云</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <a class="brand" href="${pageContext.request.contextPath}/activities"><span class="brand-mark">青</span>青藤社团云</a>
        <nav class="nav">
            <c:choose>
                <c:when test="${sessionScope.loginUser.roleName == 'STUDENT'}">
                    <a class="nav-link" href="${pageContext.request.contextPath}/activities">活动大厅</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/student/registrations">我的报名</a>
                </c:when>
                <c:when test="${sessionScope.loginUser.roleName == 'LEADER'}">
                    <a class="nav-link" href="${pageContext.request.contextPath}/leader/activities">活动管理</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/leader/club">社团资料</a>
                </c:when>
                <c:when test="${sessionScope.loginUser.roleName == 'ADMIN'}">
                    <a class="nav-link" href="${pageContext.request.contextPath}/admin/clubs">社团账号</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/admin/permissions">发布权限</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/admin/audit">审计日志</a>
                </c:when>
                <c:otherwise>
                    <a class="nav-link" href="${pageContext.request.contextPath}/login">登录</a>
                    <a class="nav-link" href="${pageContext.request.contextPath}/register">学生注册</a>
                </c:otherwise>
            </c:choose>
        </nav>
        <div class="userbox">
            <c:choose>
                <c:when test="${not empty sessionScope.loginUser}">
                    <span class="user-name"><c:out value="${sessionScope.loginUser.realName}"/><span class="role-tag"><c:out value="${sessionScope.loginUser.roleLabel}"/></span></span>
                    <form method="post" action="${pageContext.request.contextPath}/logout" class="inline-form">
                        <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                        <button type="submit" class="btn btn-ghost btn-sm">退出</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/login">登录</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
<main class="container">
<c:if test="${not empty sessionScope.flashMessage}">
    <div class="alert ${sessionScope.flashType == 'error' ? 'alert-error' : 'alert-success'}">
        <c:out value="${sessionScope.flashMessage}"/>
    </div>
    <c:remove var="flashMessage" scope="session"/>
    <c:remove var="flashType" scope="session"/>
</c:if>
