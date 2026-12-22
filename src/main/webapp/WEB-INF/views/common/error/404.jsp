<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>404 页面不存在 - 青藤社团云</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body class="error-page">
<div class="error-card">
    <div class="error-code">404</div>
    <h1>页面或活动不存在</h1>
    <p>您访问的活动可能已下架、尚未发布，或者链接地址有误。</p>
    <div class="error-actions">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/activities">返回活动大厅</a>
    </div>
</div>
</body>
</html>
