package com.order.controller;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.order.client.PointClient;
import com.order.domain.po.TbOrder;
import com.order.domain.po.TbPayLog;
import com.order.service.TbOrderService;
import com.order.service.TbPayLogService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Controller
@RequestMapping("/travel/mock/pay")
public class MockPayController {

    @Autowired
    private TbOrderService orderService;

    @Autowired
    private TbPayLogService payLogService;

    @Autowired
    private PointClient pointClient;

    /**
     * 渲染模拟支付页面
     */
    @GetMapping("/page")
    public void showPayPage(@RequestParam("orderId") String orderId,
                            @RequestParam("amount") BigDecimal amount,
                            @RequestParam("payType") Integer payType,
                            HttpServletResponse response) throws IOException {
        
        log.info("接收到模拟支付页面请求: orderIdStr={}, amount={}, payType={}", orderId, amount, payType);
        
        Long orderIdLong;
        try {
            orderIdLong = Long.parseLong(orderId);
        } catch (NumberFormatException e) {
             response.getWriter().write("订单ID格式错误");
             return;
        }

        TbOrder order = orderService.getById(orderIdLong);
        if (order == null) {
            response.getWriter().write("订单不存在");
            return;
        }

        // 计算剩余时间（单位：秒）
        // 假设订单有效期为10分钟
        long validDurationSeconds = 600; 
        long elapsedSeconds = 0;
        if (order.getCreateTime() != null) {
            elapsedSeconds = java.time.Duration.between(order.getCreateTime(), LocalDateTime.now()).getSeconds();
        }
        long timeLeft = validDurationSeconds - elapsedSeconds;
        if (timeLeft < 0) timeLeft = 0;

        // 从积分服务获取真实积分
        Integer userPoints = null;
        try {
            userPoints = pointClient.getUserPoints(order.getUserId());
        } catch (Exception e) {
            log.error("获取用户积分失败", e);
        }
        if (userPoints == null) {
            userPoints = 0;
        }
        BigDecimal exchangeRate = new BigDecimal("10"); // 10积分 = 1元
        BigDecimal maxDeductAmount = new BigDecimal(userPoints).divide(exchangeRate, 2, BigDecimal.ROUND_DOWN);
        
        String payTypeName = payType == 1 ? "微信支付" : "支付宝";
        String color = payType == 1 ? "#09bb07" : "#1678ff";
        
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>收银台</title>");
        html.append("<style>");
        html.append("body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; background-color: #f5f5f5; }");
        html.append(".card { background: white; padding: 30px; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); width: 350px; text-align: center; }");
        html.append(".logo { font-size: 24px; font-weight: bold; color: ").append(color).append("; margin-bottom: 20px; }");
        html.append(".amount { font-size: 32px; font-weight: 800; margin: 20px 0; color: #333; }");
        html.append(".info { color: #666; margin-bottom: 20px; font-size: 14px; }");
        html.append(".timer-box { background: #fff3cd; color: #856404; padding: 10px; border-radius: 4px; margin-bottom: 15px; font-size: 14px; border: 1px solid #ffeeba; }");
        html.append(".timer-box strong { font-size: 16px; margin-left: 5px; }");
        html.append(".points-section { background: #f9f9f9; padding: 15px; border-radius: 4px; margin-bottom: 20px; text-align: left; font-size: 14px; }");
        html.append(".checkbox-wrapper { display: flex; align-items: center; justify-content: space-between; margin-top: 10px; }");
        html.append(".btn { border: none; padding: 12px; width: 100%; border-radius: 4px; font-size: 16px; cursor: pointer; transition: opacity 0.2s; margin-top: 10px; }");
        html.append(".btn-pay { background: ").append(color).append("; color: white; }");
        html.append(".btn-pay:hover { opacity: 0.9; }");
        html.append(".btn-cancel { background: #e0e0e0; color: #333; margin-top: 10px; }");
        html.append(".btn-cancel:hover { background: #d0d0d0; }");
        html.append(".qr-placeholder { width: 200px; height: 200px; background: #eee; margin: 0 auto 20px; display: flex; align-items: center; justify-content: center; color: #999; border: 1px dashed #ccc; }");
        html.append("</style>");
        html.append("</head><body>");
        
        html.append("<div class='card'>");
        html.append("<div class='logo'>").append(payTypeName).append("收银台</div>");
        
        // 倒计时区域
        html.append("<div class='timer-box'>支付剩余时间 <strong id='countdown'>10:00</strong></div>");
        
        html.append("<div class='info'>订单号: ").append(orderId).append("</div>");
        
        // 金额显示
        html.append("<div class='amount'>¥<span id='payAmount'>").append(amount).append("</span></div>");
        
        // 二维码区域 (模拟)
        html.append("<div class='qr-placeholder'>[ 模拟二维码区域 ]<br/>请使用手机扫码</div>");
        
        // 积分抵扣区域
        html.append("<div class='points-section'>");
        html.append("<div>当前积分: <strong>").append(userPoints).append("</strong> (可抵扣 ¥").append(maxDeductAmount).append(")</div>");
        html.append("<div class='checkbox-wrapper'>");
        html.append("<label><input type='checkbox' id='usePoints' onchange='updateAmount()'> 使用积分抵扣</label>");
        html.append("<span id='deductInfo' style='display:none; color: #ff5000;'>-¥0.00</span>");
        html.append("</div>");
        html.append("</div>");

        // 表单
        html.append("<form action='/api/travel/mock/pay/confirm' method='post' id='payForm'>");
        html.append("<input type='hidden' name='orderId' value='").append(orderId).append("'/>");
        html.append("<input type='hidden' name='payType' value='").append(payType).append("'/>");
        html.append("<input type='hidden' name='usePoints' id='inputUsePoints' value='false'/>");
        html.append("<button type='submit' class='btn btn-pay' id='payBtn'>模拟扫码支付</button>");
        html.append("</form>");
        
        // 取消按钮
        html.append("<button onclick='cancelOrder()' class='btn btn-cancel'>取消订单</button>");
        
        html.append("</div>");

        // JS 逻辑
        html.append("<script>");
        html.append("var originalAmount = ").append(amount).append(";");
        html.append("var maxDeduct = ").append(maxDeductAmount).append(";");
        html.append("var orderId = '").append(orderId).append("';");
        
        // 倒计时逻辑
        html.append("var timeLeft = ").append(timeLeft).append(";"); // 使用后端计算的剩余时间
        html.append("var timerId = setInterval(function() {");
        html.append("  if (timeLeft <= 0) {");
        html.append("    clearInterval(timerId);");
        html.append("    document.getElementById('countdown').innerText = '00:00';");
        html.append("    alert('支付超时，订单自动取消');");
        html.append("    cancelOrder();");
        html.append("  } else {");
        html.append("    var minutes = Math.floor(timeLeft / 60);");
        html.append("    var seconds = timeLeft % 60;");
        html.append("    document.getElementById('countdown').innerText = ");
        html.append("      (minutes < 10 ? '0' : '') + minutes + ':' + (seconds < 10 ? '0' : '') + seconds;");
        html.append("    timeLeft--;");
        html.append("  }");
        html.append("}, 1000);");

        // 取消订单逻辑
        html.append("function cancelOrder() {");
        html.append("    window.location.href = '/api/travel/mock/pay/cancel?orderId=' + orderId;");
        html.append("}");

        html.append("function updateAmount() {");
        html.append("  var usePoints = document.getElementById('usePoints').checked;");
        html.append("  document.getElementById('inputUsePoints').value = usePoints;");
        html.append("  var finalAmount = originalAmount;");
        html.append("  var deduct = 0;");
        html.append("  if (usePoints) {");
        html.append("    if (maxDeduct >= originalAmount) {");
        html.append("      deduct = originalAmount;");
        html.append("      finalAmount = 0;");
        html.append("    } else {");
        html.append("      deduct = maxDeduct;");
        html.append("      finalAmount = (originalAmount - maxDeduct).toFixed(2);");
        html.append("    }");
        html.append("    document.getElementById('deductInfo').style.display = 'block';");
        html.append("    document.getElementById('deductInfo').innerText = '-¥' + deduct;");
        html.append("  } else {");
        html.append("    document.getElementById('deductInfo').style.display = 'none';");
        html.append("  }");
        html.append("  document.getElementById('payAmount').innerText = finalAmount;");
        html.append("  if (finalAmount == 0) {");
        html.append("    document.getElementById('payBtn').innerText = '确认积分支付';");
        html.append("  } else {");
        html.append("    document.getElementById('payBtn').innerText = '模拟扫码支付';");
        html.append("  }");
        html.append("}");
        html.append("</script>");
        
        html.append("</body></html>");

        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(html.toString());
    }

    /**
     * 取消支付
     */
    @GetMapping("/cancel")
    public void cancelPay(@RequestParam("orderId") String orderIdStr, HttpServletResponse response) throws IOException {
        log.info("取消支付请求：orderIdStr={}", orderIdStr);
        
        // 设置响应头，防止缓存
        response.setContentType("text/html;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        
        Long orderId;
        try {
            orderId = Long.parseLong(orderIdStr);
        } catch (NumberFormatException e) {
             response.getWriter().write("订单ID格式错误");
             return;
        }

        TbOrder order = orderService.getById(orderId);
        if (order == null) {
            response.getWriter().write("订单不存在");
            return;
        }
        
        // 如果订单是待支付状态，则取消
        if (order.getStatus() == 1) {
            // 调用 orderService 的取消逻辑，里面包含了恢复库存和更新状态
            orderService.cancel(orderId);
            log.info("订单 {} 已取消并恢复库存", orderId);
        }

        String html = "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>订单已取消</title>" +
                "<style>" +
                "body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100vh; margin: 0; background-color: #f5f5f5; }" +
                ".icon { font-size: 64px; color: #999; margin-bottom: 20px; }" +
                "h1 { color: #333; margin-bottom: 10px; }" +
                "p { color: #666; margin-bottom: 30px; }" +
                ".timer { color: #ff5000; font-weight: bold; font-size: 18px; }" +
                ".btn { display: inline-block; padding: 10px 20px; margin-top: 20px; border-radius: 4px; text-decoration: none; cursor: pointer; font-size: 14px; background-color: #fff; color: #333; border: 1px solid #ddd; }" +
                "</style>" +
                "</head><body>" +
                "<div class='icon'>🚫</div>" +
                "<h1>订单已取消</h1>" +
                "<p>您已取消该笔订单的支付。</p>" +
                "<p><span id='timer' class='timer'>3</span> 秒后自动关闭...</p>" +
                "<button onclick='handleClose()' class='btn'>立即关闭</button>" +
                "<script>" +
                "window.onload = function() {" +
                "  var count = 3;" +
                "  var timerElement = document.getElementById('timer');" +
                "  if (!timerElement) { console.error('Timer element not found'); return; }" +
                "  var interval = setInterval(function() {" +
                "    count--;" +
                "    if (count >= 0) timerElement.innerText = count;" +
                "    if (count <= 0) {" +
                "      clearInterval(interval);" +
                "      handleRedirect();" +
                "    }" +
                "  }, 1000);" +
                "};" +
                "function handleRedirect() {" +
                "  if (window.opener) {" +
                "     /* 取消支付后，只关闭当前窗口，不刷新父窗口 */" +
                "     handleClose();" +
                "  } else {" +
                "     window.location.href = 'http://localhost:5173/myorders';" + 
                "  }" +
                "}" +
                "function handleClose() {" +
                "  window.opener = null;" +
                "  window.open('','_self');" +
                "  window.close();" +
                "}" +
                "</script>" +
                "</body></html>";
                
        response.getWriter().write(html);
    }

    /**
     * 确认支付
     */
    @PostMapping("/confirm")
    @ResponseBody
    public String confirmPay(@RequestParam("orderId") String orderIdStr,
                             @RequestParam("payType") Integer payType,
                             @RequestParam(value = "usePoints", defaultValue = "false") Boolean usePoints) {
        
        log.info("模拟支付确认：orderIdStr={}, payType={}, usePoints={}", orderIdStr, payType, usePoints);
        
        Long orderId;
        try {
            orderId = Long.parseLong(orderIdStr);
        } catch (NumberFormatException e) {
             return "订单ID格式错误";
        }

        TbOrder order = orderService.getById(orderId);
        if (order == null) {
            return "订单不存在";
        }
        
        // 幂等性检查：如果订单已支付，直接返回成功页
        if (order.getStatus() == 2) {
             return getSuccessHtml(usePoints);
        }

        // 如果 usePoints 为 true，调用积分服务扣减积分
        if (usePoints) {
            log.info("用户选择使用积分抵扣，正在扣减积分...");
            // 从积分服务获取真实积分
            Integer userPoints = null;
            try {
                userPoints = pointClient.getUserPoints(order.getUserId());
            } catch (Exception e) {
                log.error("获取用户积分失败", e);
            }
            if (userPoints == null) {
                userPoints = 0;
            }

            // 计算需要扣减的积分，这里按照10积分=1元，最多抵扣订单金额
            BigDecimal maxDeductAmount = new BigDecimal(userPoints).divide(new BigDecimal("10"), 2, BigDecimal.ROUND_DOWN);
            BigDecimal deductAmount = order.getTotalFee();
            if (deductAmount.compareTo(maxDeductAmount) > 0) {
                deductAmount = maxDeductAmount;
            }
            int pointsToDeduct = deductAmount.multiply(new BigDecimal("10")).intValue();
            
            try {
                pointClient.deductPointsForOrder(order.getUserId(), pointsToDeduct, orderId);
                log.info("成功扣减积分：{}", pointsToDeduct);
            } catch (Exception e) {
                log.error("扣减积分失败", e);
                return "扣减积分失败，请重试";
            }
        }

        // 模拟支付成功逻辑
        order.setStatus(2); // 已支付
        order.setPayType(payType);
        order.setPayTime(LocalDateTime.now());
        order.setTradeNo("MOCK_" + (usePoints ? "POINTS_" : "") + System.currentTimeMillis());
        orderService.updateById(order);
        
        // 更新流水
        LambdaUpdateWrapper<TbPayLog> logWrapper = new LambdaUpdateWrapper<>();
        logWrapper.eq(TbPayLog::getOrderId, orderId)
                .set(TbPayLog::getTradeState, 1)
                .set(TbPayLog::getPayTime, LocalDateTime.now())
                .set(TbPayLog::getTradeNo, order.getTradeNo());
        payLogService.update(logWrapper);

        return getSuccessHtml(usePoints);
    }

    private String getSuccessHtml(boolean usePoints) {
        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>支付成功</title>" +
                "<style>" +
                "body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100vh; margin: 0; background-color: #f5f5f5; }" +
                ".success-icon { font-size: 64px; color: #09bb07; margin-bottom: 20px; }" +
                "h1 { color: #333; margin-bottom: 10px; }" +
                "p { color: #666; margin-bottom: 30px; }" +
                ".timer { color: #ff5000; font-weight: bold; font-size: 18px; }" +
                ".btn-group { margin-top: 20px; }" +
                ".btn { display: inline-block; padding: 10px 20px; margin: 0 10px; border-radius: 4px; text-decoration: none; cursor: pointer; font-size: 14px; }" +
                ".btn-primary { background-color: #09bb07; color: white; border: none; }" +
                ".btn-default { background-color: #fff; color: #333; border: 1px solid #ddd; }" +
                "</style>" +
                "</head><body>" +
                "<div class='success-icon'>✅</div>" +
                "<h1>支付成功</h1>" +
                "<p>订单已完成支付" + (usePoints ? " (含积分抵扣)" : "") + "</p>" +
                "<p><span id='timer' class='timer'>3</span> 秒后自动跳转...</p>" +
                "<div class='btn-group'>" +
                "  <button onclick='handleClose()' class='btn btn-default'>关闭窗口</button>" +
                "  <a href='http://localhost:5173/myorders' class='btn btn-primary'>查看订单</a>" +
                "</div>" +
                "<script>" +
                "var count = 3;" +
                "var timerElement = document.getElementById('timer');" +
                "var interval = setInterval(function() {" +
                "  count--;" +
                "  if (count >= 0) timerElement.innerText = count;" +
                "  if (count <= 0) {" +
                "    clearInterval(interval);" +
                "    handleRedirect();" +
                "  }" +
                "}, 1000);" +
                "function handleRedirect() {" +
                "  if (window.opener) {" +
                "     try { window.opener.location.reload(); } catch(e){} " +
                "     handleClose();" +
                "  } else {" +
                "     window.location.href = 'http://localhost:5173/myorders';" + 
                "  }" +
                "}" +
                "function handleClose() {" +
                "  window.opener = null;" +
                "  window.open('','_self');" +
                "  window.close();" +
                "}" +
                "</script>" +
                "</body></html>";
    }
}
