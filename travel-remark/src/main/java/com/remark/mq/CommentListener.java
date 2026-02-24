package com.remark.mq;

import com.common.constants.MqConstants;
import com.remark.domain.po.Comment;
import com.remark.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class CommentListener {

    private final CommentService commentService;

    @RabbitListener(queues = MqConstants.Queue.COMMENT_QUEUE)
    public void handleComment(Comment comment) {
        log.info("收到评论消息: {}", comment);
        commentService.reviewComment(comment);
    }

    @RabbitListener(queues = MqConstants.Queue.REPLY_QUEUE)
    public void handleReply(Comment comment) {
        log.info("收到回复消息: {}", comment);
        commentService.reviewComment(comment);
    }
}
