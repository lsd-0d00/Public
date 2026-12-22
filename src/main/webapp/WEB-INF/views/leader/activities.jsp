<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="活动管理"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="page-head">
    <div>
        <h1>活动管理</h1>
        <p class="muted">社团：<strong><c:out value="${club.clubName}"/></strong> · 发布权限：<span class="badge pub-${club.publishStatusName}"><c:out value="${club.publishStatusLabel}"/></span></p>
    </div>
    <div class="head-actions">
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/leader/club">社团资料与申请</a>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/leader/activities?action=edit">新建活动草稿</a>
    </div>
</section>

<c:if test="${club.publishStatusName != 'APPROVED'}">
    <div class="alert alert-warn">
        当前社团尚未获得发布权限（状态：<c:out value="${club.publishStatusLabel}"/>），可以创建和编辑草稿，但发布前需先到
        <a href="${pageContext.request.contextPath}/leader/club">社团资料</a> 提交发布权限申请并通过管理员审核。
    </div>
</c:if>

<div class="chips">
    <a class="chip ${status == 'ALL' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/activities">全部</a>
    <a class="chip ${status == 'DRAFT' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/activities?status=DRAFT">草稿</a>
    <a class="chip ${status == 'PUBLISHED' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/activities?status=PUBLISHED">已发布</a>
    <a class="chip ${status == 'ENDED' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/activities?status=ENDED">已结束</a>
    <a class="chip ${status == 'CANCELLED' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/activities?status=CANCELLED">已取消</a>
    <a class="chip ${status == 'ARCHIVED' ? 'active' : ''}" href="${pageContext.request.contextPath}/leader/activities?status=ARCHIVED">已归档</a>
</div>

<c:choose>
    <c:when test="${empty list}">
        <div class="empty-state">
            <h3>还没有活动</h3>
            <p class="muted">点击“新建活动草稿”填写活动时间、地点、名额上限与报名截止时间，发布后学生即可报名。</p>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/leader/activities?action=edit">新建活动草稿</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="table-card">
            <table class="data-table">
                <thead>
                <tr>
                    <th>活动</th>
                    <th>活动时间</th>
                    <th>报名窗口</th>
                    <th>名额 / 签到</th>
                    <th>状态</th>
                    <th>报名状态</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${list}" var="a">
                    <tr>
                        <td>
                            <strong><c:out value="${a.title}"/></strong>
                            <div class="muted small"><c:out value="${a.location}"/> · <c:out value="${a.checkinModeLabel}"/></div>
                            <c:if test="${not empty a.cancelReason}">
                                <div class="small text-danger">取消理由：<c:out value="${a.cancelReason}"/></div>
                            </c:if>
                        </td>
                        <td class="small">
                            <c:out value="${a.startTimeText}"/><br><span class="muted">至</span> <c:out value="${a.endTimeText}"/>
                        </td>
                        <td class="small">
                            <c:out value="${a.regStartText}"/><br><span class="muted">至</span> <c:out value="${a.regEndText}"/>
                        </td>
                        <td class="small">
                            <strong><c:out value="${a.registeredCount}"/></strong> / <c:out value="${a.capacity}"/> 人
                            <div class="progress progress-sm"><span style="width:${a.progressPercent}%"></span></div>
                            <span class="muted">已签到 <c:out value="${a.checkedInCount}"/> 人</span>
                        </td>
                        <td><span class="badge status-${a.statusName}"><c:out value="${a.statusLabel}"/></span></td>
                        <td><span class="badge state-${a.regStateName}"><c:out value="${a.regStateLabel}"/></span></td>
                        <td class="actions-cell">
                            <c:if test="${a.statusName == 'DRAFT'}">
                                <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/leader/activities?action=edit&id=${a.activityId}">编辑</a>
                                <form method="post" action="${pageContext.request.contextPath}/leader/activities" data-once data-confirm="发布后学生即可看到并报名，确认发布？">
                                    <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                    <input type="hidden" name="action" value="publish">
                                    <input type="hidden" name="id" value="${a.activityId}">
                                    <button type="submit" class="btn btn-sm btn-primary">发布</button>
                                </form>
                            </c:if>
                            <c:if test="${a.statusName == 'PUBLISHED'}">
                                <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/leader/checkin?activityId=${a.activityId}">签到管理</a>
                                <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/leader/roster?activityId=${a.activityId}">报名名单</a>
                                <form method="post" action="${pageContext.request.contextPath}/leader/activities" class="inline-reason" data-once data-confirm="取消后活动将不再展示给学生，确认取消？">
                                    <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                    <input type="hidden" name="action" value="cancel">
                                    <input type="hidden" name="id" value="${a.activityId}">
                                    <input type="text" name="reason" required minlength="2" maxlength="300" placeholder="取消理由（必填）">
                                    <button type="submit" class="btn btn-sm btn-danger">取消</button>
                                </form>
                            </c:if>
                            <c:if test="${a.statusName == 'ENDED'}">
                                <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/leader/checkin?activityId=${a.activityId}">签到管理</a>
                                <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/leader/roster?activityId=${a.activityId}">报名名单</a>
                                <form method="post" action="${pageContext.request.contextPath}/leader/activities" data-once data-confirm="归档后名单与签到结果只读，确认归档？">
                                    <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                    <input type="hidden" name="action" value="archive">
                                    <input type="hidden" name="id" value="${a.activityId}">
                                    <button type="submit" class="btn btn-sm btn-outline">归档</button>
                                </form>
                            </c:if>
                            <c:if test="${a.statusName == 'CANCELLED'}">
                                <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/leader/roster?activityId=${a.activityId}">报名名单</a>
                                <form method="post" action="${pageContext.request.contextPath}/leader/activities" data-once data-confirm="归档后活动只读，确认归档？">
                                    <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                    <input type="hidden" name="action" value="archive">
                                    <input type="hidden" name="id" value="${a.activityId}">
                                    <button type="submit" class="btn btn-sm btn-outline">归档</button>
                                </form>
                            </c:if>
                            <c:if test="${a.statusName == 'ARCHIVED'}">
                                <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/leader/roster?activityId=${a.activityId}">报名名单</a>
                                <span class="muted small">已归档，只读</span>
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
