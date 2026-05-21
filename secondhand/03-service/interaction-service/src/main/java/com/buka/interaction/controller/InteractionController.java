package com.buka.interaction.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.buka.common.pojo.Result;
import com.buka.common.pojo.entity.*;
import com.buka.interaction.mapper.*;
import com.buka.interaction.repository.ChatMessageRepository;
import com.buka.interaction.repository.ReviewRepository;
import com.buka.interaction.mapper.ConsultationMapper;
import com.buka.interaction.mapper.FavoriteMapper;
import com.buka.interaction.service.SensitiveWordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "互动模块")
@RestController
@RequestMapping("/interaction")
public class InteractionController {

    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private ConsultationMapper consultationMapper;
    @Autowired
    private SensitiveWordService sensitiveWordService;

    // ========================== 1. 收藏功能 ==========================

    @Operation(summary = "添加收藏")
    @PostMapping("/favorite/add/{productId}")
    public Result<String> addFavorite(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @PathVariable Long productId) {
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 检查是否已经收藏
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId));
        if (count > 0) return Result.error("已经收藏过了");

        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setProductId(productId);
        fav.setCreateTime(LocalDateTime.now());
        favoriteMapper.insert(fav);
        return Result.success("收藏成功");
    }

    @Operation(summary = "添加收藏(GET)")
    @GetMapping("/favorite/add/{productId}")
    public Result<String> addFavoriteGet(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @PathVariable Long productId) {
        return addFavorite(productId);
    }

    @Operation(summary = "取消收藏")
    @PostMapping("/favorite/remove/{productId}")
    public Result<String> removeFavorite(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @PathVariable Long productId) {
        Long userId = StpUtil.getLoginIdAsLong();
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId));
        return Result.success("取消成功");
    }

    @Operation(summary = "查看我的收藏列表")
    @GetMapping("/favorite/list")
    public Result<List<Favorite>> getFavorites() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<Favorite> list = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId));
        return Result.success(list);
    }

    // ========================== 2. 评价功能 (MongoDB) ==========================

    @Operation(summary = "发布评价 (主评)")
    @PostMapping("/review/publish")
    public Result<String> publishReview(@RequestBody Review review) {
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 敏感词过滤：检查并替换评论内容中的敏感词
        if (review.getContent() != null && !review.getContent().isEmpty()) {
            if (sensitiveWordService.containsSensitiveWord(review.getContent())) {
                return Result.error("内容包含敏感词汇，请修改后重新提交");
            }
            // 可选：如果想自动替换而不是阻止发送，使用下面这行
            // review.setContent(sensitiveWordService.filter(review.getContent()));
        }
        
        review.setUserId(userId);
        review.setCreateTime(LocalDateTime.now());
        review.setParentId(null); // 确保是主评
        reviewRepository.save(review);
        return Result.success("评价成功");
    }

    @Operation(summary = "追评/回复")
    @PostMapping("/review/reply")
    public Result<String> replyReview(@RequestBody Review reply) {
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 敏感词过滤：检查并替换回复内容中的敏感词
        if (reply.getContent() != null && !reply.getContent().isEmpty()) {
            if (sensitiveWordService.containsSensitiveWord(reply.getContent())) {
                return Result.error("内容包含敏感词汇，请修改后重新提交");
            }
            // 可选：如果想自动替换而不是阻止发送，使用下面这行
            // reply.setContent(sensitiveWordService.filter(reply.getContent()));
        }
        
        reply.setUserId(userId);
        reply.setCreateTime(LocalDateTime.now());
        // parentId 由前端传过来，指向被追评的那条 ID
        reviewRepository.save(reply);
        return Result.success("回复成功");
    }

    @Operation(summary = "查看商品评价列表")
    @GetMapping("/review/list/{productId}")
    public Result<List<Review>> getReviews(
            @Parameter(description = "商品ID", required = true, example = "1234567890")
            @PathVariable Long productId) {
        // 返回主评与回复，由前端按 parentId 组装展示
        List<Review> list = reviewRepository.findByProductIdOrderByCreateTimeAsc(productId);
        return Result.success(list);
    }

    // ========================== 3. 售前咨询 ==========================
//
//    @Operation(summary = "发布咨询")
//    @PostMapping("/consultation/ask")
//    public Result<String> askConsultation(@RequestBody Consultation consultation) {
//        Long userId = StpUtil.getLoginIdAsLong();
//        consultation.setUserId(userId);
//        consultation.setCreateTime(LocalDateTime.now());
//        consultationMapper.insert(consultation);
//        return Result.success("咨询成功");
//    }
//
//    @Operation(summary = "查看商品的咨询列表")
//    @GetMapping("/consultation/list/{productId}")
//    public Result<List<Consultation>> getConsultations(@PathVariable Long productId) {
//        List<Consultation> list = consultationMapper.selectList(new LambdaQueryWrapper<Consultation>()
//                .eq(Consultation::getProductId, productId)
//                .orderByDesc(Consultation::getCreateTime));
//        return Result.success(list);
//    }
    @Autowired
    private ReviewReportMapper reviewReportMapper;
    @Autowired
    private ChatSessionMapper chatSessionMapper;
    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private ChatMessageRepository chatMessageRepository;

    // ========================== 3. 删除评价 ==========================
    @Operation(summary = "删除自己发布的评价")
    @DeleteMapping("/review/{id}")
    public Result<String> deleteReview(@PathVariable String id) {
        Long userId = StpUtil.getLoginIdAsLong();
        Review review = reviewRepository.findById(id).orElse(null);
        if (review == null) return Result.error("评价不存在");
        if (!review.getUserId().equals(userId)) return Result.error("只能删除自己的评价");
        reviewRepository.deleteById(id);
        return Result.success("删除成功");
    }

    // ========================== 4. 评价举报 ==========================
    @Operation(summary = "提交违规评价举报")
    @PostMapping("/review/report")
    public Result<String> reportReview(@RequestBody ReviewReport report) {
        Long userId = StpUtil.getLoginIdAsLong();
        report.setReporterId(userId);
        report.setStatus(0);
        LocalDateTime now = LocalDateTime.now();
        report.setCreateTime(now);
        report.setUpdateTime(now);
        reviewReportMapper.insert(report);
        return Result.success("举报成功");
    }

    // ========================== 5. 聊天功能 ==========================
    @Operation(summary = "查询所有聊天会话")
    @GetMapping("/chat/list")
    public Result<List<ChatSession>> getChatSessionList() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<ChatSession> list = chatSessionMapper.selectList(
                new LambdaQueryWrapper<ChatSession>()
                        .and(w -> w.eq(ChatSession::getUser1Id, userId).or().eq(ChatSession::getUser2Id, userId))
                        .orderByDesc(ChatSession::getLastMessageTime)
        );
        return Result.success(list);
    }

    @Operation(summary = "发送私信消息")
    @PostMapping("/chat/send")
    public Result<String> sendChatMessage(@RequestBody ChatMessage message) {
        Long senderId = StpUtil.getLoginIdAsLong();
        Long receiverId = message.getReceiverId();
        if (receiverId == null || senderId.equals(receiverId)) return Result.error("接收者无效");

        // 敏感词过滤：检查聊天消息内容中的敏感词
        if (message.getContent() != null && !message.getContent().isEmpty()) {
            if (sensitiveWordService.containsSensitiveWord(message.getContent())) {
                return Result.error("消息内容包含敏感词汇，请修改后重新发送");
            }
            // 可选：如果想自动替换而不是阻止发送，使用下面这行
            // message.setContent(sensitiveWordService.filter(message.getContent()));
        }

        // 确保会话唯一（小ID在前）
        Long user1Id = Math.min(senderId, receiverId);
        Long user2Id = Math.max(senderId, receiverId);
        ChatSession session = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getUser1Id, user1Id)
                        .eq(ChatSession::getUser2Id, user2Id)
        );

        if (session == null) {
            session = new ChatSession();
            session.setUser1Id(user1Id);
            session.setUser2Id(user2Id);
            session.setLastMessage(message.getContent());
            LocalDateTime now = LocalDateTime.now();
            session.setLastMessageTime(now);
            session.setCreateTime(now);
            session.setUpdateTime(now);
            chatSessionMapper.insert(session);
        } else {
            session.setLastMessage(message.getContent());
            session.setLastMessageTime(LocalDateTime.now());
            session.setUpdateTime(LocalDateTime.now());
            chatSessionMapper.updateById(session);
        }

        // 保存消息
        message.setSessionId(session.getId());
        message.setSenderId(senderId);
        message.setType(message.getType() == null ? "TEXT" : message.getType());
        message.setCreateTime(LocalDateTime.now());
        chatMessageRepository.save(message);

        // 发送通知
        Notification notification = new Notification();
        notification.setUserId(receiverId);
        notification.setType("CONSULT");
        notification.setContent("用户" + senderId + "给你发来了消息");
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        notificationMapper.insert(notification);

        return Result.success("发送成功");
    }

    @Operation(summary = "查询指定会话的历史消息")
    @GetMapping("/chat/{sessionId}")
    public Result<List<ChatMessage>> getChatHistory(@PathVariable Long sessionId) {
        Long userId = StpUtil.getLoginIdAsLong();
        ChatSession session = chatSessionMapper.selectById(sessionId);
        if (session == null) return Result.error("会话不存在");
        if (!session.getUser1Id().equals(userId) && !session.getUser2Id().equals(userId))
            return Result.error("无权访问该会话");
        List<ChatMessage> list = chatMessageRepository.findBySessionIdOrderByCreateTimeAsc(sessionId);
        return Result.success(list);
    }

    // ========================== 6. 消息通知 ==========================
    @Operation(summary = "查询消息通知列表")
    @GetMapping("/notification/list")
    public Result<List<Notification>> getNotificationList() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<Notification> list = notificationMapper.selectList(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .orderByDesc(Notification::getCreateTime)
        );
        return Result.success(list);
    }

    @Operation(summary = "标记单条通知为已读")
    @PutMapping("/notification/read/{id}")
    public Result<String> markNotificationRead(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        Notification notification = notificationMapper.selectById(id);
        if (notification == null) return Result.error("通知不存在");
        if (!notification.getUserId().equals(userId)) return Result.error("无权操作该通知");
        notification.setIsRead(1);
        notificationMapper.updateById(notification);
        return Result.success("标记成功");
    }

    // ========================== 7. 管理员评价审核（内部接口） ==========================
    @Operation(summary = "管理员查询违规评价列表（内部接口）")
    @GetMapping("/admin/review/violation-list")
    public Result<List<ReviewReport>> getViolationReviewList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<ReviewReport> list = reviewReportMapper.selectList(
                new LambdaQueryWrapper<ReviewReport>()
                        .eq(ReviewReport::getStatus, 0)
                        .orderByDesc(ReviewReport::getCreateTime)
        );
        return Result.success(list);
    }

    @Operation(summary = "管理员审核违规评价（内部接口）")
    @PostMapping("/admin/review/audit")
    public Result<String> auditReview(@RequestBody ReviewReport auditDTO) {
        if (auditDTO.getId() == null) {
            return Result.error("举报ID不能为空");
        }
        Long handlerId = auditDTO.getHandlerId();
        if (handlerId == null) {
            return Result.error("处理人ID不能为空");
        }

        ReviewReport report = reviewReportMapper.selectById(auditDTO.getId());
        if (report == null) return Result.error("举报记录不存在");
        if (report.getStatus() != null && report.getStatus() != 0) {
            return Result.error("该举报已处理");
        }

        report.setStatus(auditDTO.getStatus());
        report.setHandleResult(auditDTO.getHandleResult());
        report.setHandlerId(handlerId);
        report.setHandleTime(LocalDateTime.now());
        reviewReportMapper.updateById(report);

        // 通过举报：删除被举报评价
        if (auditDTO.getStatus() != null && auditDTO.getStatus() == 2 && report.getReviewId() != null) {
            reviewRepository.deleteById(report.getReviewId());
        }
        return Result.success("审核成功");
    }
}