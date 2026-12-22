package cn.edu.club.web.servlet;

import cn.edu.club.domain.AuditLog;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.AdminService;
import cn.edu.club.util.DateTimes;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** 管理员审计日志查询：/admin/audit（只读，支持动作、操作人、日期范围筛选与分页） */
public class AdminAuditServlet extends BaseServlet {

    private static final int PAGE_SIZE = 20;

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = WebUtil.str(req, "action");
        String operator = WebUtil.str(req, "operator");
        String fromStr = WebUtil.str(req, "from");
        String toStr = WebUtil.str(req, "to");
        try {
            LocalDate fromDate = DateTimes.parseDate(fromStr);
            LocalDate toDate = DateTimes.parseDate(toStr);
            LocalDateTime from = fromDate == null ? null : fromDate.atStartOfDay();
            LocalDateTime to = toDate == null ? null : toDate.atTime(23, 59, 59);
            long total = adminService.countAudit(action, operator, from, to);
            int pages = (int) Math.max(1L, (total + PAGE_SIZE - 1) / PAGE_SIZE);
            int page = Math.min(WebUtil.page(req, "page"), pages);
            List<AuditLog> logs = adminService.listAudit(action, operator, from, to,
                    (page - 1) * PAGE_SIZE, PAGE_SIZE);
            List<String> actions = adminService.auditActions();
            req.setAttribute("logs", logs);
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("pages", pages);
            req.setAttribute("actions", actions);
            req.setAttribute("filterAction", action);
            req.setAttribute("filterOperator", operator);
            req.setAttribute("fromStr", fromStr);
            req.setAttribute("toStr", toStr);
            forward(req, resp, "admin/audit.jsp");
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
            redirect(req, resp, "/admin/audit");
        }
    }
}
