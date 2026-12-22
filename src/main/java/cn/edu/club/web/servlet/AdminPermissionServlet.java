package cn.edu.club.web.servlet;

import cn.edu.club.domain.Club;
import cn.edu.club.domain.ClubPublishApply;
import cn.edu.club.domain.User;
import cn.edu.club.enums.ApplyStatus;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.AdminService;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 管理员发布权限审核：/admin/permissions（列表、详情、通过/驳回、撤销） */
public class AdminPermissionServlet extends BaseServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String statusName = WebUtil.str(req, "status");
        ApplyStatus status = null;
        if ("PENDING".equals(statusName) || "APPROVED".equals(statusName) || "REJECTED".equals(statusName)) {
            status = ApplyStatus.valueOf(statusName);
        }
        List<ClubPublishApply> applies = adminService.listApplies(status);
        ClubPublishApply detail = null;
        try {
            Long applyId = WebUtil.optLong(req, "applyId");
            if (applyId != null) {
                detail = adminService.getApply(applyId);
            }
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
        }
        if (detail == null && !applies.isEmpty()) {
            detail = applies.get(0);
        }
        List<Club> clubs = adminService.listClubs();
        req.setAttribute("applies", applies);
        req.setAttribute("detail", detail);
        req.setAttribute("clubs", clubs);
        req.setAttribute("status", status == null ? "ALL" : status.name());
        forward(req, resp, "admin/permissions.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User admin = currentUser(req);
        String action = WebUtil.str(req, "action");
        try {
            String ip = WebUtil.clientIp(req);
            if ("review".equals(action)) {
                long applyId = WebUtil.reqLong(req, "applyId", "申请");
                String decision = WebUtil.str(req, "decision");
                if (!"APPROVE".equals(decision) && !"REJECT".equals(decision)) {
                    throw new BizException("请选择审核结果");
                }
                boolean approve = "APPROVE".equals(decision);
                adminService.reviewApply(admin.getUserId(), applyId, approve, WebUtil.str(req, "comment"), ip);
                flash(req, "success", approve ? "已通过发布权限申请，社团现在可以发布活动" : "已驳回发布权限申请");
            } else if ("revoke".equals(action)) {
                long clubId = WebUtil.reqLong(req, "clubId", "社团");
                adminService.revokePublish(admin.getUserId(), clubId, WebUtil.required(req, "reason", "撤销理由"), ip);
                flash(req, "success", "已撤销该社团的发布权限");
            } else {
                flash(req, "error", "不支持的操作");
            }
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
        }
        redirect(req, resp, "/admin/permissions");
    }
}
