<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${act.title}"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="detail-layout">
    <section class="card detail-main">
        <div class="card-top">
            <span class="tag"><c:out value="${act.clubName}"/></span>
            <span class="badge state-${act.regStateName}"><c:out value="${act.regStateLabel}"/></span>
        </div>
        <h1><c:out value="${act.title}"/></h1>
        <p class="detail-desc"><c:out value="${act.description}"/></p>

        <dl class="kv-grid">
            <div><dt>活动时间</dt><dd><c:out value="${act.startTimeText}"/> ~ <c:out value="${act.endTimeText}"/></dd></div>
            <div><dt>活动地点</dt><dd><c:out value="${act.location}"/></dd></div>
            <div><dt>报名开始</dt><dd><c:out value="${act.regStartText}"/></dd></div>
            <div><dt>报名截止</dt><dd><c:out value="${act.regEndText}"/></dd></div>
            <div><dt>名额</dt><dd>上限 <c:out value="${act.capacity}"/> 人，已报名 <c:out value="${act.registeredCount}"/> 人，剩余 <c:out value="${act.seatLeft}"/> 人</dd></div>
            <div><dt>签到方式</dt><dd><c:out value="${act.checkinModeLabel}"/></dd></div>
        </dl>

        <div class="progress progress-lg"><span style="width:${act.progressPercent}%"></span></div>
        <p class="muted small">名额已满时报名自动关闭；取消报名仅在报名截止前开放，取消后名额立即释放。</p>
    </section>

    <aside class="card side-card">
        <h2>报名与签到</h2>
        <c:choose>
            <c:when test="${empty sessionScope.loginUser}">
                <p class="muted">请先登录后报名。</p>
                <a class="btn btn-primary btn-block" href="${pageContext.request.contextPath}/login?redirect=%2Factivities%3Faction%3Ddetail%26id%3D${act.activityId}">去登录</a>
            </c:when>
            <c:when test="${sessionScope.loginUser.roleName != 'STUDENT'}">
                <p class="muted">当前账号为<c:out value="${sessionScope.loginUser.roleLabel}"/>，仅普通学生账号可以报名。</p>
            </c:when>
            <c:otherwise>
                <c:choose>
                    <c:when test="${empty myReg or myReg.statusName == 'CANCELLED'}">
                        <p class="muted">你尚未报名该活动，当前状态：<strong><c:out value="${act.regStateLabel}"/></strong></p>
                        <c:choose>
                            <c:when test="${act.regStateName == 'OPEN'}">
                                <form method="post" action="${pageContext.request.contextPath}/student/registrations" data-once>
                                    <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                    <input type="hidden" name="action" value="register">
                                    <input type="hidden" name="activityId" value="${act.activityId}">
                                    <input type="hidden" name="back" value="/activities?action=detail&id=${act.activityId}">
                                    <button type="submit" class="btn btn-primary btn-block">立即报名</button>
                                </form>
                            </c:when>
                            <c:when test="${act.regStateName == 'FULL'}">
                                <button type="button" class="btn btn-disabled btn-block" disabled>名额已满，报名已关闭</button>
                            </c:when>
                            <c:when test="${act.regStateName == 'UPCOMING'}">
                                <button type="button" class="btn btn-disabled btn-block" disabled>报名尚未开始</button>
                            </c:when>
                            <c:otherwise>
                                <button type="button" class="btn btn-disabled btn-block" disabled>报名已截止</button>
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:otherwise>
                        <p>你的报名状态：<span class="badge reg-${myReg.statusName}"><c:out value="${myReg.statusLabel}"/></span></p>
                        <p class="meta">报名时间：<c:out value="${myReg.registeredAtText}"/></p>
                        <c:if test="${not empty myReg.checkinTime}">
                            <p class="meta">签到时间：<c:out value="${myReg.checkinTimeText}"/>（<c:out value="${myReg.methodLabel}"/>）</p>
                        </c:if>
                        <c:if test="${myReg.statusName == 'SIGNED'}">
                            <a class="btn btn-primary btn-block" href="${pageContext.request.contextPath}/student/checkin?activityId=${act.activityId}">进入签到页</a>
                            <form method="post" action="${pageContext.request.contextPath}/student/registrations" data-once data-confirm="确认取消报名并释放名额？">
                                <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                <input type="hidden" name="action" value="cancel">
                                <input type="hidden" name="activityId" value="${act.activityId}">
                                <input type="hidden" name="back" value="/activities?action=detail&id=${act.activityId}">
                                <button type="submit" class="btn btn-outline btn-block">取消报名</button>
                            </form>
                            <p class="muted small">仅报名截止前可取消；取消后可在报名窗口内重新报名。</p>
                        </c:if>
                        <c:if test="${myReg.statusName == 'CHECKED_IN'}">
                            <a class="btn btn-outline btn-block" href="${pageContext.request.contextPath}/student/checkin?activityId=${act.activityId}">查看签到记录</a>
                        </c:if>
                        <c:if test="${myReg.statusName == 'ABSENT'}">
                            <p class="muted small">活动结束时仍未签到，已记为缺席。如确已到场，请联系负责人补签。</p>
                        </c:if>
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>
        <a class="link-back" href="${pageContext.request.contextPath}/activities">← 返回活动大厅</a>
    </aside>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
