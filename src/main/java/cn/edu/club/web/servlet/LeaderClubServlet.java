package cn.edu.club.web.servlet;

import cn.edu.club.domain.Club;
import cn.edu.club.domain.ClubPublishApply;
import cn.edu.club.domain.User;
import cn.edu.club.exception.BizException;
import cn.edu.club.service.ClubService;
import cn.edu.club.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 负责人社团资料与发布权限申请：/leader/club */
public class LeaderClubServlet extends BaseServlet {

    private final ClubService clubService = new ClubService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        Club club = clubService.getByLeader(user.getUserId());
        if (club == null) {
            flash(req, "error", "当前账号未绑定社团，请联系管理员");
            redirect(req, resp, "/login");
            return;
        }
        ClubPublishApply latest = clubService.getLatestApply(club.getClubId());
        req.setAttribute("club", club);
        req.setAttribute("latestApply", latest);
        req.setAttribute("categories", ClubService.CATEGORIES);
        forward(req, resp, "leader/club.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = currentUser(req);
        String action = WebUtil.str(req, "action");
        try {
            if ("update".equals(action)) {
                clubService.updateInfo(user.getUserId(),
                        WebUtil.required(req, "clubName", "社团名称"),
                        WebUtil.required(req, "category", "社团类别"),
                        WebUtil.str(req, "description"),
                        WebUtil.clientIp(req));
                flash(req, "success", "社团资料已保存");
            } else if ("apply".equals(action)) {
                clubService.submitApply(user.getUserId(), WebUtil.required(req, "applyReason", "申请说明"),
                        WebUtil.clientIp(req));
                flash(req, "success", "发布权限申请已提交，请等待管理员审核");
            } else {
                flash(req, "error", "不支持的操作");
            }
        } catch (BizException e) {
            flash(req, "error", e.getMessage());
        }
        redirect(req, resp, "/leader/club");
    }
}
