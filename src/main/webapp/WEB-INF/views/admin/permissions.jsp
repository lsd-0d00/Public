<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="发布权限审核"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="page-head">
    <div>
        <h1>发布权限审核</h1>
        <p class="muted">审核社团提交的发布权限申请；驳回必须填写审核意见。通过后社团方可发布活动，已开通的权限可随时撤销。</p>
    </div>
</section>

<div class="chips">
    <a class="chip ${status == 'ALL' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/permissions?status=ALL">全部申请</a>
    <a class="chip ${status == 'PENDING' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/permissions?status=PENDING">待审核</a>
    <a class="chip ${status == 'APPROVED' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/permissions?status=APPROVED">已通过</a>
    <a class="chip ${status == 'REJECTED' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/permissions?status=REJECTED">已驳回</a>
</div>

<div class="two-col wide-left">
    <section class="card">
        <h2>申请列表</h2>
        <c:choose>
            <c:when test="${empty applies}">
                <p class="muted">当前筛选条件下没有申请记录。</p>
            </c:when>
            <c:otherwise>
                <ul class="apply-list">
                    <c:forEach items="${applies}" var="a">
                        <li class="${not empty detail and detail.applyId == a.applyId ? 'selected' : ''}">
                            <a href="${pageContext.request.contextPath}/admin/permissions?status=${status}&applyId=${a.applyId}">
                                <div class="apply-row">
                                    <strong><c:out value="${a.clubName}"/></strong>
                                    <span class="badge apply-${a.statusName}"><c:out value="${a.statusLabel}"/></span>
                                </div>
                                <div class="muted small">负责人：<c:out value="${a.leaderName}"/> · 提交：<c:out value="${a.appliedAtText}"/></div>
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="card">
        <h2>申请详情</h2>
        <c:choose>
            <c:when test="${empty detail}">
                <p class="muted">请选择左侧的一条申请查看详情。</p>
            </c:when>
            <c:otherwise>
                <dl class="kv-grid kv-compact">
                    <div><dt>社团</dt><dd><c:out value="${detail.clubName}"/></dd></div>
                    <div><dt>负责人</dt><dd><c:out value="${detail.leaderName}"/></dd></div>
                    <div><dt>申请状态</dt><dd><span class="badge apply-${detail.statusName}"><c:out value="${detail.statusLabel}"/></span></dd></div>
                    <div><dt>提交时间</dt><dd><c:out value="${detail.appliedAtText}"/></dd></div>
                    <div class="span-2"><dt>申请说明</dt><dd><c:out value="${detail.applyReason}"/></dd></div>
                    <c:if test="${not empty detail.reviewedAt}">
                        <div><dt>审核时间</dt><dd><c:out value="${detail.reviewedAtText}"/></dd></div>
                        <div><dt>审核人</dt><dd><c:out value="${detail.reviewerName}"/></dd></div>
                        <div class="span-2"><dt>审核意见</dt><dd><c:out value="${detail.reviewComment}"/></dd></div>
                    </c:if>
                </dl>

                <c:choose>
                    <c:when test="${detail.statusName == 'PENDING'}">
                        <form method="post" action="${pageContext.request.contextPath}/admin/permissions" class="form" data-once>
                            <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                            <input type="hidden" name="action" value="review">
                            <input type="hidden" name="applyId" value="${detail.applyId}">
                            <label class="field">审核意见（驳回时必填，通过时可选）
                                <textarea name="comment" rows="3" maxlength="500" placeholder="通过：说明权限范围；驳回：写明需补充的材料或原因"></textarea>
                            </label>
                            <div class="button-row">
                                <button type="submit" name="decision" value="APPROVE" class="btn btn-primary">通过申请</button>
                                <button type="submit" name="decision" value="REJECT" class="btn btn-danger" data-confirm="确认驳回该申请？驳回必须填写审核意见。">驳回申请</button>
                            </div>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <p class="muted small">该申请已处理完毕，不能重复审核。</p>
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<section class="card">
    <h2>已开通发布权限的社团</h2>
    <c:set var="approvedCount" value="0"/>
    <table class="data-table compact-table">
        <thead>
        <tr><th>社团</th><th>负责人</th><th>账号状态</th><th>撤销发布权限</th></tr>
        </thead>
        <tbody>
        <c:forEach items="${clubs}" var="c">
            <c:if test="${c.publishStatusName == 'APPROVED'}">
                <c:set var="approvedCount" value="${approvedCount + 1}"/>
                <tr>
                    <td><strong><c:out value="${c.clubName}"/></strong></td>
                    <td><c:out value="${c.leaderRealName}"/>（<c:out value="${c.leaderUsername}"/>）</td>
                    <td><span class="badge acct-${c.accountStatusName}"><c:out value="${c.accountStatusLabel}"/></span></td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/admin/permissions" class="inline-reason" data-once data-confirm="撤销后该社团将无法再发布新活动，确认撤销？">
                            <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                            <input type="hidden" name="action" value="revoke">
                            <input type="hidden" name="clubId" value="${c.clubId}">
                            <input type="text" name="reason" required minlength="2" maxlength="300" placeholder="撤销理由（必填）">
                            <button type="submit" class="btn btn-sm btn-danger">撤销权限</button>
                        </form>
                    </td>
                </tr>
            </c:if>
        </c:forEach>
        <c:if test="${approvedCount == 0}">
            <tr><td colspan="4" class="muted">当前没有已开通发布权限的社团。</td></tr>
        </c:if>
        </tbody>
    </table>
</section>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
