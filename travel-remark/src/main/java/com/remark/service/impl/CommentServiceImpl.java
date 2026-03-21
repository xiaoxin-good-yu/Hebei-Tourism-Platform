package com.remark.service.impl;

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
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.data.redis.core.script.DefaultRedisScript;
import java.util.Collections;

/**
* @author 86151
* @description 针对表【comment(评价表)】的数据库操作Service实现
* @createDate 2026-02-06 12:09:32
*/
@Service
@RequiredArgsConstructor
@Slf4j
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService{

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

        //调用ai进行审核 todo

        //审核状态更新
        this.lambdaUpdate()
                .eq(Comment::getId, comment.getId())
                .set(Comment::getStatus, RemarkConstants.RemarkAuditStatus.REMARK_STATUS_PASS)
                .update();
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




