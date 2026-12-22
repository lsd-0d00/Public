<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="签到管理"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="page-head">
    <div>
        <h1>签到管理</h1>
        <p class="muted">
            <strong><c:out value="${act.title}"/></strong>
            · <c:out value="${act.startTimeText}"/> ~ <c:out value="${act.endTimeText}"/> · <c:out value="${act.location}"/>
            · <span class="badge status-${act.statusName}"><c:out value="${act.statusLabel}"/></span>
        </p>
    </div>
    <div class="head-actions">
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/leader/roster?activityId=${act.activityId}">完整名单与导出</a>
        <a class="btn btn-ghost" href="${pageContext.request.contextPath}/leader/activities">返回活动列表</a>
    </div>
</section>

<div class="stat-grid">
    <div class="stat-card"><span class="stat-label">名额上限</span><strong class="stat-value"><c:out value="${act.capacity}"/></strong></div>
    <div class="stat-card"><span class="stat-label">已报名（待签到）</span><strong class="stat-value"><c:out value="${counts[0]}"/></strong></div>
    <div class="stat-card stat-ok"><span class="stat-label">已签到</span><strong class="stat-value"><c:out value="${counts[1]}"/></strong></div>
    <div class="stat-card"><span class="stat-label">缺席</span><strong class="stat-value"><c:out value="${counts[2]}"/></strong></div>
    <div class="stat-card"><span class="stat-label">已取消报名</span><strong class="stat-value"><c:out value="${counts[3]}"/></strong></div>
</div>

<div class="checkin-layout">
    <section class="card">
        <h2>签到会话</h2>
        <c:choose>
            <c:when test="${act.statusName != 'PUBLISHED' and act.statusName != 'ENDED'}">
                <div class="alert alert-warn">当前活动状态为“<c:out value="${act.statusLabel}"/>”，不能开启或刷新签到。${act.statusName == 'ENDED' ? '未签到学生仍可在下方补签，归档后只读。' : ''}</div>
            </c:when>
            <c:when test="${act.statusName == 'ENDED'}">
                <div class="alert alert-warn">活动已结束，签到会话已关闭；未签到学生当前为“已报名”，可在下方名单中补签（归档前有效）。</div>
            </c:when>
            <c:when test="${not empty cs and cs.status == 'OPEN'}">
                <p>签到进行中（<c:out value="${act.checkinModeLabel}"/>）· 本次开启时间：<c:out value="${cs.openedAtText}"/></p>
                <c:choose>
                    <c:when test="${act.checkinMode == 'CODE'}">
                        <div class="code-panel">
                            <div class="code-label">当前签到码（仅本页负责人可见）</div>
                            <c:choose>
                                <c:when test="${not empty code}">
                                    <div class="code-digits" id="checkinCode"><c:out value="${code}"/></div>
                                </c:when>
                                <c:otherwise>
                                    <div class="code-missing">签到码未在本页面生成或已过期，请点击“刷新签到码”重新生成</div>
                                </c:otherwise>
                            </c:choose>
                            <c:if test="${not empty expireMillis}">
                                <p class="countdown" data-expire="${expireMillis}" data-server-now="${nowMillis}">
                                    当前签到码剩余有效期：<strong class="countdown-value">--</strong> 秒
                                </p>
                            </c:if>
                            <p class="muted small">签到码每 2 分钟失效，刷新后旧码立即失效；请勿将签到码提前发送给学生。</p>
                        </div>
                        <div class="button-row">
                            <form method="post" action="${pageContext.request.contextPath}/leader/checkin" data-once>
                                <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                <input type="hidden" name="action" value="refresh">
                                <input type="hidden" name="activityId" value="${act.activityId}">
                                <button type="submit" class="btn btn-primary">刷新签到码</button>
                            </form>
                            <form method="post" action="${pageContext.request.contextPath}/leader/checkin" data-once data-confirm="关闭后学生将无法继续签到，确认关闭？">
                                <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                <input type="hidden" name="action" value="close">
                                <input type="hidden" name="activityId" value="${act.activityId}">
                                <button type="submit" class="btn btn-danger">关闭签到</button>
                            </form>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="code-panel">
                            <div class="code-label">表单签到进行中</div>
                            <p>学生可在“我的报名 → 去签到”中确认到场，系统记录签到时间与方式“表单签到”。</p>
                        </div>
                        <div class="button-row">
                            <form method="post" action="${pageContext.request.contextPath}/leader/checkin" data-once data-confirm="关闭后学生将无法继续签到，确认关闭？">
                                <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                <input type="hidden" name="action" value="close">
                                <input type="hidden" name="activityId" value="${act.activityId}">
                                <button type="submit" class="btn btn-danger">关闭签到</button>
                            </form>
                        </div>
                    </c:otherwise>
                </c:choose>
            </c:when>
            <c:otherwise>
                <p class="muted">签到会话尚未开启。活动开始前 30 分钟至活动结束期间可以开启签到，学生仅能在开启后由本人签到。</p>
                <form method="post" action="${pageContext.request.contextPath}/leader/checkin" data-once>
                    <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                    <input type="hidden" name="action" value="open">
                    <input type="hidden" name="activityId" value="${act.activityId}">
                    <button type="submit" class="btn btn-primary btn-lg">开启签到</button>
                </form>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="card">
        <h2>名单与补签 <span class="muted small">（共 ${counts[0] + counts[1] + counts[2]} 条有效报名）</span></h2>
        <c:choose>
            <c:when test="${empty roster}">
                <p class="muted">暂无学生报名该活动。</p>
            </c:when>
            <c:otherwise>
                <table class="data-table compact-table">
                    <thead>
                    <tr><th>学号</th><th>姓名</th><th>状态</th><th>签到时间 / 方式</th><th>操作</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${roster}" var="r">
                        <tr>
                            <td><c:out value="${r.studentUsername}"/></td>
                            <td><c:out value="${r.studentName}"/></td>
                            <td><span class="badge reg-${r.statusName}"><c:out value="${r.statusLabel}"/></span></td>
                            <td class="small">
                                <c:choose>
                                    <c:when test="${not empty r.checkinTime}">
                                        <c:out value="${r.checkinTimeText}"/><br><span class="muted"><c:out value="${r.methodLabel}"/></span>
                                    </c:when>
                                    <c:otherwise><span class="muted">—</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:if test="${r.statusName == 'SIGNED' and act.statusName != 'ARCHIVED' and act.statusName != 'CANCELLED'}">
                                    <form method="post" action="${pageContext.request.contextPath}/leader/checkin" data-once data-confirm="确认为该学生补签？将记为负责人补签。">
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
            </c:otherwise>
        </c:choose>
    </section>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
