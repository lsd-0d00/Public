<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="社团账号管理"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="page-head">
    <div>
        <h1>社团账号管理</h1>
        <p class="muted">新建社团时同时创建负责人登录账号；可停用/启用社团账号（停用后负责人被强制下线），或重置登录密码。</p>
    </div>
</section>

<div class="card form-card">
    <h2>新建社团与负责人账号</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/clubs" class="form grid-form" data-once>
        <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
        <input type="hidden" name="action" value="create">
        <label class="field">社团名称
            <input type="text" name="clubName" required minlength="2" maxlength="60" placeholder="例如：程序设计协会">
        </label>
        <label class="field">社团类别
            <select name="category" required>
                <c:forEach items="${categories}" var="cat">
                    <option value="${cat}">${cat}</option>
                </c:forEach>
            </select>
        </label>
        <label class="field span-2">社团简介
            <input type="text" name="description" maxlength="500" placeholder="社团方向与常规活动（选填，500 字以内）">
        </label>
        <label class="field">负责人账号
            <input type="text" name="leaderUsername" required maxlength="20" pattern="[A-Za-z0-9_]{4,20}"
                   placeholder="4-20 位字母、数字或下划线">
        </label>
        <label class="field">负责人姓名
            <input type="text" name="leaderRealName" required minlength="2" maxlength="20" placeholder="真实姓名">
        </label>
        <label class="field">初始密码
            <input type="password" name="password" required minlength="8" maxlength="32"
                   placeholder="8-32 位，同时包含字母和数字" autocomplete="new-password">
        </label>
        <label class="field">确认初始密码
            <input type="password" name="confirmPassword" required minlength="8" maxlength="32"
                   placeholder="请再次输入初始密码" autocomplete="new-password">
        </label>
        <div class="form-actions span-2">
            <button type="submit" class="btn btn-primary">创建社团与账号</button>
        </div>
    </form>
</div>

<div class="table-card">
    <table class="data-table">
        <thead>
        <tr>
            <th>社团</th>
            <th>负责人账号</th>
            <th>账号状态</th>
            <th>发布权限</th>
            <th>最近登录</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${clubs}" var="c">
            <tr>
                <td>
                    <strong><c:out value="${c.clubName}"/></strong>
                    <div class="muted small"><c:out value="${c.category}"/> · 建于 <c:out value="${c.createdAtText}"/></div>
                    <c:if test="${not empty c.description}">
                        <div class="muted small"><c:out value="${c.description}"/></div>
                    </c:if>
                </td>
                <td>
                    <strong><c:out value="${c.leaderUsername}"/></strong>
                    <div class="muted small"><c:out value="${c.leaderRealName}"/>（负责人账号：<c:out value="${c.leaderStatusLabel}"/>）</div>
                </td>
                <td><span class="badge acct-${c.accountStatusName}"><c:out value="${c.accountStatusLabel}"/></span></td>
                <td><span class="badge pub-${c.publishStatusName}"><c:out value="${c.publishStatusLabel}"/></span></td>
                <td class="small"><c:out value="${empty c.leaderLastLoginAt ? '从未登录' : c.leaderLastLoginText}"/></td>
                <td class="actions-cell">
                    <c:choose>
                        <c:when test="${c.accountStatusName == 'ACTIVE'}">
                            <form method="post" action="${pageContext.request.contextPath}/admin/clubs" data-once data-confirm="停用后该负责人将被强制下线且无法登录，确认停用？">
                                <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                <input type="hidden" name="action" value="toggle">
                                <input type="hidden" name="clubId" value="${c.clubId}">
                                <input type="hidden" name="enable" value="0">
                                <button type="submit" class="btn btn-sm btn-danger">停用账号</button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${pageContext.request.contextPath}/admin/clubs" data-once>
                                <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                                <input type="hidden" name="action" value="toggle">
                                <input type="hidden" name="clubId" value="${c.clubId}">
                                <input type="hidden" name="enable" value="1">
                                <button type="submit" class="btn btn-sm btn-primary">启用账号</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                    <details class="reset-box">
                        <summary>重置密码</summary>
                        <form method="post" action="${pageContext.request.contextPath}/admin/clubs" class="inline-form" data-once data-confirm="确认重置该负责人的登录密码？重置后需重新登录。">
                            <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
                            <input type="hidden" name="action" value="reset">
                            <input type="hidden" name="clubId" value="${c.clubId}">
                            <input type="password" name="newPassword" required minlength="8" maxlength="32" placeholder="新密码（8-32 位含字母数字）" autocomplete="new-password">
                            <input type="password" name="confirmPassword" required minlength="8" maxlength="32" placeholder="确认新密码" autocomplete="new-password">
                            <button type="submit" class="btn btn-sm btn-outline">确认重置</button>
                        </form>
                    </details>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
