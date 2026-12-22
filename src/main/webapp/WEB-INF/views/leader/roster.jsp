<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="报名名单"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="page-head">
    <div>
        <h1>报名名单与签到表</h1>
        <p class="muted">
            <strong><c:out value="${act.title}"/></strong> · <c:out value="${act.startTimeText}"/> ~ <c:out value="${act.endTimeText}"/>
            · 状态：<span class="badge status-${act.statusName}"><c:out value="${act.statusLabel}"/></span>
            <c:if test="${act.statusName == 'ARCHIVED'}"> · 已归档，只读</c:if>
        </p>
    </div>
    <div class="head-actions">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/leader/roster?action=export&activityId=${act.activityId}">导出签到表（CSV）</a>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/leader/activities">返回活动列表</a>
    </div>
</section>

<div class="stat-grid">
    <div class="stat-card"><span class="stat-label">已报名（待签到）</span><strong class="stat-value"><c:out value="${counts[0]}"/></strong></div>
    <div class="stat-card stat-ok"><span class="stat-label">已签到</span><strong class="stat-value"><c:out value="${counts[1]}"/></strong></div>
    <div class="stat-card"><span class="stat-label">缺席</span><strong class="stat-value"><c:out value="${counts[2]}"/></strong></div>
    <div class="stat-card"><span class="stat-label">已取消</span><strong class="stat-value"><c:out value="${counts[3]}"/></strong></div>
</div>

<div class="chips">
    <a class="chip ${status == 'ALL' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/roster?activityId=${act.activityId}">全部</a>
    <a class="chip ${status == 'SIGNED' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/roster?activityId=${act.activityId}&status=SIGNED">已报名</a>
    <a class="chip ${status == 'CHECKED_IN' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/roster?activityId=${act.activityId}&status=CHECKED_IN">已签到</a>
    <a class="chip ${status == 'ABSENT' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/roster?activityId=${act.activityId}&status=ABSENT">缺席</a>
    <a class="chip ${status == 'CANCELLED' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/roster?activityId=${act.activityId}&status=CANCELLED">已取消</a>
</div>

<c:choose>
    <c:when test="${empty roster}">
        <div class="empty-state"><h3>当前筛选条件下没有记录</h3></div>
    </c:when>
    <c:otherwise>
        <div class="table-card">
            <table class="data-table">
                <thead>
                <tr><th>学号</th><th>姓名</th><th>报名状态</th><th>报名时间</th><th>取消时间</th><th>签到时间</th><th>签到方式</th><th>操作</th></tr>
                </thead>
                <tbody>
                <c:forEach items="${roster}" var="r">
                    <tr>
                        <td><c:out value="${r.studentUsername}"/></td>
                        <td><c:out value="${r.studentName}"/></td>
                        <td><span class="badge reg-${r.statusName}"><c:out value="${r.statusLabel}"/></span></td>
                        <td class="small"><c:out value="${r.registeredAtText}"/></td>
                        <td class="small"><c:out value="${r.cancelledAtText}"/></td>
                        <td class="small"><c:out value="${r.checkinTimeText}"/></td>
                        <td class="small"><c:out value="${r.methodLabel}"/></td>
                        <td>
                            <c:if test="${r.statusName == 'SIGNED' and (act.statusName == 'PUBLISHED' or act.statusName == 'ENDED')}">
                                <form method="post" action="${pageContext.request.contextPath}/leader/checkin" data-once data-confirm="确认为该学生补签？">
                                    <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                    <input type="hidden" name="action" value="manual">
                                    <input type="hidden" name="activityId" value="${act.activityId}">
                                    <input type="hidden" name="regId" value="${r.regId}">
                                    <button type="submit" class="btn btn-sm btn-outline">补签</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
