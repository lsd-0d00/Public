<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="我的报名"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="page-head">
    <div>
        <h1>我的报名</h1>
        <p class="muted">查看报名状态、取消报名或进入签到页。状态由服务端判定：已报名 / 已签到 / 缺席 / 已取消。</p>
    </div>
    <a class="btn btn-outline" href="${pageContext.request.contextPath}/activities">去活动大厅</a>
</section>

<c:choose>
    <c:when test="${empty list}">
        <div class="empty-state">
            <h3>你还没有报名记录</h3>
            <p class="muted">去活动大厅看看正在报名的社团活动吧。</p>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/activities">浏览活动</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="table-card">
            <table class="data-table">
                <thead>
                <tr>
                    <th>活动</th>
                    <th>社团</th>
                    <th>时间 / 地点</th>
                    <th>报名状态</th>
                    <th>报名时间</th>
                    <th>签到时间</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${list}" var="r">
                    <tr>
                        <td>
                            <c:choose>
                                <c:when test="${r.activityStatusName == 'PUBLISHED'}">
                                    <a href="${pageContext.request.contextPath}/activities?action=detail&id=${r.activityId}"><strong><c:out value="${r.activityTitle}"/></strong></a>
                                </c:when>
                                <c:otherwise>
                                    <strong><c:out value="${r.activityTitle}"/></strong>
                                    <span class="muted small">（<c:out value="${r.activityStatusLabel}"/>）</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td><c:out value="${r.clubName}"/></td>
                        <td>
                            <div class="small"><c:out value="${r.startTimeText}"/></div>
                            <div class="muted small"><c:out value="${r.activityLocation}"/></div>
                        </td>
                        <td><span class="badge reg-${r.statusName}"><c:out value="${r.statusLabel}"/></span></td>
                        <td class="small"><c:out value="${r.registeredAtText}"/></td>
                        <td class="small">
                            <c:choose>
                                <c:when test="${not empty r.checkinTime}">
                                    <c:out value="${r.checkinTimeText}"/><br><span class="muted"><c:out value="${r.methodLabel}"/></span>
                                </c:when>
                                <c:otherwise><span class="muted">—</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td class="actions-cell">
                            <c:if test="${r.statusName == 'SIGNED' or r.statusName == 'CHECKED_IN'}">
                                <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/student/checkin?activityId=${r.activityId}">
                                    <c:out value="${r.statusName == 'SIGNED' ? '去签到' : '查看签到'}"/>
                                </a>
                            </c:if>
                            <c:if test="${r.statusName == 'SIGNED' and r.activityStatusName == 'PUBLISHED'}">
                                <form method="post" action="${pageContext.request.contextPath}/student/registrations" data-once data-confirm="确认取消报名并释放名额？">
                                    <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                    <input type="hidden" name="action" value="cancel">
                                    <input type="hidden" name="activityId" value="${r.activityId}">
                                    <input type="hidden" name="back" value="/student/registrations">
                                    <button type="submit" class="btn btn-sm btn-outline">取消报名</button>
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
