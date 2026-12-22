<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="社团资料"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="page-head">
    <div>
        <h1>社团资料与发布权限</h1>
        <p class="muted">维护社团基本信息，查看发布权限审核状态；获得管理员审核通过后方可发布活动。</p>
    </div>
    <a class="btn btn-outline" href="${pageContext.request.contextPath}/leader/activities">返回活动管理</a>
</section>

<div class="two-col">
    <section class="card">
        <h2>基本信息</h2>
        <form method="post" action="${pageContext.request.contextPath}/leader/club" class="form" data-once>
            <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
            <input type="hidden" name="action" value="update">
            <label class="field">社团名称
                <input type="text" name="clubName" required minlength="2" maxlength="60"
                       value="<c:out value='${club.clubName}'/>">
                <span class="hint">社团名称全局唯一</span>
            </label>
            <label class="field">社团类别
                <select name="category" required>
                    <c:forEach items="${categories}" var="cat">
                        <option value="${cat}" ${club.category == cat ? 'selected' : ''}>${cat}</option>
                    </c:forEach>
                </select>
            </label>
            <label class="field">社团简介
                <textarea name="description" rows="4" maxlength="500" placeholder="社团方向、常规活动、成员规模等（500 字以内）"><c:out value="${club.description}"/></textarea>
            </label>
            <button type="submit" class="btn btn-primary">保存资料</button>
        </form>
    </section>

    <section class="card">
        <h2>发布权限</h2>
        <p>当前状态：<span class="badge pub-${club.publishStatusName}"><c:out value="${club.publishStatusLabel}"/></span>
            <span class="muted small">（账号状态：<c:out value="${club.accountStatusLabel}"/>）</span></p>

        <c:if test="${not empty latestApply}">
            <div class="apply-box">
                <p class="meta">最近一次申请：<strong><c:out value="${latestApply.statusLabel}"/></strong> · 提交时间 <c:out value="${latestApply.appliedAtText}"/></p>
                <p class="meta">申请说明：<c:out value="${latestApply.applyReason}"/></p>
                <c:if test="${not empty latestApply.reviewedAt}">
                    <p class="meta">审核时间：<c:out value="${latestApply.reviewedAtText}"/> · 审核人：<c:out value="${latestApply.reviewerName}"/></p>
                    <p class="meta">审核意见：<c:out value="${latestApply.reviewComment}"/></p>
                </c:if>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${club.publishStatusName == 'APPROVED'}">
                <div class="alert alert-success">已开通发布权限，可前往“活动管理”新建并发布活动。</div>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/leader/activities?action=edit">新建活动草稿</a>
            </c:when>
            <c:when test="${club.publishStatusName == 'PENDING'}">
                <div class="alert alert-warn">发布权限申请审核中，请耐心等待管理员处理；审核期间不可重复提交。</div>
            </c:when>
            <c:otherwise>
                <c:if test="${club.publishStatusName == 'REJECTED' or club.publishStatusName == 'REVOKED'}">
                    <div class="alert alert-warn">上次申请未通过或被撤销，请根据审核意见补充说明后重新提交。</div>
                </c:if>
                <form method="post" action="${pageContext.request.contextPath}/leader/club" class="form" data-once>
                    <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                    <input type="hidden" name="action" value="apply">
                    <label class="field">申请说明（10-500 字）
                        <textarea name="applyReason" rows="4" required minlength="10" maxlength="500"
                                  placeholder="说明社团规模、活动计划与发布需求，便于管理员审核"><c:out value="${param.applyReason}"/></textarea>
                    </label>
                    <button type="submit" class="btn btn-primary">提交发布权限申请</button>
                </form>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
