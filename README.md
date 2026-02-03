# 智能垃圾分类助手软件设计

## 项目简介

智能垃圾分类助手是一款结合图像识别、语音交互和人工智能技术的垃圾分类辅助软件。用户可以通过拍照、语音或文字输入的方式查询垃圾的分类信息，并获取相关的科普知识。

## 技术架构

### 后端技术栈
- Spring Boot 3.2.5
- Spring AI 0.8.1
- Spring Data JPA + MyBatis-Plus
- MySQL 8.0 + Redis 6.2
- 阿里云百炼平台API

### 前端技术栈
- Vue 3 + Vite 5.0
- Element Plus（PC端）
- 移动端适配：响应式布局（CSS Media Queries）

## 部署指南

详细的部署步骤（包括 Windows 原生部署、Linux 部署和 Gitee Go 自动化配置）请参考 [DEPLOY.md](./DEPLOY.md)。

## 功能模块

### 1. 图像识别模块
用户可以通过拍照上传垃圾图片，系统会自动识别垃圾种类并给出分类建议。

### 2. 语音交互模块
用户可以进行语音提问，系统通过语音识别转文字后进行处理，并以语音方式回复结果。

### 3. 文字查询模块
用户可以直接输入文字查询垃圾的分类信息。

### 4. 分类记录模块
记录用户的查询历史，方便查看和统计。

### 5. 科普知识模块
展示各类垃圾的处理方式和环保知识。

### 6. 系统设置模块
包含用户个人信息、偏好设置等功能。

## 数据库设计

### 用户表（users）
| 字段名 | 类型 | 描述 |
|--------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(100) | 密码 |
| phone | VARCHAR(20) | 手机号 |
| avatar | VARCHAR(255) | 头像URL |
| created_at | DATETIME | 注册时间 |

### 垃圾分类表（garbage_categories）
| 字段名 | 类型 | 描述 |
|--------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(50) | 分类名称 |
| description | TEXT | 分类描述 |
| color | VARCHAR(20) | 显示颜色 |

### 垃圾物品表（garbage_items）
| 字段名 | 类型 | 描述 |
|--------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(100) | 物品名称 |
| category_id | BIGINT | 分类ID |
| description | TEXT | 物品描述 |
| handling_method | TEXT | 处理方式 |
| image_url | VARCHAR(255) | 图片URL |

### 查询记录表（garbage_records）
| 字段名 | 类型 | 描述 |
|--------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| garbage_item_id | BIGINT | 垃圾物品ID |
| query_type | TINYINT | 查询方式（1图片/2语音/3文字） |
| image_url | VARCHAR(255) | 图片URL（图片查询时） |
| voice_url | VARCHAR(255) | 语音URL（语音查询时） |
| text_content | VARCHAR(500) | 文字内容（文字查询时） |
| created_at | DATETIME | 查询时间 |

### 科普知识表（knowledge_articles）
| 字段名 | 类型 | 描述 |
|--------|------|------|
| id | BIGINT | 主键 |
| title | VARCHAR(200) | 标题 |
| content | TEXT | 内容 |
| category_id | BIGINT | 分类ID |
| views | INT | 浏览量 |
| created_at | DATETIME | 发布时间 |

## 核心代码实现

### 1. 项目初始化

#### 后端项目结构
```
src/main/java/com/atguigu/zhinenglajifenleizhushousheji/
├── ZhinenglajifenleizhushoushejiApplication.java
├── config/
│   ├── AiConfig.java
│   └── WebConfig.java
├── controller/
│   ├── GarbageController.java
│   ├── RecordController.java
│   └── KnowledgeController.java
├── service/
│   ├── GarbageService.java
│   ├── RecordService.java
│   └── KnowledgeService.java
├── repository/
│   ├── UserRepository.java
│   ├── GarbageCategoryRepository.java
│   ├── GarbageItemRepository.java
│   ├── GarbageRecordRepository.java
│   └── KnowledgeArticleRepository.java
├── entity/
│   ├── User.java
│   ├── GarbageCategory.java
│   ├── GarbageItem.java
│   ├── GarbageRecord.java
│   └── KnowledgeArticle.java
└── component/
    ├── SpeechRecognitionComponent.java
    └── ImageRecognitionComponent.java
```

#### pom.xml 依赖配置
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/> <!-- lookup parent from repository -->
    </parent>
    <groupId>com.atguigu</groupId>
    <artifactId>zhinenglajifenleizhushousheji</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>zhinenglajifenleizhushousheji</name>
    <description>智能垃圾分类助手</description>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.mybatis.spring.boot</groupId>
            <artifactId>mybatis-spring-boot-starter</artifactId>
            <version>3.0.3</version>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
            <version>3.5.5</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.mybatis.spring.boot</groupId>
            <artifactId>mybatis-spring-boot-starter-test</artifactId>
            <version>3.0.3</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.alibaba</groupId>
            <artifactId>dashscope-sdk-java</artifactId>
            <version>2.15.0</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

#### application.yml 配置文件
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/garbage_classification?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    
  redis:
    host: localhost
    port: 6379
    database: 0

  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

aliyun:
  dashscope:
    api-key: ${DASHSCOPE_API_KEY}

logging:
  level:
    com.atguigu.zhinenglajifenleizhushousheji: debug
```

### 2. 实体类定义

#### User.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String username;
    
    private String password;
    private String phone;
    private String avatar;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
```

#### GarbageCategory.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "garbage_categories")
public class GarbageCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String description;
    private String color;
}
```

#### GarbageItem.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "garbage_items")
public class GarbageItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    @Column(name = "category_id")
    private Long categoryId;
    
    private String description;
    
    @Column(name = "handling_method")
    private String handlingMethod;
    
    @Column(name = "image_url")
    private String imageUrl;
}
```

#### GarbageRecord.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "garbage_records")
public class GarbageRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "garbage_item_id")
    private Long garbageItemId;
    
    @Column(name = "query_type")
    private Integer queryType;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "voice_url")
    private String voiceUrl;
    
    @Column(name = "text_content")
    private String textContent;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
```

#### KnowledgeArticle.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "knowledge_articles")
public class KnowledgeArticle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String title;
    private String content;
    
    @Column(name = "category_id")
    private Long categoryId;
    
    private Integer views;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
```

### 3. Repository 层

#### UserRepository.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
}
```

#### GarbageCategoryRepository.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GarbageCategoryRepository extends JpaRepository<GarbageCategory, Long> {
}
```

#### GarbageItemRepository.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GarbageItemRepository extends JpaRepository<GarbageItem, Long> {
    List<GarbageItem> findByNameContaining(String name);
}
```

#### GarbageRecordRepository.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GarbageRecordRepository extends JpaRepository<GarbageRecord, Long> {
    Page<GarbageRecord> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
```

#### KnowledgeArticleRepository.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.KnowledgeArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {
    Page<KnowledgeArticle> findByCategoryIdOrderByCreatedAtDesc(Long categoryId, Pageable pageable);
    Page<KnowledgeArticle> findByTitleContainingOrderByCreatedAtDesc(String title, Pageable pageable);
}
```

### 4. 语音识别组件

#### SpeechRecognitionComponent.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.component;

import com.alibaba.dashscope.audio.asr.*;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.File;

@Slf4j
@Component
public class SpeechRecognitionComponent {

    @Value("${aliyun.dashscope.api-key}")
    private String apiKey;

    /**
     * 语音识别方法
     *
     * @param audioFile 语音文件
     * @return 识别结果
     */
    public String recognizeSpeech(File audioFile) {
        try {
            // 创建识别任务
            RecognitionRequest request = RecognitionRequest.builder()
                    .apiKey(apiKey)
                    .model(RecognitionModel.MODEL_ASR_SCM)
                    .file(audioFile)
                    .build();
            
            // 执行识别
            SpeechRecognizer recognizer = new SpeechRecognizer();
            RecognitionResult result = recognizer.recognize(request);
            
            // 返回识别结果
            return result.getText();
        } catch (ApiException | NoApiKeyException e) {
            log.error("语音识别失败: {}", e.getMessage());
            return null;
        }
    }
}
```

### 5. 图像识别组件

#### ImageRecognitionComponent.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Slf4j
@Component
public class ImageRecognitionComponent {

    /**
     * 图像识别方法
     *
     * @param imageFile 图像文件
     * @return 识别结果
     */
    public String recognizeImage(MultipartFile imageFile) {
        try {
            // 将MultipartFile转换为字节数组
            byte[] imageData = imageFile.getBytes();
            
            // TODO: 调用实际的图像识别API
            // 这里只是一个示例，实际应该调用具体的图像识别服务
            
            // 模拟返回结果
            return "这是一个塑料瓶";
        } catch (IOException e) {
            log.error("图像识别失败: {}", e.getMessage());
            return null;
        }
    }
}
```

### 6. Service 层

#### GarbageService.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageItem;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GarbageService {

    @Autowired
    private GarbageItemRepository garbageItemRepository;

    /**
     * 根据名称搜索垃圾物品
     *
     * @param name 物品名称
     * @return 匹配的物品列表
     */
    public List<GarbageItem> searchItemsByName(String name) {
        return garbageItemRepository.findByNameContaining(name);
    }

    /**
     * 根据ID获取垃圾物品详情
     *
     * @param id 物品ID
     * @return 垃圾物品对象
     */
    public GarbageItem getItemById(Long id) {
        return garbageItemRepository.findById(id).orElse(null);
    }
}
```

#### RecordService.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.repository.GarbageRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class RecordService {

    @Autowired
    private GarbageRecordRepository recordRepository;

    /**
     * 保存查询记录
     *
     * @param record 查询记录
     * @return 保存后的记录
     */
    public GarbageRecord saveRecord(GarbageRecord record) {
        record.setCreatedAt(LocalDateTime.now());
        return recordRepository.save(record);
    }

    /**
     * 获取用户的查询记录
     *
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 记录分页列表
     */
    public Page<GarbageRecord> getUserRecords(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return recordRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }
}
```

#### KnowledgeService.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.KnowledgeArticle;
import com.atguigu.zhinenglajifenleizhushousheji.repository.KnowledgeArticleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeService {

    @Autowired
    private KnowledgeArticleRepository articleRepository;

    /**
     * 分页获取科普文章
     *
     * @param page 页码
     * @param size 每页大小
     * @return 文章分页列表
     */
    public Page<KnowledgeArticle> getArticles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return articleRepository.findAll(pageable);
    }

    /**
     * 根据分类获取科普文章
     *
     * @param categoryId 分类ID
     * @param page 页码
     * @param size 每页大小
     * @return 文章分页列表
     */
    public Page<KnowledgeArticle> getArticlesByCategory(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return articleRepository.findByCategoryIdOrderByCreatedAtDesc(categoryId, pageable);
    }

    /**
     * 根据标题搜索科普文章
     *
     * @param title 标题关键词
     * @param page 页码
     * @param size 每页大小
     * @return 文章分页列表
     */
    public Page<KnowledgeArticle> searchArticlesByTitle(String title, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return articleRepository.findByTitleContainingOrderByCreatedAtDesc(title, pageable);
    }

    /**
     * 获取文章详情
     *
     * @param id 文章ID
     * @return 文章对象
     */
    public KnowledgeArticle getArticleById(Long id) {
        return articleRepository.findById(id).orElse(null);
    }
}
```

### 7. Controller 层

#### GarbageController.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageItem;
import com.atguigu.zhinenglajifenleizhushousheji.service.GarbageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/garbage")
public class GarbageController {

    @Autowired
    private GarbageService garbageService;

    /**
     * 文字查询垃圾信息
     *
     * @param name 垃圾名称
     * @return 匹配的垃圾物品列表
     */
    @GetMapping("/search")
    public ResponseEntity<List<GarbageItem>> searchGarbage(@RequestParam String name) {
        List<GarbageItem> items = garbageService.searchItemsByName(name);
        return ResponseEntity.ok(items);
    }

    /**
     * 图像识别查询垃圾信息
     *
     * @param image 图像文件
     * @return 识别结果
     */
    @PostMapping("/recognize-image")
    public ResponseEntity<String> recognizeImage(@RequestParam("image") MultipartFile image) {
        // TODO: 实现图像识别逻辑
        String result = "识别结果示例";
        return ResponseEntity.ok(result);
    }

    /**
     * 语音识别查询垃圾信息
     *
     * @param voice 语音文件
     * @return 识别结果
     */
    @PostMapping("/recognize-voice")
    public ResponseEntity<String> recognizeVoice(@RequestParam("voice") MultipartFile voice) {
        // TODO: 实现语音识别逻辑
        String result = "语音识别结果示例";
        return ResponseEntity.ok(result);
    }
}
```

#### RecordController.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.GarbageRecord;
import com.atguigu.zhinenglajifenleizhushousheji.service.RecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/records")
public class RecordController {

    @Autowired
    private RecordService recordService;

    /**
     * 获取用户的查询记录
     *
     * @param userId 用户ID
     * @param page 页码，默认0
     * @param size 每页大小，默认10
     * @return 记录分页列表
     */
    @GetMapping("/{userId}")
    public ResponseEntity<Page<GarbageRecord>> getUserRecords(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<GarbageRecord> records = recordService.getUserRecords(userId, page, size);
        return ResponseEntity.ok(records);
    }

    /**
     * 保存查询记录
     *
     * @param record 查询记录
     * @return 保存后的记录
     */
    @PostMapping
    public ResponseEntity<GarbageRecord> saveRecord(@RequestBody GarbageRecord record) {
        GarbageRecord savedRecord = recordService.saveRecord(record);
        return ResponseEntity.ok(savedRecord);
    }
}
```

#### KnowledgeController.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.controller;

import com.atguigu.zhinenglajifenleizhushousheji.entity.KnowledgeArticle;
import com.atguigu.zhinenglajifenleizhushousheji.service.KnowledgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeService knowledgeService;

    /**
     * 分页获取科普文章
     *
     * @param page 页码，默认0
     * @param size 每页大小，默认10
     * @return 文章分页列表
     */
    @GetMapping
    public ResponseEntity<Page<KnowledgeArticle>> getArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<KnowledgeArticle> articles = knowledgeService.getArticles(page, size);
        return ResponseEntity.ok(articles);
    }

    /**
     * 根据分类获取科普文章
     *
     * @param categoryId 分类ID
     * @param page 页码，默认0
     * @param size 每页大小，默认10
     * @return 文章分页列表
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<KnowledgeArticle>> getArticlesByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<KnowledgeArticle> articles = knowledgeService.getArticlesByCategory(categoryId, page, size);
        return ResponseEntity.ok(articles);
    }

    /**
     * 搜索科普文章
     *
     * @param title 标题关键词
     * @param page 页码，默认0
     * @param size 每页大小，默认10
     * @return 文章分页列表
     */
    @GetMapping("/search")
    public ResponseEntity<Page<KnowledgeArticle>> searchArticles(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<KnowledgeArticle> articles = knowledgeService.searchArticlesByTitle(title, page, size);
        return ResponseEntity.ok(articles);
    }

    /**
     * 获取文章详情
     *
     * @param id 文章ID
     * @return 文章对象
     */
    @GetMapping("/{id}")
    public ResponseEntity<KnowledgeArticle> getArticle(@PathVariable Long id) {
        KnowledgeArticle article = knowledgeService.getArticleById(id);
        if (article != null) {
            return ResponseEntity.ok(article);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
```

### 8. 配置类

#### WebConfig.java
```java
package com.atguigu.zhinenglajifenleizhushousheji.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*");
    }
}
```

## 故障排除

### 1. Maven 编码问题

如果遇到类似以下错误：
```
java.lang.ClassNotFoundException: ?-Dfile.encoding=UTF-8
```

这是由于Windows系统默认编码与UTF-8不兼容导致的。这个问题可以通过以下几种方式解决：

#### 方案一：使用项目配置文件（推荐）
项目根目录下的`.mvn/jvm.config`文件已经配置了JVM参数：
```
-Dfile.encoding=UTF-8
```

#### 方案二：使用我们提供的批处理脚本
- mvn-clean.bat
- mvn-compile.bat
- mvn-package.bat
- mvn-install.bat
- mvn-run.bat
- mvn-refresh.bat

这些脚本会自动设置正确的编码和Java环境。

#### 方案三：在IntelliJ IDEA中配置Maven选项
1. 打开IntelliJ IDEA
2. 进入 `File` -> `Settings` (或 `IntelliJ IDEA` -> `Preferences` on macOS)
3. 导航到 `Build, Execution, Deployment` -> `Build Tools` -> `Maven`
4. 在 `Runner` 部分找到 `VM Options`
5. 添加 `-Dfile.encoding=UTF-8` 到VM选项中
6. 点击 `OK` 保存设置
7. 重新运行Maven命令

### 2. Java版本问题

如果发现Maven使用了错误的Java版本（如Java 8而不是Java 17），请执行以下操作：

1. 检查系统Java版本：
   ```bash
   java -version
   ```

2. 在批处理脚本中明确设置JAVA_HOME：
   ```bat
   set JAVA_HOME=C:\Program Files\Java\jdk-17.0.1
   ```

3. 或者在系统环境变量中设置JAVA_HOME：
   - 打开系统属性 -> 高级 -> 环境变量
   - 添加或修改JAVA_HOME变量，值为Java 17的安装路径

### 3. Lombok相关问题

如果遇到以下错误：
```
java: 程序包lombok.extern.slf4j不存在
```

请确保IDE中启用了Lombok插件，并且项目正确导入了Lombok依赖。

### 4. 数据库连接问题

如果遇到数据库连接问题，请检查以下几点：
1. MySQL服务是否启动
2. application.yml中的数据库配置是否正确
3. 数据库用户是否有足够的权限

### 5. 阿里云百炼API配置

如果使用阿里云百炼API，请确保：
1. 在application.yml中正确配置了API Key
2. 已经在阿里云控制台开通了相关服务
3. 网络连接正常
