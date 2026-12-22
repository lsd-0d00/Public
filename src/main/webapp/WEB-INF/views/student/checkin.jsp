<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="活动签到"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="checkin-layout">
    <section class="card">
        <div class="card-top">
            <span class="tag"><c:out value="${act.clubName}"/></span>
            <span class="badge state-${act.regStateName}"><c:out value="${act.regStateLabel}"/></span>
        </div>
        <h1><c:out value="${act.title}"/></h1>
        <dl class="kv-grid kv-compact">
            <div><dt>活动时间</dt><dd><c:out value="${act.startTimeText}"/> ~ <c:out value="${act.endTimeText}"/></dd></div>
            <div><dt>活动地点</dt><dd><c:out value="${act.location}"/></dd></div>
            <div><dt>签到方式</dt><dd><c:out value="${act.checkinModeLabel}"/></dd></div>
            <div><dt>我的状态</dt><dd>
                <c:choose>
                    <c:when test="${empty reg}"><span class="badge">无报名记录</span></c:when>
                    <c:otherwise><span class="badge reg-${reg.statusName}"><c:out value="${reg.statusLabel}"/></span></c:otherwise>
                </c:choose>
            </dd></div>
        </dl>
        <c:if test="${not empty reg}">
            <p class="meta">报名时间：<c:out value="${reg.registeredAtText}"/></p>
        </c:if>
        <a class="link-back" href="${pageContext.request.contextPath}/student/registrations">← 返回我的报名</a>
    </section>

    <section class="card">
        <h2>签到操作</h2>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <c:choose>
            <c:when test="${empty reg}">
                <div class="alert alert-error">未找到你与该活动的有效报名记录，不能签到。</div>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/activities">去活动大厅报名</a>
            </c:when>
            <c:when test="${reg.statusName == 'CHECKED_IN'}">
                <div class="success-panel">
                    <div class="success-icon">✓</div>
                    <h3>已完成签到</h3>
                    <p>签到时间：<strong><c:out value="${reg.checkinTimeText}"/></strong></p>
                    <p>签到方式：<c:out value="${reg.methodLabel}"/></p>
                </div>
                <p class="muted small">已签到记录不能重复签到；如需修正请联系活动负责人。</p>
            </c:when>
            <c:when test="${reg.statusName == 'CANCELLED'}">
                <div class="alert alert-warn">你已取消该活动的报名，不能签到。在报名窗口内可回到活动详情重新报名。</div>
                <a class="btn btn-outline" href="${pageContext.request.contextPath}/activities?action=detail&id=${act.activityId}">返回活动详情</a>
            </c:when>
            <c:when test="${reg.statusName == 'ABSENT'}">
                <div class="alert alert-warn">活动结束时你仍未签到，当前记录为“缺席”。如确已到场，请联系负责人补签。</div>
            </c:when>
            <c:when test="${act.statusName != 'PUBLISHED'}">
                <div class="alert alert-warn">活动当前状态为“<c:out value="${act.statusLabel}"/>”，签到通道已关闭。</div>
            </c:when>
            <c:when test="${empty cs or cs.status != 'OPEN'}">
                <div class="alert alert-warn">签到尚未开启或已关闭，请等待负责人在现场开启签到。</div>
                <p class="muted small">签到仅在负责人开启签到会话后开放，且在活动开始前 30 分钟至活动结束期间有效。</p>
            </c:when>
            <c:when test="${not canCheckin}">
                <div class="alert alert-warn">当前不在签到时段内（活动开始前 30 分钟至活动结束）。</div>
            </c:when>
            <c:otherwise>
                <c:choose>
                    <c:when test="${act.checkinMode == 'FORM'}">
                        <p class="muted">本活动采用表单签到：确认你已到达活动现场后点击下方按钮完成签到。</p>
                        <form method="post" action="${pageContext.request.contextPath}/student/checkin" data-once data-confirm="确认已完成现场签到？">
                            <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                            <input type="hidden" name="activityId" value="${act.activityId}">
                            <button type="submit" class="btn btn-primary btn-block btn-lg">确认签到</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <p class="muted">请输入负责人现场展示的 6 位签到码。签到码每 2 分钟刷新一次，仅当前显示的有效。</p>
                        <form method="post" action="${pageContext.request.contextPath}/student/checkin" class="code-form" data-once>
                            <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                            <input type="hidden" name="activityId" value="${act.activityId}">
                            <input type="text" name="code" class="code-input" required inputmode="numeric" pattern="\d{6}"
                                   maxlength="6" autocomplete="off" placeholder="______" aria-label="6 位签到码">
                            <button type="submit" class="btn btn-primary btn-lg">提交签到</button>
                        </form>
                        <c:if test="${not empty expireMillis}">
                            <p class="countdown" data-expire="${expireMillis}" data-server-now="${nowMillis}">
                                当前签到码有效期剩余：<strong class="countdown-value">--</strong> 秒
                            </p>
                        </c:if>
                        <p class="muted small">页面倒计时仅作提示，签到码是否有效、是否过期、是否已签到均以服务端校验为准。</p>
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
