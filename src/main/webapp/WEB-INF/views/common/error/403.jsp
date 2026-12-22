<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>403 无权访问 - 青藤社团云</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body class="error-page">
<div class="error-card">
    <div class="error-code">403</div>
    <h1>无权访问该资源</h1>
    <p>当前账号的角色没有访问该页面的权限，或请求来源校验未通过（如表单令牌失效）。</p>
    <div class="error-actions">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/activities">返回活动大厅</a>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/login">重新登录</a>
    </div>
</div>
</body>
</html>
