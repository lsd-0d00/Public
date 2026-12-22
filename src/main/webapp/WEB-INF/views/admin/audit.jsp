<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="审计日志"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="page-head">
    <div>
        <h1>审计日志</h1>
        <p class="muted">记录登录、申请审核、活动发布/取消/归档、签到开启与补签、导出签到表、社团账号启停与密码重置等关键操作，只读不可修改。</p>
    </div>
</section>

<form class="filter-bar" method="get" action="${pageContext.request.contextPath}/admin/audit">
    <select name="action">
        <option value="">全部动作</option>
        <c:forEach items="${actions}" var="act">
            <option value="${act}" ${filterAction == act ? 'selected' : ''}>${act}</option>
        </c:forEach>
    </select>
    <input type="text" name="operator" maxlength="20" placeholder="操作人账号或姓名" value="<c:out value='${filterOperator}'/>">
    <label class="date-label">从 <input type="date" name="from" value="<c:out value='${fromStr}'/>"></label>
    <label class="date-label">到 <input type="date" name="to" value="<c:out value='${toStr}'/>"></label>
    <button type="submit" class="btn btn-primary">查询</button>
    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/audit">重置</a>
</form>

<p class="muted small">共 <strong><c:out value="${total}"/></strong> 条记录，当前第 <c:out value="${page}"/> / <c:out value="${pages}"/> 页。</p>

<c:choose>
    <c:when test="${empty logs}">
        <div class="empty-state"><h3>没有符合条件的日志</h3></div>
    </c:when>
    <c:otherwise>
        <div class="table-card">
            <table class="data-table">
                <thead>
                <tr><th>时间</th><th>操作人</th><th>角色</th><th>动作</th><th>对象</th><th>详情</th><th>IP</th></tr>
                </thead>
                <tbody>
                <c:forEach items="${logs}" var="l">
                    <tr>
                        <td class="small nowrap"><c:out value="${l.createdAtText}"/></td>
                        <td class="small"><c:out value="${l.operatorDisplay}"/></td>
                        <td class="small"><c:out value="${l.roleLabel}"/></td>
                        <td class="small"><code><c:out value="${l.action}"/></code></td>
                        <td class="small">
                            <c:out value="${l.targetType}"/><c:if test="${not empty l.targetId}">#<c:out value="${l.targetId}"/></c:if>
                        </td>
                        <td class="small"><c:out value="${l.detail}"/></td>
                        <td class="small"><c:out value="${l.ip}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <div class="pager">
            <c:if test="${page > 1}">
                <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/admin/audit?action=${filterAction}&operator=${filterOperator}&from=${fromStr}&to=${toStr}&page=${page - 1}">上一页</a>
            </c:if>
            <span class="muted">第 ${page} / ${pages} 页</span>
            <c:if test="${page < pages}">
                <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/admin/audit?action=${filterAction}&operator=${filterOperator}&from=${fromStr}&to=${toStr}&page=${page + 1}">下一页</a>
            </c:if>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
