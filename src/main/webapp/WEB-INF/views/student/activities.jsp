<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="活动大厅"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="page-head">
    <div>
        <h1>活动大厅</h1>
        <p class="muted">发现社团活动，查看报名窗口与剩余名额，满额后报名自动关闭。</p>
    </div>
    <c:if test="${sessionScope.loginUser.roleName == 'STUDENT'}">
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/student/registrations">我的报名</a>
    </c:if>
</section>

<form class="filter-bar" method="get" action="${pageContext.request.contextPath}/activities">
    <input type="hidden" name="state" value="${fn:escapeXml(state)}">
    <input type="text" name="keyword" value="${fn:escapeXml(keyword)}" maxlength="50" placeholder="搜索活动名称、地点或社团">
    <select name="category">
        <option value="">全部类别</option>
        <c:forEach items="${['学术科技','文化艺术','体育竞技','志愿公益','创新创业']}" var="cat">
            <option value="${cat}" ${category == cat ? 'selected' : ''}>${cat}</option>
        </c:forEach>
    </select>
    <button type="submit" class="btn btn-primary">搜索</button>
    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/activities">重置</a>
</form>

<div class="chips" role="tablist">
    <a class="chip ${state == 'ALL' ? 'active' : ''}" href="${pageContext.request.contextPath}/activities?state=ALL&keyword=${fn:escapeXml(keyword)}&category=${fn:escapeXml(category)}">全部</a>
    <a class="chip ${state == 'OPEN' ? 'active' : ''}" href="${pageContext.request.contextPath}/activities?state=OPEN&keyword=${fn:escapeXml(keyword)}&category=${fn:escapeXml(category)}">报名中</a>
    <a class="chip ${state == 'UPCOMING' ? 'active' : ''}" href="${pageContext.request.contextPath}/activities?state=UPCOMING&keyword=${fn:escapeXml(keyword)}&category=${fn:escapeXml(category)}">未开始</a>
    <a class="chip ${state == 'FULL' ? 'active' : ''}" href="${pageContext.request.contextPath}/activities?state=FULL&keyword=${fn:escapeXml(keyword)}&category=${fn:escapeXml(category)}">名额已满</a>
    <a class="chip ${state == 'CLOSED' ? 'active' : ''}" href="${pageContext.request.contextPath}/activities?state=CLOSED&keyword=${fn:escapeXml(keyword)}&category=${fn:escapeXml(category)}">已截止</a>
    <a class="chip ${state == 'ENDED' ? 'active' : ''}" href="${pageContext.request.contextPath}/activities?state=ENDED&keyword=${fn:escapeXml(keyword)}&category=${fn:escapeXml(category)}">已结束</a>
</div>

<c:choose>
    <c:when test="${empty list}">
        <div class="empty-state">
            <h3>暂时没有符合条件的活动</h3>
            <p class="muted">可以尝试更换关键词、类别或状态筛选。</p>
        </div>
    </c:when>
    <c:otherwise>
        <div class="card-grid">
            <c:forEach items="${list}" var="a">
                <article class="activity-card">
                    <div class="card-top">
                        <span class="tag"><c:out value="${a.clubName}"/></span>
                        <span class="badge state-${a.regStateName}"><c:out value="${a.regStateLabel}"/></span>
                    </div>
                    <h3 class="card-title">
                        <a href="${pageContext.request.contextPath}/activities?action=detail&id=${a.activityId}"><c:out value="${a.title}"/></a>
                    </h3>
                    <p class="meta">地点：<c:out value="${a.location}"/></p>
                    <p class="meta">时间：<c:out value="${a.startTimeText}"/> ~ <c:out value="${a.endTimeText}"/></p>
                    <p class="meta">报名截止：<c:out value="${a.regEndText}"/> · <c:out value="${a.checkinModeLabel}"/></p>
                    <div class="progress" aria-label="报名进度">
                        <span style="width:${a.progressPercent}%"></span>
                    </div>
                    <p class="meta small">已报名 <strong><c:out value="${a.registeredCount}"/></strong> / <c:out value="${a.capacity}"/>，剩余 <c:out value="${a.seatLeft}"/> 个名额</p>
                    <a class="btn btn-outline btn-block" href="${pageContext.request.contextPath}/activities?action=detail&id=${a.activityId}">查看详情</a>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
