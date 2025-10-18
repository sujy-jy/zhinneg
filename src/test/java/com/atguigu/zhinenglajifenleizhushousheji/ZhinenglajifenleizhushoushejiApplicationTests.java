package com.atguigu.zhinenglajifenleizhushousheji;

import com.atguigu.zhinenglajifenleizhushousheji.config.TestRedisAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.redis.host=localhost"
})
@Import(TestRedisAutoConfiguration.class)
class ZhinenglajifenleizhushoushejiApplicationTests {

    @Test
    void contextLoads() {
    }

}