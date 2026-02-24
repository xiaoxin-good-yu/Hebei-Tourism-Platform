package com.remark.feign.user;

import com.common.domain.vo.UserVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "travel-auth-service")
public interface UserServiceClient {

    /**
     * 根据用户id批量获取用户信息
     * @param userIdList
     * @return
     */
    @GetMapping("/travel/user/list")
    List<UserVO> getUserList(@RequestParam("userIdList") List<Integer> userIdList);
}
