<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${empty act.activityId ? '新建活动' : '编辑活动草稿'}"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<c:set var="vTitle" value="${not empty param.title ? param.title : act.title}"/>
<c:set var="vDesc" value="${not empty param.description ? param.description : act.description}"/>
<c:set var="vLoc" value="${not empty param.location ? param.location : act.location}"/>
<c:set var="vStart" value="${not empty param.startTime ? param.startTime : act.startInput}"/>
<c:set var="vEnd" value="${not empty param.endTime ? param.endTime : act.endInput}"/>
<c:set var="vRegStart" value="${not empty param.regStartTime ? param.regStartTime : act.regStartInput}"/>
<c:set var="vRegEnd" value="${not empty param.regEndTime ? param.regEndTime : act.regEndInput}"/>
<c:set var="vCap" value="${not empty param.capacity ? param.capacity : act.capacity}"/>
<c:set var="vMode" value="${not empty param.checkinMode ? param.checkinMode : act.checkinMode}"/>

<section class="page-head">
    <div>
        <h1><c:out value="${empty act.activityId ? '新建活动草稿' : '编辑活动草稿'}"/></h1>
        <p class="muted">草稿仅本社团负责人可见；发布前可反复修改。时间约束：报名开始 &lt; 报名截止 ≤ 活动开始 &lt; 活动结束。</p>
    </div>
    <a class="btn btn-outline" href="${pageContext.request.contextPath}/leader/activities">返回列表</a>
</section>

<c:if test="${not empty error}">
    <div class="alert alert-error"><c:out value="${error}"/></div>
</c:if>

<div class="card form-card">
    <form method="post" action="${pageContext.request.contextPath}/leader/activities" class="form grid-form" data-once>
        <input type="hidden" name="_csrf" value="${sessionScope['_csrf']}">
        <input type="hidden" name="action" value="save">
        <c:if test="${not empty act.activityId}">
            <input type="hidden" name="id" value="${act.activityId}">
        </c:if>

        <label class="field span-2">活动名称
            <input type="text" name="title" required minlength="2" maxlength="100" placeholder="例如：第四届校园编程马拉松"
                   value="<c:out value='${vTitle}'/>">
        </label>

        <label class="field span-2">活动说明
            <textarea name="description" rows="4" required maxlength="2000" placeholder="活动内容、参与要求、注意事项等（纯文本展示，最长 2000 字）"><c:out value="${vDesc}"/></textarea>
        </label>

        <label class="field">活动地点
            <input type="text" name="location" required minlength="2" maxlength="100" placeholder="例如：图书馆报告厅"
                   value="<c:out value='${vLoc}'/>">
        </label>

        <label class="field">名额上限
            <input type="number" name="capacity" required min="1" max="500" step="1" value="<c:out value='${vCap}'/>">
            <span class="hint">1-500 人；达到上限后报名自动关闭</span>
        </label>

        <label class="field">报名开始时间
            <input type="datetime-local" name="regStartTime" required value="<c:out value='${vRegStart}'/>">
        </label>
        <label class="field">报名截止时间
            <input type="datetime-local" name="regEndTime" required value="<c:out value='${vRegEnd}'/>">
            <span class="hint">不得晚于活动开始时间</span>
        </label>

        <label class="field">活动开始时间
            <input type="datetime-local" name="startTime" required value="<c:out value='${vStart}'/>">
        </label>
        <label class="field">活动结束时间
            <input type="datetime-local" name="endTime" required value="<c:out value='${vEnd}'/>">
            <span class="hint">必须晚于开始时间；到期后系统自动结束并结算缺席</span>
        </label>

        <label class="field">签到方式
            <select name="checkinMode" required>
                <option value="CODE" ${vMode == 'CODE' ? 'selected' : ''}>签到码（负责人现场展示 6 位动态码，2 分钟有效）</option>
                <option value="FORM" ${vMode == 'FORM' ? 'selected' : ''}>表单签到（学生在签到页确认到场）</option>
            </select>
            <span class="hint">发布后签到方式不可修改，如需调整请新建活动</span>
        </label>

        <div class="form-actions span-2">
            <button type="submit" class="btn btn-primary">保存草稿</button>
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/leader/activities">取消</a>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
