<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>500 系统繁忙 - 青藤社团云</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
</head>
<body class="error-page">
<div class="error-card">
    <div class="error-code">500</div>
    <h1>系统开小差了，请稍后重试</h1>
    <p>服务器处理请求时发生异常。为了安全，页面不展示异常堆栈与 SQL 细节；详细日志已记录在 Tomcat 日志中。</p>
    <div class="error-actions">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/activities">返回活动大厅</a>
    </div>
</div>
</body>
</html>
