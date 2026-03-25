package com.remark.service.impl;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.constants.MqConstants;
import com.common.constants.RedisConstants;
import com.common.constants.RemarkConstants;
import com.common.domain.dto.PageDTO;
import com.common.domain.vo.UserVO;
import com.common.utils.CollUtils;
import com.common.utils.StringUtils;
import com.common.utils.UserContext;
import com.remark.domain.dto.CommentDTO;
import com.remark.domain.dto.LikeDTO;
import com.remark.domain.dto.ReplyDTO;
import com.remark.domain.po.Comment;
import com.remark.domain.vo.CommentVO;
import com.remark.domain.vo.ReplyVO;
import com.remark.feign.user.UserServiceClient;
import com.remark.mapper.CommentMapper;
import com.remark.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
* @author 86151
* @description 针对表【comment(评价表)】的数据库操作Service实现
* @createDate 2026-02-06 12:09:32
*/
@Service
@RequiredArgsConstructor
@Slf4j
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService{

    @Value("${ai.dashscope.api-key:}")
    private String dashScopeApiKey;

    private static final DefaultRedisScript<Long> LIKE_SCRIPT;
    static {
        String script = "local key = KEYS[1] " +
                        "local likeCountKey = KEYS[2] " +
                        "local dirtyKey = KEYS[3] " +
                        "local value = ARGV[1] " +
                        "local commentId = ARGV[2] " +
                        "local isLiked = ARGV[3] " +
                        "if isLiked == '1' then " +
                        "    local added = redis.call('SADD', key, value) " +
                        "    if added == 1 then " +
                        "        redis.call('INCR', likeCountKey) " +
                        "    end " +
                        "    redis.call('SADD', dirtyKey, commentId) " +
                        "else " +
                        "    local removed = redis.call('SREM', key, value) " +
                        "    if removed == 1 then " +
                        "        redis.call('DECR', likeCountKey) " +
                        "    end " +
                        "    redis.call('SADD', dirtyKey, commentId) " +
                        "end " +
                        "return 1";
        LIKE_SCRIPT = new DefaultRedisScript<>();
        LIKE_SCRIPT.setScriptText(script);
        LIKE_SCRIPT.setResultType(Long.class);
    }

    private final UserServiceClient userServiceClient;

    private final RabbitTemplate rabbitTemplate;

    private final StringRedisTemplate redisTemplate;

    @Override
    public Void publishComment(CommentDTO commentDTO) {
        Integer userId = UserContext.getUser();
        if (StringUtils.isBlank(commentDTO.getTargetId())) {
            throw new RuntimeException("评论对象为空");
        }
        if (StringUtils.isBlank(commentDTO.getContent())) {
            throw new RuntimeException("评论内容不能为空");
        }

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setTargetId(commentDTO.getTargetId());
        comment.setContent(commentDTO.getContent());
        comment.setRating(commentDTO.getRating());
        if (CollUtils.isNotEmpty(commentDTO.getImageUrl())) {
            List<String> imageUrl = commentDTO.getImageUrl();
            comment.setImages(String.join(",", imageUrl));
        }
        comment.setPid(0L);
        comment.setRootId(0L);
        comment.setStatus(RemarkConstants.RemarkAuditStatus.REMARK_STATUS_WAIT);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        this.save(comment);

        rabbitTemplate
                .convertAndSend(MqConstants.Exchange.COMMENT_EXCHANGE, MqConstants.Key.COMMENT_KEY, comment);

        return null;
    }

    @Override
    public PageDTO<CommentVO> getCommentList(String targetId, Integer pageNum) {
        if (StringUtils.isBlank(targetId)) {
            throw new RuntimeException("评论对象为空");
        }

        Page<Comment> page = this.lambdaQuery()
                .eq(Comment::getTargetId, targetId)
                .eq(Comment::getPid, 0)
                .eq(Comment::getStatus, RemarkConstants.RemarkAuditStatus.REMARK_STATUS_PASS)
                .page(new Page<>(pageNum, 5L));

        List<Comment> list = page.getRecords();
        if (CollUtils.isEmpty(list)) {
            return null;
        }

        List<Integer> userIdList = list.stream()
                .map(Comment::getUserId)
                .toList();

        List<UserVO> userList = userServiceClient.getUserList(userIdList);
        if (CollUtils.isEmpty(userList)) {
            return null;
        }

        Map<Integer, UserVO> userVOMap = userList.stream()
                .collect(Collectors.toMap(UserVO::getId, u -> u));

        List<CommentVO> commentVOList = new ArrayList<>();
        for (Comment comment : list) {
            CommentVO commentVO = new CommentVO();
            commentVO.setCommentId(comment.getId());
            commentVO.setUserId(comment.getUserId());
            commentVO.setNickName(userVOMap.get(comment.getUserId()).getNickName());
            commentVO.setAvatar(userVOMap.get(comment.getUserId()).getAvatar());
            commentVO.setContent(comment.getContent());
            String images = comment.getImages();
            if (StringUtils.isNotBlank(images)) {
                List<String> imageList = StringUtils.split(images, ",");
                commentVO.setImages(imageList);
            }
            commentVO.setCreateTime(comment.getCreateTime());
            commentVO.setReplyCount(comment.getReplyCount());
            commentVO.setRating(comment.getRating());

            String likeCount = redisTemplate.opsForValue()
                    .get(RedisConstants.LIKE_COUNT_KEY_PREFIX + comment.getId());
            if (Objects.isNull(likeCount)) {
                likeCount = "0";
            }
            commentVO.setLikeCount(Integer.parseInt(likeCount));
            commentVOList.add(commentVO);
        }

        return PageDTO.of(page, commentVOList);
    }

    @Override
    public PageDTO<ReplyVO> getSecondCommentList(String targetId, Long rootId, Integer pageNum) {
        if (StringUtils.isBlank(targetId) || rootId == null) {
            throw new RuntimeException("评论对象为空");
        }

        Page<Comment> page = this.lambdaQuery()
                .eq(Comment::getTargetId, targetId)
                .eq(Comment::getRootId, rootId)
                .eq(Comment::getStatus, RemarkConstants.RemarkAuditStatus.REMARK_STATUS_PASS)
                .page(new Page<>(pageNum, 5L));

        List<Comment> list = page.getRecords();
        if (CollUtils.isEmpty(list)) {
            return null;
        }

        List<Comment> commentList = this.lambdaQuery()
                .eq(Comment::getTargetId, targetId)
                .eq(Comment::getRootId, rootId)
                .eq(Comment::getStatus, RemarkConstants.RemarkAuditStatus.REMARK_STATUS_PASS)
                .select(Comment::getUserId)
                .list();

        List<Integer> userIdList = commentList.stream()
                .map(Comment::getUserId)
                .toList();

        List<UserVO> userList = userServiceClient.getUserList(userIdList);
        if (CollUtils.isEmpty(userList)) {
            return null;
        }

        Map<Integer, UserVO> userVOMap = userList.stream()
                .collect(Collectors.toMap(UserVO::getId, u -> u));

        List<ReplyVO> replyVOList = new ArrayList<>();
        for (Comment comment : list) {
            ReplyVO replyVO = new ReplyVO();
            replyVO.setCommentId(comment.getId());
            replyVO.setUserId(comment.getUserId());
            replyVO.setNickName(userVOMap.get(comment.getUserId()).getNickName());
            replyVO.setAvatar(userVOMap.get(comment.getUserId()).getAvatar());
            replyVO.setContent(comment.getContent());
            replyVO.setCreateTime(comment.getCreateTime());
            if (!Objects.equals(comment.getPid(), rootId)) {
                Integer replyToUserId = comment.getReplyToUserId();
                UserVO userVO = userVOMap.get(replyToUserId);
                replyVO.setReplyUserName(userVO.getNickName());
            }
            String likeCount = redisTemplate.opsForValue()
                    .get(RedisConstants.LIKE_COUNT_KEY_PREFIX + comment.getId());
            if (Objects.isNull(likeCount)) {
                likeCount = "0";
            }
            replyVO.setLikeCount(Integer.parseInt(likeCount));
            replyVOList.add(replyVO);
        }

        return PageDTO.of(page, replyVOList);
    }

    @Override
    public Void replyComment(ReplyDTO replyDTO) {
        if (StringUtils.isBlank(replyDTO.getTargetId()) || StringUtils.isBlank(replyDTO.getContent())
                || replyDTO.getPid() == null || replyDTO.getRootId() == null || replyDTO.getReplyToUserId() == null) {
            throw new RuntimeException("回复评论失败");
        }

        Comment comment = new Comment();
        comment.setTargetId(replyDTO.getTargetId());
        comment.setUserId(UserContext.getUser());
        comment.setContent(replyDTO.getContent());
        comment.setPid(replyDTO.getPid());
        comment.setRootId(replyDTO.getRootId());
        comment.setReplyToUserId(replyDTO.getReplyToUserId());
        comment.setStatus(RemarkConstants.RemarkAuditStatus.REMARK_STATUS_WAIT);
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        this.save(comment);

        if (!Objects.equals(replyDTO.getPid(), replyDTO.getRootId())) {
            this.lambdaUpdate()
                    .eq(Comment::getId, replyDTO.getPid())
                    .setSql("reply_count = reply_count + 1")
                    .update();
        }

        this.lambdaUpdate()
                .eq(Comment::getId, replyDTO.getRootId())
                .setSql("reply_count = reply_count + 1")
                .update();

        rabbitTemplate
                .convertAndSend(MqConstants.Exchange.REPLY_EXCHANGE, MqConstants.Key.REPLY_KEY, comment);

        return null;
    }

    @Override
    public Void like(LikeDTO likeDTO) {

        if (likeDTO.getCommentId() == null) {
            throw new RuntimeException("点赞失败");
        }

        String key = RedisConstants.LIKE_KEY_PREFIX + likeDTO.getCommentId();
        String value = UserContext.getUser().toString();

        String likeCount = RedisConstants.LIKE_COUNT_KEY_PREFIX + likeDTO.getCommentId();

        // 使用lua脚本
        redisTemplate.execute(
                LIKE_SCRIPT,
                Arrays.asList(key, likeCount, RedisConstants.DIRTY_KEY),
                value,
                likeDTO.getCommentId().toString(),
                likeDTO.isLiked() ? "1" : "0"
        );

        return null;
    }

    @Override
    public void reviewComment(Comment comment) {
        if (comment == null) {
            log.info("reviewComment => => => 评论为空");
            return;
        }

        // 调用大模型进行审核
        Integer targetStatus = checkCommentByAI(comment.getContent());

        // 审核状态更新
        this.lambdaUpdate()
                .eq(Comment::getId, comment.getId())
                .set(Comment::getStatus, targetStatus)
                .update();
        
        String statusStr = "未知";
        if (RemarkConstants.RemarkAuditStatus.REMARK_STATUS_PASS.equals(targetStatus)) {
            statusStr = "通过";
        } else if (RemarkConstants.RemarkAuditStatus.REMARK_STATUS_REJECT.equals(targetStatus)) {
            statusStr = "驳回";
        } else if (RemarkConstants.RemarkAuditStatus.REMARK_STATUS_WAIT.equals(targetStatus)) {
            statusStr = "待审核";
        }
        log.info("评论ID: {} 审核完成，审核结果: {}", comment.getId(), statusStr);
    }

    /**
     * 调用阿里云通义千问大模型进行评论审核
     * @param content 评论内容
     * @return 审核状态码 (1:通过, 2:待审核, 3:驳回)
     */
    private Integer checkCommentByAI(String content) {
        if (StringUtils.isBlank(content)) {
            return RemarkConstants.RemarkAuditStatus.REMARK_STATUS_PASS;
        }
        if (StringUtils.isBlank(dashScopeApiKey)) {
            log.warn("未配置DashScope API Key，跳过AI审核，默认通过");
            return RemarkConstants.RemarkAuditStatus.REMARK_STATUS_PASS;
        }

        try {
            Generation gen = new Generation();
            
            // 系统提示词，设定AI的角色和任务
            Message systemMsg = Message.builder()
                    .role(Role.SYSTEM.getValue())
                    .content("你是一个专业的旅游平台评论审核助手。你需要判断用户的评论是否合规。" +
                            "如果评论包含：脏话、辱骂、涉黄、涉政、暴力、广告营销、无意义的乱码等明显不良信息，请返回'驳回'。" +
                            "如果评论是正常的旅游心得、提问、交流或普通的情绪表达，请返回'通过'。" +
                            "如果评论语义比较模糊、隐晦，或者包含可能是违规但无法确定的词汇（如谐音梗、暗语等），导致你无法准确判断是否合规时，请返回'待审核'。" +
                            "你只能返回'通过'、'驳回'或者'待审核'这三个词中的一个，不要返回任何其他内容。")
                    .build();
                    
            // 用户输入的内容
            Message userMsg = Message.builder()
                    .role(Role.USER.getValue())
                    .content("评论内容是：\"" + content + "\"")
                    .build();

            GenerationParam param = GenerationParam.builder()
                    .apiKey(dashScopeApiKey)
                    .model("qwen-turbo")
                    .messages(Arrays.asList(systemMsg, userMsg))
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .build();

            GenerationResult result = gen.call(param);
            String aiResponse = result.getOutput().getChoices().get(0).getMessage().getContent();
            log.info("AI审核响应: [{}]，待审核内容: [{}]", aiResponse, content);
            
            if (aiResponse != null) {
                if (aiResponse.contains("驳回")) {
                    return RemarkConstants.RemarkAuditStatus.REMARK_STATUS_REJECT;
                } else if (aiResponse.contains("待审核")) {
                    return RemarkConstants.RemarkAuditStatus.REMARK_STATUS_WAIT;
                }
            }
            return RemarkConstants.RemarkAuditStatus.REMARK_STATUS_PASS;
            
        } catch (Exception e) {
            log.error("调用AI大模型审核评论时发生异常，为不阻塞业务，默认进入人工待审核状态", e);
            return RemarkConstants.RemarkAuditStatus.REMARK_STATUS_WAIT; // 发生异常时降级处理，转为人工复审
        }
    }

    @Transactional
    @Override
    public void saveLikeCount() {
        // 使用 Lua 脚本原子性地获取并删除 DIRTY_KEY 中的成员
        String script = "local members = redis.call('SMEMBERS', KEYS[1]) " +
                        "if #members > 0 then " +
                        "  redis.call('DEL', KEYS[1]) " +
                        "end " +
                        "return members";
        
        DefaultRedisScript<List> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptText(script);
        redisScript.setResultType(List.class);

        List<String> commentIdList = redisTemplate.execute(redisScript, Collections.singletonList(RedisConstants.DIRTY_KEY));

        if (CollUtils.isEmpty(commentIdList)) {
            return;
        }

        List<String> likeKeyList = commentIdList.stream()
                .map(id -> RedisConstants.LIKE_COUNT_KEY_PREFIX + id)
                .toList();

        List<String> likeCountList = redisTemplate.opsForValue().multiGet(likeKeyList);
        if (CollUtils.isEmpty(likeCountList)) {
            return;
        }

        Map<String, Integer> likeCountMap = new HashMap<>();
        for (int i = 0; i < commentIdList.size(); i++) {
            String commentId = commentIdList.get(i);
            String countStr = likeCountList.get(i);
            Integer count = countStr == null ? 0 : Integer.parseInt(countStr);
            likeCountMap.put(commentId, count);
        }

        List<Comment> commentList = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : likeCountMap.entrySet()) {
            Comment comment = new Comment();
            comment.setId(Long.parseLong(entry.getKey()));
            comment.setLikeCount(entry.getValue());
            comment.setUpdateTime(LocalDateTime.now());
            commentList.add(comment);
        }
        this.updateBatchById(commentList);

    }

    @Override
    public Set<Long> checkLike(List<Long> commentIdList) {
        Set<Long> likedCommentIdSet = new HashSet<>();

        if (CollUtils.isEmpty(commentIdList)) {
            return likedCommentIdSet;
        }

        for (Long l : commentIdList) {

            Boolean member = redisTemplate.opsForSet()
                    .isMember(RedisConstants.LIKE_KEY_PREFIX + l, UserContext.getUser().toString());
            if (Boolean.TRUE.equals(member)) {
                likedCommentIdSet.add(l);
            }

        }
        return likedCommentIdSet;
    }
}




