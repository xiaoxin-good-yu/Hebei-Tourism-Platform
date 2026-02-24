package com.remark.task;

import com.remark.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class LikeTask {

    private final CommentService commentService;

    @Scheduled(cron = "0 * * * * *")
    public void like() {
        log.info("开始批量更新点赞到数据库");
        commentService.saveLikeCount();
    }
}
