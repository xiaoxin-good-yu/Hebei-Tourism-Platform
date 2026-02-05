package com.gateway.util;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import com.authcommon.constants.JwtConstants;
import com.common.utils.MarkedRunnable;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.*;

@Data
@Slf4j
public class JwtSignerHolder {

    private volatile byte[] keyBytes;

    private DiscoveryClient discoveryClient;
    private String userSecret;
    
    // 使用 ThreadLocal 缓存每个线程的 Signer 实例，解决线程安全问题同时复用对象，提升性能
    private final ThreadLocal<JWTSigner> signerThreadLocal = new ThreadLocal<>();

    public JwtSignerHolder(DiscoveryClient discoveryClient, String userSecret) {
        this.discoveryClient = discoveryClient;
        this.userSecret = userSecret;
    }

    public JWTSigner getJwtSigner() {
        if (keyBytes == null) {
            return null;
        }
        // 优先从当前线程获取缓存的 Signer
        JWTSigner signer = signerThreadLocal.get();
        if (signer == null) {
            // 如果没有，则创建一个新的并缓存
            signer = JWTSignerUtil.createSigner(JwtConstants.JWT_ALGORITHM, keyBytes);
            signerThreadLocal.set(signer);
        }
        return signer;
    }

    private final ExecutorService ses = new ThreadPoolExecutor(
            1,
            1,
            10,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(1),
            r -> new Thread(r, "AuthFetchJwkThread")
    );

    @PostConstruct
    public void init(){
        // 优先使用配置的 secret
        if (userSecret != null && !userSecret.isEmpty()) {
            log.info("使用配置的 user-secret 初始化 JwtSigner");
            this.keyBytes = userSecret.getBytes(StandardCharsets.UTF_8);
            return;
        }

        // 尝试获取jwk秘钥
        ses.submit(new MarkedRunnable(new JwkTask(discoveryClient)));
    }

    public void shutdown(){
        ses.shutdown();
        log.debug("销毁加载秘钥线程 AuthFetchJwkThread");
    }

    public static void sleep(long time){
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            log.info(e.getMessage());
        }
    }

    class JwkTask implements Runnable{
        private final DiscoveryClient discoveryClient;

        public JwkTask(DiscoveryClient discoveryClient) {
            this.discoveryClient = discoveryClient;
        }

        @Override
        public void run() {
            while (keyBytes == null) {
                try {
                    log.info("尝试加载auth服务地址");
                    List<ServiceInstance> instances = discoveryClient.getInstances("travel-auth-service");
                    if(CollectionUtil.isEmpty(instances)){
                        log.error("加载auth服务地址失败，原因：数据为空");
                        sleep(10000);
                        continue;
                    }
                    int index = ThreadLocalRandom.current().nextInt(instances.size());
                    ServiceInstance instance = instances.get(index);
                    String jwkUri = String.format("http://%s:%d/jwks", instance.getHost(), instance.getPort());
                    log.info("加载auth服务地址成功，{}", jwkUri);

                    log.info("尝试加载jwk秘钥");
                    // 请求获取jwk
                    String result = HttpUtil.get(jwkUri, StandardCharsets.UTF_8);
                    if(result == null){
                        log.error("加载jwk秘钥失败，原因：数据为空");
                        sleep(10000);
                        continue;
                    }
                    // 解析
                    // 修复：确保 base64 字符串的填充是正确的，或者使用 Hutool 的 Base64 解码而不是 SecureUtil.decode
                    // 很多时候 URL Safe 的 Base64 需要特殊处理，或者直接用 Base64.decode
                    keyBytes = Base64.decode(result);
                    log.info("加载jwk秘钥成功！");
                } catch (Exception e) {
                    log.error("加载jwk秘钥失败，原因：{}", e.getMessage());
                    sleep(10000);
                }
            }
            // 关闭线程池
            shutdown();
        }
    }
}
