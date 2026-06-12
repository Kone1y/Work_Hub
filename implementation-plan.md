# WorkHub 个人工作台 - 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建一个插件化全栈个人工具平台，MVP 包含书签收藏、智能笔记、番茄钟待办、网页爬虫 4 个工具模块

**Architecture:** Spring Boot 3 后端 + Vue 3 前端 + Python 爬虫微服务，通过插件接口实现模块化扩展，Docker Compose 统一部署

**Tech Stack:** Java 17, Spring Boot 3.2, MyBatis-Plus, MySQL 8, Redis, Vue 3, TypeScript, Element Plus, Pinia, Vite, Python 3.11, FastAPI, BeautifulSoup4, Selenium, Nginx, Docker Compose

---

## 进度总览

> **使用方式：** 每次新会话开始时，把这个文档给 Claude，说"继续 WorkHub 项目"即可。

**当前进度：** Phase 1-7 全部完成（MVP 功能 + 部署配置），待集成测试

| Phase | 内容 | Tasks | 状态 |
|-------|------|-------|------|
| Phase 1 | 项目脚手架与基础设施 | Task 1-5 | ✅ 已完成 |
| Phase 2 | 书签收藏模块 | Task 6-7 | ✅ 已完成 |
| Phase 3 | 智能笔记模块 | Task 8-9 | ✅ 已完成 |
| Phase 4 | 番茄钟 & 待办模块 | Task 10-11 | ✅ 已完成 |
| Phase 5 | 网页爬虫模块 | Task 12-14 | ✅ 已完成 |
| Phase 6 | AI 增强集成 | Task 15 | ✅ 已完成 |
| Phase 7 | 仪表盘与部署 | Task 16-17 | ✅ 已完成 |

**下次继续：** 集成测试（启动 MySQL/Redis → 启动后端 → 启动前端 → 启动爬虫服务 → 验证全部功能）

**当前环境状态：**
- Java 版本：21.0.4（Oracle JDK）
- Maven 版本：3.9.9
- Node.js 版本：20.18.1
- npm 版本：10.8.2
- Python 版本：3.12.7
- Docker 版本：28.5.2
- MySQL/Redis 运行状态：未启动（需 `docker-compose up -d mysql redis`）

---

## Phase 1: 项目脚手架与基础设施

### Task 1: 初始化 Spring Boot 后端项目

**Files:**
- Create: `workhub-server/pom.xml`
- Create: `workhub-server/src/main/java/com/workhub/WorkHubApplication.java`
- Create: `workhub-server/src/main/resources/application.yml`
- Create: `workhub-server/src/main/resources/application-dev.yml`

- [ ] **Step 1: 创建项目目录结构**

```bash
mkdir -p workhub-server/src/main/java/com/workhub
mkdir -p workhub-server/src/main/resources
mkdir -p workhub-server/src/test/java/com/workhub
```

- [ ] **Step 2: 编写 pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>

    <groupId>com.workhub</groupId>
    <artifactId>workhub-server</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <name>WorkHub Server</name>

    <properties>
        <java.version>17</java.version>
        <mybatis-plus.version>3.5.6</mybatis-plus.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
            <version>${mybatis-plus.version}</version>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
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

- [ ] **Step 3: 编写启动类**

```java
package com.workhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WorkHubApplication {
    public static void main(String[] args) {
        SpringApplication.run(WorkHubApplication.class, args);
    }
}
```

- [ ] **Step 4: 编写配置文件 application.yml**

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://${DB_HOST:localhost}:3306/${DB_NAME:workhub}?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:root123456}
    driver-class-name: com.mysql.cj.jdbc.Driver
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}

mybatis-plus:
  mapper-locations: classpath:/mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

workhub:
  scraper:
    service-url: ${SCRAPER_SERVICE_URL:http://localhost:8001}
  ai:
    enabled: ${AI_ENABLED:false}
    api-base-url: ${AI_API_BASE_URL:}
    api-key: ${AI_API_KEY:}
    model: ${AI_MODEL:gpt-4o-mini}
```

- [ ] **Step 5: 验证项目启动**

Run: `cd workhub-server && mvn spring-boot:run`
Expected: 应用启动成功，监听 8080 端口

- [ ] **Step 6: 初始化 Git 仓库并提交**

```bash
git init
echo "node_modules/\ntarget/\n.DS_Store\n*.class\n*.jar\n.env\n\n# IDE\n.idea/\n.vscode/\n*.iml\n" > .gitignore
git add .
git commit -m "feat: init Spring Boot project structure"
```

---

### Task 2: 统一响应与异常处理

**Files:**
- Create: `workhub-server/src/main/java/com/workhub/common/result/R.java`
- Create: `workhub-server/src/main/java/com/workhub/common/result/PageResult.java`
- Create: `workhub-server/src/main/java/com/workhub/common/exception/BusinessException.java`
- Create: `workhub-server/src/main/java/com/workhub/common/exception/GlobalExceptionHandler.java`

- [ ] **Step 1: 编写统一响应类 R.java**

```java
package com.workhub.common.result;

import lombok.Data;
import java.io.Serializable;

@Data
public class R<T> implements Serializable {
    private int code;
    private String message;
    private T data;

    private R(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> R<T> ok(T data) {
        return new R<>(200, "success", data);
    }

    public static <T> R<T> ok() {
        return new R<>(200, "success", null);
    }

    public static <T> R<T> fail(String message) {
        return new R<>(500, message, null);
    }

    public static <T> R<T> fail(int code, String message) {
        return new R<>(code, message, null);
    }
}
```

- [ ] **Step 2: 编写分页结果类 PageResult.java**

```java
package com.workhub.common.result;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class PageResult<T> implements Serializable {
    private List<T> records;
    private long total;
    private long current;
    private long size;

    public PageResult(List<T> records, long total, long current, long size) {
        this.records = records;
        this.total = total;
        this.current = current;
        this.size = size;
    }
}
```

- [ ] **Step 3: 编写业务异常类 BusinessException.java**

```java
package com.workhub.common.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
```

- [ ] **Step 4: 编写全局异常处理器 GlobalExceptionHandler.java**

```java
package com.workhub.common.exception;

import com.workhub.common.result.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusinessException(BusinessException e) {
        log.warn("Business exception: {}", e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数校验失败");
        return R.fail(400, message);
    }

    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e) {
        log.error("Unexpected exception", e);
        return R.fail("服务器内部错误");
    }
}
```

- [ ] **Step 5: 编写测试验证异常处理**

```java
package com.workhub.common.exception;

import com.workhub.common.result.R;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn404ForUnknownEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/nonexistent"))
                .andExpect(status().isNotFound());
    }
}
```

- [ ] **Step 6: 提交**

```bash
git add workhub-server/
git commit -m "feat: add unified response, pagination, and exception handling"
```

---

### Task 3: 插件系统核心

**Files:**
- Create: `workhub-server/src/main/java/com/workhub/plugin/WorkHubPlugin.java`
- Create: `workhub-server/src/main/java/com/workhub/plugin/PluginRegistry.java`
- Create: `workhub-server/src/main/java/com/workhub/plugin/PluginController.java`

- [ ] **Step 1: 编写插件接口**

```java
package com.workhub.plugin;

public interface WorkHubPlugin {
    String getId();
    String getName();
    String getIcon();
    String getRoute();
    boolean isVisible();
    int getOrder();
}
```

- [ ] **Step 2: 编写插件注册中心**

```java
package com.workhub.plugin;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class PluginRegistry {

    private final List<WorkHubPlugin> plugins;

    public PluginRegistry(List<WorkHubPlugin> pluginBeans) {
        this.plugins = new ArrayList<>(pluginBeans);
    }

    @PostConstruct
    public void init() {
        plugins.sort(Comparator.comparingInt(WorkHubPlugin::getOrder));
    }

    public List<WorkHubPlugin> getAllPlugins() {
        return plugins.stream()
                .filter(WorkHubPlugin::isVisible)
                .toList();
    }
}
```

- [ ] **Step 3: 编写插件列表 API**

```java
package com.workhub.plugin;

import com.workhub.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/plugins")
@RequiredArgsConstructor
public class PluginController {

    private final PluginRegistry pluginRegistry;

    @GetMapping
    public R<List<WorkHubPlugin>> listPlugins() {
        return R.ok(pluginRegistry.getAllPlugins());
    }
}
```

- [ ] **Step 4: 提交**

```bash
git add workhub-server/
git commit -m "feat: implement plugin system with registry and API"
```

---

### Task 4: 初始化 Vue 3 前端项目

**Files:**
- Create: 使用 Vite 创建 Vue 3 项目
- Create: `workhub-web/package.json`
- Create: `workhub-web/src/router/index.ts`
- Create: `workhub-web/src/stores/plugins.ts`
- Create: `workhub-web/src/api/request.ts`
- Create: `workhub-web/src/layouts/AppLayout.vue`
- Create: `workhub-web/src/layouts/Sidebar.vue`
- Create: `workhub-web/src/layouts/Header.vue`
- Create: `workhub-web/src/views/DashboardView.vue`

- [ ] **Step 1: 创建 Vue 3 项目**

```bash
cd workhub-web 2>/dev/null || npm create vite@latest workhub-web -- --template vue-ts
cd workhub-web
npm install
npm install element-plus @element-plus/icons-vue vue-router pinia axios md-editor-v3
npm install -D unplugin-auto-import unplugin-vue-components
```

- [ ] **Step 2: 配置 vite.config.ts**

```typescript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import path from 'path'

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
      imports: ['vue', 'vue-router', 'pinia'],
      dts: 'src/auto-imports.d.ts',
    }),
    Components({
      resolvers: [ElementPlusResolver()],
      dts: 'src/components.d.ts',
    }),
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src'),
    },
  },
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
```

- [ ] **Step 3: 编写 API 请求封装 src/api/request.ts**

```typescript
import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api/v1',
  timeout: 30000,
})

request.interceptors.response.use(
  (response) => {
    const { code, message, data } = response.data
    if (code === 200) return data
    ElMessage.error(message || '请求失败')
    return Promise.reject(new Error(message))
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
```

- [ ] **Step 4: 编写插件 Store src/stores/plugins.ts**

```typescript
import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/api/request'

export interface WorkHubPlugin {
  id: string
  name: string
  icon: string
  route: string
  visible: boolean
  order: number
}

export const usePluginStore = defineStore('plugins', () => {
  const plugins = ref<WorkHubPlugin[]>([])
  const loaded = ref(false)

  async function fetchPlugins() {
    plugins.value = await request.get('/plugins')
    loaded.value = true
  }

  return { plugins, loaded, fetchPlugins }
})
```

- [ ] **Step 5: 编写路由配置 src/router/index.ts**

```typescript
import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: () => import('@/layouts/AppLayout.vue'),
      children: [
        { path: '', component: () => import('@/views/DashboardView.vue') },
        { path: 'bookmarks', component: () => import('@/views/bookmarks/BookmarkView.vue') },
        { path: 'notes', component: () => import('@/views/notes/NoteView.vue') },
        { path: 'notes/:id', component: () => import('@/views/notes/NoteEditView.vue') },
        { path: 'pomodoro', component: () => import('@/views/pomodoro/PomodoroView.vue') },
        { path: 'scraper', component: () => import('@/views/scraper/ScraperView.vue') },
      ],
    },
  ],
})

export default router
```

- [ ] **Step 6: 编写主布局 src/layouts/AppLayout.vue**

```vue
<template>
  <el-container class="app-layout">
    <el-aside width="220px">
      <Sidebar />
    </el-aside>
    <el-container>
      <el-header>
        <Header />
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'
import { onMounted } from 'vue'
import { usePluginStore } from '@/stores/plugins'

const pluginStore = usePluginStore()
onMounted(() => pluginStore.fetchPlugins())
</script>

<style scoped>
.app-layout {
  height: 100vh;
}
.el-aside {
  border-right: 1px solid var(--el-border-color-light);
  overflow-y: auto;
}
.el-header {
  border-bottom: 1px solid var(--el-border-color-light);
  display: flex;
  align-items: center;
  padding: 0 20px;
}
.el-main {
  overflow-y: auto;
}
</style>
```

- [ ] **Step 7: 编写侧边栏 src/layouts/Sidebar.vue**

```vue
<template>
  <div class="sidebar">
    <div class="logo">WorkHub</div>
    <el-menu :default-active="currentRoute" router>
      <el-menu-item index="/">
        <el-icon><DataBoard /></el-icon>
        <span>仪表盘</span>
      </el-menu-item>
      <el-menu-item
        v-for="plugin in pluginStore.plugins"
        :key="plugin.id"
        :index="'/' + plugin.route"
      >
        <el-icon><component :is="plugin.icon" /></el-icon>
        <span>{{ plugin.name }}</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { usePluginStore } from '@/stores/plugins'
import { DataBoard } from '@element-plus/icons-vue'

const route = useRoute()
const pluginStore = usePluginStore()
const currentRoute = computed(() => route.path)
</script>

<style scoped>
.logo {
  font-size: 20px;
  font-weight: bold;
  text-align: center;
  padding: 20px 0;
  color: var(--el-color-primary);
}
.sidebar {
  height: 100%;
}
</style>
```

- [ ] **Step 8: 编写顶部栏 src/layouts/Header.vue**

```vue
<template>
  <div class="header">
    <h2>WorkHub 个人工作台</h2>
  </div>
</template>

<style scoped>
.header {
  width: 100%;
}
.header h2 {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
}
</style>
```

- [ ] **Step 9: 编写仪表盘占位页 src/views/DashboardView.vue**

```vue
<template>
  <div>
    <h1>仪表盘</h1>
    <p>欢迎使用 WorkHub 个人工作台</p>
  </div>
</template>
```

- [ ] **Step 10: 创建各模块占位页面**

```bash
mkdir -p src/views/{bookmarks,notes,pomodoro,scraper}
```

为每个目录创建占位 Vue 文件（如 `BookmarkView.vue`、`NoteView.vue` 等），内容为模块名称标题。

- [ ] **Step 11: 验证前端启动**

Run: `cd workhub-web && npm run dev`
Expected: 浏览器打开 http://localhost:5173，看到 WorkHub 布局和侧边栏

- [ ] **Step 12: 提交**

```bash
git add workhub-web/
git commit -m "feat: init Vue 3 frontend with layout and plugin routing"
```

---

### Task 5: 数据库初始化脚本

**Files:**
- Create: `docker/init-db/init.sql`

- [ ] **Step 1: 编写建表 SQL**

```sql
CREATE DATABASE IF NOT EXISTS workhub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE workhub;

-- 书签表
CREATE TABLE bookmark (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    url VARCHAR(2048) NOT NULL,
    title VARCHAR(512),
    description VARCHAR(2048),
    favicon_url VARCHAR(512),
    cover_image VARCHAR(512),
    is_starred TINYINT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE bookmark_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    bookmark_id BIGINT NOT NULL,
    name VARCHAR(64) NOT NULL,
    INDEX idx_bookmark_id (bookmark_id),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 笔记表
CREATE TABLE note (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(256) NOT NULL,
    content LONGTEXT,
    summary VARCHAR(1024),
    folder_id BIGINT,
    word_count INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FULLTEXT INDEX ft_title_content (title, content)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE note_folder (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    parent_id BIGINT,
    sort_order INT DEFAULT 0,
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE note_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    note_id BIGINT NOT NULL,
    name VARCHAR(64) NOT NULL,
    INDEX idx_note_id (note_id),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 待办表
CREATE TABLE todo (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(256) NOT NULL,
    description VARCHAR(1024),
    priority ENUM('high', 'medium', 'low') DEFAULT 'medium',
    due_date DATE,
    completed TINYINT DEFAULT 0,
    completed_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 番茄钟记录表
CREATE TABLE pomodoro_session (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    todo_id BIGINT,
    duration INT NOT NULL COMMENT '实际时长(秒)',
    type ENUM('work', 'short_break', 'long_break') NOT NULL,
    completed TINYINT DEFAULT 0,
    started_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    ended_at DATETIME,
    INDEX idx_started_at (started_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 爬虫任务表
CREATE TABLE scraper_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    url VARCHAR(2048) NOT NULL,
    extract_mode ENUM('css', 'xpath', 'table', 'fulltext') NOT NULL,
    extract_rule TEXT COMMENT 'CSS选择器/XPath表达式',
    status ENUM('pending', 'running', 'completed', 'failed') DEFAULT 'pending',
    result_count INT DEFAULT 0,
    error_message VARCHAR(1024),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE scraper_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    row_index INT NOT NULL,
    data JSON NOT NULL COMMENT '提取的数据行',
    INDEX idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

- [ ] **Step 2: 编写 Docker Compose 文件**

Create: `docker-compose.yml`

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: workhub-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root123456
      MYSQL_DATABASE: workhub
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql
      - ./docker/init-db:/docker-entrypoint-initdb.d
    command: --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci

  redis:
    image: redis:7-alpine
    container_name: workhub-redis
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data

volumes:
  mysql-data:
  redis-data:
```

- [ ] **Step 3: 创建 .env.example**

```
DB_PASSWORD=root123456
AI_ENABLED=false
AI_API_BASE_URL=https://api.openai.com/v1
AI_API_KEY=
AI_MODEL=gpt-4o-mini
SCRAPER_SERVICE_URL=http://localhost:8001
```

- [ ] **Step 4: 验证数据库和 Redis 启动**

Run: `docker-compose up -d mysql redis`
Expected: 两个容器正常运行，MySQL 可连接

- [ ] **Step 5: 提交**

```bash
git add docker/ docker-compose.yml .env.example
git commit -m "feat: add database schema and Docker Compose for MySQL and Redis"
```

---

## Phase 2: 书签收藏模块

### Task 6: 书签模块后端

**Files:**
- Create: `workhub-server/src/main/java/com/workhub/bookmark/entity/Bookmark.java`
- Create: `workhub-server/src/main/java/com/workhub/bookmark/entity/BookmarkTag.java`
- Create: `workhub-server/src/main/java/com/workhub/bookmark/mapper/BookmarkMapper.java`
- Create: `workhub-server/src/main/java/com/workhub/bookmark/mapper/BookmarkTagMapper.java`
- Create: `workhub-server/src/main/java/com/workhub/bookmark/service/BookmarkService.java`
- Create: `workhub-server/src/main/java/com/workhub/bookmark/service/impl/BookmarkServiceImpl.java`
- Create: `workhub-server/src/main/java/com/workhub/bookmark/controller/BookmarkController.java`
- Create: `workhub-server/src/main/java/com/workhub/bookmark/plugin/BookmarkPlugin.java`

- [ ] **Step 1: 编写测试用例**

```java
package com.workhub.bookmark.controller;

import com.workhub.WorkHubApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = WorkHubApplication.class)
@AutoConfigureMockMvc
class BookmarkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateBookmark() throws Exception {
        mockMvc.perform(post("/api/v1/bookmarks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"https://example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url").value("https://example.com"));
    }

    @Test
    void shouldListBookmarks() throws Exception {
        mockMvc.perform(get("/api/v1/bookmarks")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records").isArray());
    }
}
```

- [ ] **Step 2: 编写 Entity 类 Bookmark.java**

```java
package com.workhub.bookmark.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("bookmark")
public class Bookmark {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String url;
    private String title;
    private String description;
    private String faviconUrl;
    private String coverImage;
    private Boolean isStarred;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
```

- [ ] **Step 3: 编写 BookmarkTag.java**

```java
package com.workhub.bookmark.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("bookmark_tag")
public class BookmarkTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long bookmarkId;
    private String name;
}
```

- [ ] **Step 4: 编写 Mapper**

```java
package com.workhub.bookmark.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.workhub.bookmark.entity.Bookmark;
import com.workhub.bookmark.entity.BookmarkTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BookmarkMapper extends BaseMapper<Bookmark> {
}

@Mapper
public interface BookmarkTagMapper extends BaseMapper<BookmarkTag> {
    @Select("SELECT DISTINCT name FROM bookmark_tag ORDER BY name")
    List<String> findAllTagNames();
}
```

- [ ] **Step 5: 编写 Service 接口和实现**

```java
package com.workhub.bookmark.service;

import com.workhub.bookmark.entity.Bookmark;
import com.workhub.common.result.PageResult;
import java.util.List;

public interface BookmarkService {
    Bookmark create(String url, List<String> tags);
    PageResult<Bookmark> list(int page, int size, String keyword, String tag);
    Bookmark getById(Long id);
    void update(Long id, String title, List<String> tags);
    void delete(Long id);
    void toggleStar(Long id);
    List<String> getAllTags();
}
```

```java
package com.workhub.bookmark.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.workhub.bookmark.entity.Bookmark;
import com.workhub.bookmark.entity.BookmarkTag;
import com.workhub.bookmark.mapper.BookmarkMapper;
import com.workhub.bookmark.mapper.BookmarkTagMapper;
import com.workhub.bookmark.service.BookmarkService;
import com.workhub.common.exception.BusinessException;
import com.workhub.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookmarkServiceImpl implements BookmarkService {

    private final BookmarkMapper bookmarkMapper;
    private final BookmarkTagMapper bookmarkTagMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    @Transactional
    public Bookmark create(String url, List<String> tags) {
        Bookmark bookmark = new Bookmark();
        bookmark.setUrl(url);
        bookmark.setIsStarred(false);
        bookmark.setCreatedAt(LocalDateTime.now());
        bookmark.setUpdatedAt(LocalDateTime.now());

        // 自动抓取网页元数据
        fetchMetadata(bookmark);

        bookmarkMapper.insert(bookmark);

        // 保存标签
        if (tags != null) {
            for (String tagName : tags) {
                BookmarkTag tag = new BookmarkTag();
                tag.setBookmarkId(bookmark.getId());
                tag.setName(tagName.trim());
                bookmarkTagMapper.insert(tag);
            }
        }

        return bookmark;
    }

    private void fetchMetadata(Bookmark bookmark) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(java.net.URI.create(bookmark.getUrl()))
                    .timeout(java.time.Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String html = response.body();
                bookmark.setTitle(extractTag(html, "title"));
                bookmark.setDescription(extractMetaDescription(html));
                bookmark.setFaviconUrl(extractFavicon(html, bookmark.getUrl()));
            }
        } catch (Exception e) {
            // 元数据抓取失败不影响书签创建
            bookmark.setTitle(bookmark.getUrl());
        }
    }

    private String extractTag(String html, String tag) {
        String open = "<" + tag;
        String close = "</" + tag + ">";
        int start = html.indexOf(open);
        if (start < 0) return null;
        start = html.indexOf(">", start);
        if (start < 0) return null;
        start++;
        int end = html.indexOf(close, start);
        if (end < 0) return null;
        return html.substring(start, end).trim();
    }

    private String extractMetaDescription(String html) {
        int idx = html.indexOf("name=\"description\"");
        if (idx < 0) idx = html.indexOf("name='description'");
        if (idx < 0) return null;
        int contentStart = html.indexOf("content=\"", idx);
        if (contentStart < 0) return null;
        contentStart += 9;
        int contentEnd = html.indexOf("\"", contentStart);
        if (contentEnd < 0) return null;
        return html.substring(contentStart, contentEnd).trim();
    }

    private String extractFavicon(String html, String pageUrl) {
        int idx = html.indexOf("rel=\"icon\"");
        if (idx < 0) idx = html.indexOf("rel='icon'");
        if (idx < 0) return null;
        int hrefStart = html.indexOf("href=\"", Math.max(0, idx - 100));
        if (hrefStart < 0) return null;
        hrefStart += 6;
        int hrefEnd = html.indexOf("\"", hrefStart);
        if (hrefEnd < 0) return null;
        String href = html.substring(hrefStart, hrefEnd);
        if (href.startsWith("//")) return "https:" + href;
        if (href.startsWith("/")) {
            try {
                java.net.URI base = new java.net.URI(pageUrl);
                return base.getScheme() + "://" + base.getHost() + href;
            } catch (Exception e) {
                return null;
            }
        }
        return href;
    }

    @Override
    public PageResult<Bookmark> list(int page, int size, String keyword, String tag) {
        LambdaQueryWrapper<Bookmark> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Bookmark::getTitle, keyword)
                   .or().like(Bookmark::getUrl, keyword);
        }
        if (tag != null && !tag.isBlank()) {
            wrapper.inSql(Bookmark::getId,
                    "SELECT bookmark_id FROM bookmark_tag WHERE name = '" + tag + "'");
        }
        wrapper.orderByDesc(Bookmark::getCreatedAt);

        Page<Bookmark> result = bookmarkMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(),
                result.getCurrent(), result.getSize());
    }

    @Override
    public Bookmark getById(Long id) {
        Bookmark bookmark = bookmarkMapper.selectById(id);
        if (bookmark == null) throw new BusinessException("书签不存在");
        return bookmark;
    }

    @Override
    @Transactional
    public void update(Long id, String title, List<String> tags) {
        Bookmark bookmark = getById(id);
        if (title != null) bookmark.setTitle(title);
        bookmark.setUpdatedAt(LocalDateTime.now());
        bookmarkMapper.updateById(bookmark);

        if (tags != null) {
            bookmarkTagMapper.delete(new LambdaQueryWrapper<BookmarkTag>()
                    .eq(BookmarkTag::getBookmarkId, id));
            for (String tagName : tags) {
                BookmarkTag tag = new BookmarkTag();
                tag.setBookmarkId(id);
                tag.setName(tagName.trim());
                bookmarkTagMapper.insert(tag);
            }
        }
    }

    @Override
    public void delete(Long id) {
        getById(id);
        bookmarkMapper.deleteById(id);
        bookmarkTagMapper.delete(new LambdaQueryWrapper<BookmarkTag>()
                .eq(BookmarkTag::getBookmarkId, id));
    }

    @Override
    public void toggleStar(Long id) {
        Bookmark bookmark = getById(id);
        bookmark.setIsStarred(!bookmark.getIsStarred());
        bookmarkMapper.updateById(bookmark);
    }

    @Override
    public List<String> getAllTags() {
        return bookmarkTagMapper.findAllTagNames();
    }
}
```

- [ ] **Step 6: 编写 Controller**

```java
package com.workhub.bookmark.controller;

import com.workhub.bookmark.entity.Bookmark;
import com.workhub.bookmark.service.BookmarkService;
import com.workhub.common.result.R;
import com.workhub.common.result.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;

    @GetMapping
    public R<PageResult<Bookmark>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tag) {
        return R.ok(bookmarkService.list(page, size, keyword, tag));
    }

    @PostMapping
    public R<Bookmark> create(@RequestBody CreateBookmarkRequest req) {
        return R.ok(bookmarkService.create(req.getUrl(), req.getTags()));
    }

    @GetMapping("/{id}")
    public R<Bookmark> getById(@PathVariable Long id) {
        return R.ok(bookmarkService.getById(id));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody UpdateBookmarkRequest req) {
        bookmarkService.update(id, req.getTitle(), req.getTags());
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        bookmarkService.delete(id);
        return R.ok();
    }

    @PostMapping("/{id}/star")
    public R<Void> toggleStar(@PathVariable Long id) {
        bookmarkService.toggleStar(id);
        return R.ok();
    }

    @GetMapping("/tags")
    public R<List<String>> getAllTags() {
        return R.ok(bookmarkService.getAllTags());
    }

    @lombok.Data
    public static class CreateBookmarkRequest {
        private String url;
        private List<String> tags;
    }

    @lombok.Data
    public static class UpdateBookmarkRequest {
        private String title;
        private List<String> tags;
    }
}
```

- [ ] **Step 7: 编写书签插件注册 BookmarkPlugin.java**

```java
package com.workhub.bookmark.plugin;

import com.workhub.plugin.WorkHubPlugin;
import org.springframework.stereotype.Component;

@Component
public class BookmarkPlugin implements WorkHubPlugin {
    @Override
    public String getId() { return "bookmarks"; }

    @Override
    public String getName() { return "书签收藏"; }

    @Override
    public String getIcon() { return "Bookmark"; }

    @Override
    public String getRoute() { return "bookmarks"; }

    @Override
    public boolean isVisible() { return true; }

    @Override
    public int getOrder() { return 1; }
}
```

- [ ] **Step 8: 运行测试验证**

Run: `cd workhub-server && mvn test -pl . -Dtest=BookmarkControllerTest`
Expected: 测试通过

- [ ] **Step 9: 提交**

```bash
git add workhub-server/
git commit -m "feat: implement bookmark module with CRUD, metadata fetch, and plugin registration"
```

---

### Task 7: 书签模块前端

**Files:**
- Create: `workhub-web/src/views/bookmarks/BookmarkView.vue`
- Create: `workhub-web/src/api/bookmark.ts`

- [ ] **Step 1: 编写 API 封装 src/api/bookmark.ts**

```typescript
import request from './request'

export interface Bookmark {
  id: number
  url: string
  title: string
  description: string
  faviconUrl: string
  isStarred: boolean
  createdAt: string
  tags?: string[]
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export function getBookmarks(params: {
  page: number
  size: number
  keyword?: string
  tag?: string
}) {
  return request.get<any, PageResult<Bookmark>>('/bookmarks', { params })
}

export function createBookmark(url: string, tags?: string[]) {
  return request.post<any, Bookmark>('/bookmarks', { url, tags })
}

export function deleteBookmark(id: number) {
  return request.delete(`/bookmarks/${id}`)
}

export function toggleStar(id: number) {
  return request.post(`/bookmarks/${id}/star`)
}

export function getTags() {
  return request.get<any, string[]>('/bookmarks/tags')
}
```

- [ ] **Step 2: 编写书签页面 BookmarkView.vue**

```vue
<template>
  <div class="bookmark-view">
    <div class="toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索书签..."
        clearable
        style="width: 300px"
        @keyup.enter="search"
      />
      <el-select v-model="selectedTag" placeholder="按标签筛选" clearable style="width: 150px" @change="search">
        <el-option v-for="tag in tags" :key="tag" :label="tag" :value="tag" />
      </el-select>
      <el-button type="primary" @click="showAddDialog = true">添加书签</el-button>
    </div>

    <el-table :data="bookmarks" stripe>
      <el-table-column prop="faviconUrl" width="50" label="">
        <template #default="{ row }">
          <img v-if="row.faviconUrl" :src="row.faviconUrl" style="width:16px;height:16px" />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="200">
        <template #default="{ row }">
          <a :href="row.url" target="_blank" class="bookmark-link">{{ row.title || row.url }}</a>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="添加时间" width="180" />
      <el-table-column width="100" label="操作">
        <template #default="{ row }">
          <el-button link @click="handleToggleStar(row)">
            <el-icon :color="row.isStarred ? '#e6a23c' : ''"><Star /></el-icon>
          </el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="currentPage"
      :total="total"
      :page-size="pageSize"
      layout="total, prev, pager, next"
      @current-change="fetchBookmarks"
    />

    <el-dialog v-model="showAddDialog" title="添加书签" width="480px">
      <el-form :model="addForm">
        <el-form-item label="网址">
          <el-input v-model="addForm.url" placeholder="https://example.com" />
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="addForm.tags" multiple filterable allow-create placeholder="输入标签" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAdd">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import { getBookmarks, createBookmark, deleteBookmark, toggleStar, getTags, type Bookmark } from '@/api/bookmark'

const bookmarks = ref<Bookmark[]>([])
const tags = ref<string[]>([])
const currentPage = ref(1)
const total = ref(0)
const pageSize = ref(20)
const searchKeyword = ref('')
const selectedTag = ref('')
const showAddDialog = ref(false)
const addForm = ref({ url: '', tags: [] as string[] })

async function fetchBookmarks() {
  const result = await getBookmarks({
    page: currentPage.value,
    size: pageSize.value,
    keyword: searchKeyword.value || undefined,
    tag: selectedTag.value || undefined,
  })
  bookmarks.value = result.records
  total.value = result.total
}

async function fetchTags() {
  tags.value = await getTags()
}

function search() {
  currentPage.value = 1
  fetchBookmarks()
}

async function handleAdd() {
  if (!addForm.value.url) {
    ElMessage.warning('请输入网址')
    return
  }
  await createBookmark(addForm.value.url, addForm.value.tags)
  ElMessage.success('添加成功')
  showAddDialog.value = false
  addForm.value = { url: '', tags: [] }
  fetchBookmarks()
  fetchTags()
}

async function handleToggleStar(row: Bookmark) {
  await toggleStar(row.id)
  row.isStarred = !row.isStarred
}

async function handleDelete(row: Bookmark) {
  await ElMessageBox.confirm('确认删除这个书签？', '确认')
  await deleteBookmark(row.id)
  ElMessage.success('删除成功')
  fetchBookmarks()
}

onMounted(() => {
  fetchBookmarks()
  fetchTags()
})
</script>

<style scoped>
.bookmark-view { padding: 20px; }
.toolbar { display: flex; gap: 12px; margin-bottom: 20px; align-items: center; }
.bookmark-link { color: var(--el-color-primary); text-decoration: none; }
.bookmark-link:hover { text-decoration: underline; }
</style>
```

- [ ] **Step 3: 验证书签功能**

Run: `cd workhub-web && npm run dev`
Expected: 浏览器中访问书签页面，可以添加、搜索、删除书签

- [ ] **Step 4: 提交**

```bash
git add workhub-web/
git commit -m "feat: implement bookmark frontend with CRUD and tag filtering"
```

---

## Phase 3: 智能笔记模块

### Task 8: 笔记模块后端

**Files:**
- Create: `workhub-server/src/main/java/com/workhub/note/entity/Note.java`
- Create: `workhub-server/src/main/java/com/workhub/note/entity/NoteFolder.java`
- Create: `workhub-server/src/main/java/com/workhub/note/entity/NoteTag.java`
- Create: `workhub-server/src/main/java/com/workhub/note/mapper/NoteMapper.java`
- Create: `workhub-server/src/main/java/com/workhub/note/mapper/NoteFolderMapper.java`
- Create: `workhub-server/src/main/java/com/workhub/note/mapper/NoteTagMapper.java`
- Create: `workhub-server/src/main/java/com/workhub/note/service/NoteService.java`
- Create: `workhub-server/src/main/java/com/workhub/note/service/impl/NoteServiceImpl.java`
- Create: `workhub-server/src/main/java/com/workhub/note/controller/NoteController.java`
- Create: `workhub-server/src/main/java/com/workhub/note/plugin/NotePlugin.java`

- [ ] **Step 1: 编写测试用例**

```java
package com.workhub.note.controller;

import com.workhub.WorkHubApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = WorkHubApplication.class)
@AutoConfigureMockMvc
class NoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateNote() throws Exception {
        mockMvc.perform(post("/api/v1/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Test Note\",\"content\":\"Hello World\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Test Note"));
    }

    @Test
    void shouldListNotes() throws Exception {
        mockMvc.perform(get("/api/v1/notes?page=1&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records").isArray());
    }
}
```

- [ ] **Step 2: 编写 Entity 类（Note、NoteFolder、NoteTag）**

结构与书签模块类似，使用 MyBatis-Plus 注解映射数据库字段。

- [ ] **Step 3: 编写 Mapper、Service、Controller**

实现笔记的 CRUD、文件夹管理、标签管理。搜索使用 MySQL FULLTEXT 索引。
API 路由: `/api/v1/notes`、`/api/v1/notes/folders`、`/api/v1/notes/tags`

- [ ] **Step 4: 编写 NotePlugin.java 注册到插件系统**

```java
@Component
public class NotePlugin implements WorkHubPlugin {
    @Override public String getId() { return "notes"; }
    @Override public String getName() { return "智能笔记"; }
    @Override public String getIcon() { return "Notebook"; }
    @Override public String getRoute() { return "notes"; }
    @Override public boolean isVisible() { return true; }
    @Override public int getOrder() { return 2; }
}
```

- [ ] **Step 5: 运行测试**

Run: `cd workhub-server && mvn test -Dtest=NoteControllerTest`
Expected: 测试通过

- [ ] **Step 6: 提交**

```bash
git add workhub-server/
git commit -m "feat: implement note module with folders, tags, and full-text search"
```

---

### Task 9: 笔记模块前端

**Files:**
- Create: `workhub-web/src/views/notes/NoteView.vue`
- Create: `workhub-web/src/views/notes/NoteEditView.vue`
- Create: `workhub-web/src/api/note.ts`

- [ ] **Step 1: 安装 Markdown 编辑器组件**

```bash
cd workhub-web
npm install md-editor-v3
```

- [ ] **Step 2: 编写笔记列表页 NoteView.vue**

左侧文件夹树 + 右侧笔记列表 + 顶部搜索栏。点击笔记跳转到编辑页。

- [ ] **Step 3: 编写笔记编辑页 NoteEditView.vue**

使用 md-editor-v3 组件，支持 Markdown 实时预览、代码高亮。包含标题编辑、标签管理、保存/删除按钮。

- [ ] **Step 4: 编写 API 封装 note.ts**

封装笔记 CRUD、文件夹 CRUD、标签查询等 API。

- [ ] **Step 5: 验证笔记功能**

Expected: 可以创建文件夹、创建笔记、编辑 Markdown 内容并实时预览、按标签搜索

- [ ] **Step 6: 提交**

```bash
git add workhub-web/
git commit -m "feat: implement note frontend with Markdown editor and folder navigation"
```

---

## Phase 4: 番茄钟 & 待办模块

### Task 10: 番茄钟模块后端

**Files:**
- Create: `workhub-server/src/main/java/com/workhub/pomodoro/entity/Todo.java`
- Create: `workhub-server/src/main/java/com/workhub/pomodoro/entity/PomodoroSession.java`
- Create: `workhub-server/src/main/java/com/workhub/pomodoro/service/PomodoroService.java`
- Create: `workhub-server/src/main/java/com/workhub/pomodoro/service/impl/PomodoroServiceImpl.java`
- Create: `workhub-server/src/main/java/com/workhub/pomodoro/controller/PomodoroController.java`
- Create: `workhub-server/src/main/java/com/workhub/pomodoro/controller/TodoController.java`
- Create: `workhub-server/src/main/java/com/workhub/pomodoro/plugin/PomodoroPlugin.java`

- [ ] **Step 1: 编写测试用例**

```java
@SpringBootTest(classes = WorkHubApplication.class)
@AutoConfigureMockMvc
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateTodo() throws Exception {
        mockMvc.perform(post("/api/v1/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"测试任务\",\"priority\":\"high\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("测试任务"));
    }
}
```

- [ ] **Step 2: 编写 Entity、Mapper、Service、Controller**

待办 CRUD：`/api/v1/todos`
番茄钟：`/api/v1/pomodoro/start`、`/api/v1/pomodoro/stop`、`/api/v1/pomodoro/current`
统计：`/api/v1/pomodoro/stats?period=day|week|month`

- [ ] **Step 3: 编写 PomodoroPlugin.java**

```java
@Component
public class PomodoroPlugin implements WorkHubPlugin {
    @Override public String getId() { return "pomodoro"; }
    @Override public String getName() { return "番茄钟"; }
    @Override public String getIcon() { return "Timer"; }
    @Override public String getRoute() { return "pomodoro"; }
    @Override public boolean isVisible() { return true; }
    @Override public int getOrder() { return 3; }
}
```

- [ ] **Step 4: 运行测试并提交**

```bash
git add workhub-server/
git commit -m "feat: implement pomodoro and todo modules with session tracking and stats"
```

---

### Task 11: 番茄钟模块前端

**Files:**
- Create: `workhub-web/src/views/pomodoro/PomodoroView.vue`
- Create: `workhub-web/src/api/pomodoro.ts`

- [ ] **Step 1: 编写番茄钟页面**

左侧：大号倒计时显示 + 开始/暂停/重置按钮 + 模式选择（25min工作/5min休息/15min长休息）
右侧：待办列表 + 今日统计（专注时间、完成任务数）

- [ ] **Step 2: 编写 API 封装**

```typescript
export function createTodo(title: string, priority: string, dueDate?: string) { ... }
export function toggleTodo(id: number) { ... }
export function startPomodoro(todoId?: number, type: string) { ... }
export function stopPomodoro() { ... }
export function getPomodoroStats(period: string) { ... }
```

- [ ] **Step 3: 验证番茄钟功能**

Expected: 计时器正常工作、待办可添加/完成、统计数据正确

- [ ] **Step 4: 提交**

```bash
git add workhub-web/
git commit -m "feat: implement pomodoro frontend with timer, todo list, and stats"
```

---

## Phase 5: 网页爬虫模块

### Task 12: Python 爬虫微服务

**Files:**
- Create: `scraper-service/requirements.txt`
- Create: `scraper-service/main.py`
- Create: `scraper-service/scraper/fetcher.py`
- Create: `scraper-service/scraper/extractor.py`
- Create: `scraper-service/Dockerfile`

- [ ] **Step 1: 创建 Python 项目结构**

```bash
mkdir -p scraper-service/scraper
```

- [ ] **Step 2: 编写 requirements.txt**

```
fastapi==0.110.0
uvicorn==0.29.0
httpx==0.27.0
beautifulsoup4==4.12.3
lxml==5.1.0
selenium==4.19.0
```

- [ ] **Step 3: 编写爬虫核心 fetcher.py**

```python
import httpx
from bs4 import BeautifulSoup
from selenium import webdriver
from selenium.webdriver.chrome.options import Options
import asyncio

async def fetch_page(url: str, timeout: int = 15) -> str:
    async with httpx.AsyncClient(follow_redirects=True, timeout=timeout) as client:
        resp = await client.get(url, headers={"User-Agent": "WorkHub-Scraper/1.0"})
        resp.raise_for_status()
        return resp.text

async def fetch_with_selenium(url: str, timeout: int = 30) -> str:
    loop = asyncio.get_event_loop()
    options = Options()
    options.add_argument("--headless")
    options.add_argument("--no-sandbox")
    options.add_argument("--disable-dev-shm-usage")
    driver = webdriver.Chrome(options=options)
    try:
        await loop.run_in_executor(None, lambda: driver.get(url))
        await loop.run_in_executor(None, lambda: driver.implicitly_wait(timeout))
        return driver.page_source
    finally:
        driver.quit()

def parse_html(html: str) -> BeautifulSoup:
    return BeautifulSoup(html, "lxml")
```

- [ ] **Step 4: 编写数据提取器 extractor.py**

```python
from bs4 import BeautifulSoup
import re
import json

def extract_by_css(soup: BeautifulSoup, selector: str) -> list[dict]:
    elements = soup.select(selector)
    results = []
    for el in elements:
        results.append({
            "text": el.get_text(strip=True),
            "html": str(el),
            "attrs": dict(el.attrs) if el.attrs else {},
        })
    return results

def extract_by_xpath(soup: BeautifulSoup, xpath: str) -> list[dict]:
    elements = soup.xpath(xpath)
    results = []
    for el in elements:
        results.append({
            "text": el.text_content().strip(),
            "html": etree.tostring(el, encoding="unicode"),
        })
    return results

def extract_tables(soup: BeautifulSoup) -> list[dict]:
    tables = soup.find_all("table")
    results = []
    for table in tables:
        rows = []
        headers = []
        header_row = table.find("thead")
        if header_row:
            headers = [th.get_text(strip=True) for th in header_row.find_all(["th", "td"])]
        for tr in table.find("tbody").find_all("tr"):
            cells = [td.get_text(strip=True) for td in tr.find_all(["td", "th"])]
            rows.append(cells)
        results.append({"headers": headers, "rows": rows})
    return results

def extract_fulltext(soup: BeautifulSoup) -> str:
    for tag in soup(["script", "style", "nav", "footer", "header", "aside"]):
        tag.decompose()
    main = soup.find("main") or soup.find("article") or soup.find(class_=re.compile(r"content|article|post", re.I))
    if main:
        return main.get_text(separator="\n", strip=True)
    return soup.body.get_text(separator="\n", strip=True) if soup.body else ""
```

- [ ] **Step 5: 编写 FastAPI 主入口 main.py**

```python
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from scraper.fetcher import fetch_page, fetch_with_selenium
from scraper.extractor import extract_by_css, extract_by_xpath, extract_tables, extract_fulltext, parse_html

app = FastAPI(title="WorkHub Scraper Service")

class ScrapeRequest(BaseModel):
    url: str
    mode: str = "fulltext"  # css, xpath, table, fulltext
    rule: str = ""
    use_selenium: bool = False

@app.post("/scraper/fetch")
async def fetch(request: ScrapeRequest):
    try:
        html = await fetch_with_selenium(request.url) if request.use_selenium else await fetch_page(request.url)
        soup = parse_html(html)

        if request.mode == "css":
            return {"data": extract_by_css(soup, request.rule)}
        elif request.mode == "xpath":
            return {"data": extract_by_xpath(soup, request.rule)}
        elif request.mode == "table":
            return {"data": extract_tables(soup)}
        else:
            return {"data": {"text": extract_fulltext(soup)}}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

@app.get("/scraper/health")
async def health():
    return {"status": "ok"}
```

- [ ] **Step 6: 编写 Dockerfile**

```dockerfile
FROM python:3.11-slim

WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY . .
EXPOSE 8001

CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8001"]
```

- [ ] **Step 7: 测试爬虫服务启动**

Run: `cd scraper-service && pip install -r requirements.txt && uvicorn main:app --reload --port 8001`
Expected: http://localhost:8001/docs 可访问 Swagger UI

- [ ] **Step 8: 提交**

```bash
git add scraper-service/
git commit -m "feat: implement Python scraper microservice with CSS/XPath/table/fulltext extraction"
```

---

### Task 13: 爬虫模块 Java 后端

**Files:**
- Create: `workhub-server/src/main/java/com/workhub/scraper/entity/ScraperTask.java`
- Create: `workhub-server/src/main/java/com/workhub/scraper/entity/ScraperResult.java`
- Create: `workhub-server/src/main/java/com/workhub/scraper/service/ScraperService.java`
- Create: `workhub-server/src/main/java/com/workhub/scraper/service/impl/ScraperServiceImpl.java`
- Create: `workhub-server/src/main/java/com/workhub/scraper/controller/ScraperController.java`
- Create: `workhub-server/src/main/java/com/workhub/scraper/plugin/ScraperPlugin.java`

- [ ] **Step 1: 编写 ScraperService**

Java 后端调用 Python 爬虫服务，将任务和结果存入 MySQL。使用 RestTemplate 或 WebClient 调用 Python 服务的 `/scraper/fetch` 接口。

关键逻辑：创建任务 → 调用 Python 服务 → 保存结果 → 更新任务状态

- [ ] **Step 2: 编写 ScraperController**

API 路由：
- `POST /api/v1/scraper/tasks` - 创建爬取任务（URL + 模式 + 规则）
- `GET /api/v1/scraper/tasks` - 任务列表
- `GET /api/v1/scraper/tasks/{id}` - 任务详情 + 结果
- `DELETE /api/v1/scraper/tasks/{id}` - 删除任务
- `GET /api/v1/scraper/tasks/{id}/export?format=csv|json` - 导出结果

- [ ] **Step 3: 编写 ScraperPlugin.java**

```java
@Component
public class ScraperPlugin implements WorkHubPlugin {
    @Override public String getId() { return "scraper"; }
    @Override public String getName() { return "网页爬虫"; }
    @Override public String getIcon() { return "Connection"; }
    @Override public String getRoute() { return "scraper"; }
    @Override public boolean isVisible() { return true; }
    @Override public int getOrder() { return 4; }
}
```

- [ ] **Step 4: 提交**

```bash
git add workhub-server/
git commit -m "feat: implement scraper backend with task management and Python service integration"
```

---

### Task 14: 爬虫模块前端

**Files:**
- Create: `workhub-web/src/views/scraper/ScraperView.vue`
- Create: `workhub-web/src/api/scraper.ts`

- [ ] **Step 1: 编写爬虫页面**

顶部：URL 输入 + 模式选择（CSS/XPath/表格/全文）+ 规则输入 + 开始爬取按钮
中间：结果展示区域（表格形式）+ 导出按钮
底部：历史任务列表

- [ ] **Step 2: 编写 API 封装**

```typescript
export function createScraperTask(url: string, mode: string, rule?: string) { ... }
export function getScraperTasks(page: number, size: number) { ... }
export function getScraperTask(id: number) { ... }
export function exportResults(id: number, format: 'csv' | 'json') { ... }
```

- [ ] **Step 3: 验证爬虫功能**

Expected: 输入 URL 可以抓取数据、选择不同模式提取、结果可导出

- [ ] **Step 4: 提交**

```bash
git add workhub-web/
git commit -m "feat: implement scraper frontend with multi-mode extraction and export"
```

---

## Phase 6: AI 增强集成

### Task 15: AI 服务集成

**Files:**
- Create: `workhub-server/src/main/java/com/workhub/ai/AiService.java`
- Create: `workhub-server/src/main/java/com/workhub/ai/AiServiceImpl.java`
- Create: `workhub-server/src/main/java/com/workhub/ai/AiConfig.java`

- [ ] **Step 1: 编写 AI 服务接口和实现**

AiService 接口定义 `summarize()`、`suggestTags()`、`enhanceSearch()` 三个方法。AiServiceImpl 通过 RestTemplate 调用 OpenAI 兼容 API。

- [ ] **Step 2: 编写配置类**

通过 `@ConditionalOnProperty("workhub.ai.enabled")` 控制是否启用。未启用时返回空结果，不影响核心功能。

- [ ] **Step 3: 在书签和笔记模块中集成 AI**

书签：添加时调用 `suggestTags()` 自动推荐标签
笔记：编辑页添加"生成摘要"按钮，调用 `summarize()`

- [ ] **Step 4: 提交**

```bash
git add workhub-server/
git commit -m "feat: add AI enhancement service with summarize and tag suggestion"
```

---

## Phase 7: 仪表盘与部署

### Task 16: 仪表盘页面

**Files:**
- Modify: `workhub-web/src/views/DashboardView.vue`

- [ ] **Step 1: 实现仪表盘**

展示 4 个卡片：
- 最近添加的书签（最新 5 条）
- 最近编辑的笔记（最新 5 条）
- 今日专注时间 + 待办完成数
- 最近爬取任务状态

- [ ] **Step 2: 后端增加仪表盘聚合 API**

`GET /api/v1/dashboard` - 返回各模块的概览数据

- [ ] **Step 3: 提交**

```bash
git add .
git commit -m "feat: implement dashboard with overview cards for all modules"
```

---

### Task 17: Docker 完整部署

**Files:**
- Create: `workhub-server/Dockerfile`
- Modify: `docker-compose.yml`
- Create: `workhub-web/nginx.conf`

- [ ] **Step 1: 编写 Java 后端 Dockerfile**

```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

- [ ] **Step 2: 编写前端 Nginx 配置**

```nginx
server {
    listen 80;
    location / {
        root /usr/share/nginx/html;
        try_files $uri $uri/ /index.html;
    }
    location /api/ {
        proxy_pass http://workhub-server:8080;
    }
}
```

- [ ] **Step 3: 更新 Docker Compose 添加全部服务**

在 docker-compose.yml 中添加 workhub-server、scraper-service、workhub-web 的服务定义。

- [ ] **Step 4: 验证完整部署**

Run: `docker-compose up --build -d`
Expected: 访问 http://localhost 可以看到完整的工作台界面，所有模块可用

- [ ] **Step 5: 提交**

```bash
git add .
git commit -m "feat: add Docker deployment for full stack with Nginx reverse proxy"
```

---

## 项目目录总览

```
workhub/
├── design-spec.md              # 设计文档
├── implementation-plan.md      # 实现计划（本文件）
├── docker-compose.yml          # Docker 编排
├── .env.example                # 环境变量模板
├── docker/
│   └── init-db/
│       └── init.sql            # 数据库初始化
├── workhub-server/             # Java 后端
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/workhub/
│       ├── WorkHubApplication.java
│       ├── common/             # 通用组件
│       ├── plugin/             # 插件系统
│       ├── ai/                 # AI 服务
│       ├── bookmark/           # 书签模块
│       ├── note/               # 笔记模块
│       ├── pomodoro/           # 番茄钟模块
│       └── scraper/           # 爬虫模块
├── workhub-web/                # Vue 前端
│   ├── package.json
│   ├── nginx.conf
│   └── src/
│       ├── api/                # API 封装
│       ├── layouts/            # 布局组件
│       ├── stores/             # Pinia Store
│       ├── views/              # 页面组件
│       └── router/             # 路由
└── scraper-service/            # Python 爬虫服务
    ├── requirements.txt
    ├── Dockerfile
    ├── main.py
    └── scraper/
        ├── fetcher.py
        └── extractor.py
```

---

## 开发日志

> 每次会话结束时由 Claude 填写，新会话开始时由 Claude 读取以恢复上下文。

### 会话 1 — 2026-06-11（项目规划）

**完成内容：**
- 需求讨论：确定项目定位为插件化个人工具平台
- 确定技术栈：Spring Boot 3 + Vue 3 + Element Plus + Python FastAPI
- 确定架构：插件化统一平台，Docker Compose 本地部署
- 确定 MVP 4 个工具模块：书签收藏、智能笔记、番茄钟待办、网页爬虫
- 编写设计文档 `design-spec.md`
- 编写实现计划 `implementation-plan.md`（17 个 Task，7 个 Phase）
- 添加进度总览和开发日志机制

**下次继续：** Task 1 - 初始化 Spring Boot 后端项目

**遇到的问题：** 无（本次为纯规划，未写代码）

**备注：**
- 用户偏好 Java + TypeScript/JavaScript + Python
- 前端框架选定 Vue 3 + Element Plus
- AI 集成为轻度增强，不依赖 AI 也能正常使用
- 项目为纯个人使用，不需要用户注册登录系统

### 会话 2 — 2026-06-11（MVP 核心代码实现）

**完成内容：**
- Task 1: Spring Boot 3 项目初始化（pom.xml、启动类、配置文件）
- Task 2: 统一响应 R、PageResult、BusinessException、GlobalExceptionHandler
- Task 3: 插件系统 WorkHubPlugin 接口、PluginRegistry、PluginController
- Task 4: Vue 3 + TypeScript + Element Plus + Pinia 前端初始化（布局、路由、API 封装）
- Task 5: MySQL 建表 SQL（7张表）+ Docker Compose（MySQL + Redis）+ .env.example
- Task 6: 书签模块后端（Entity、Mapper、Service、Controller、Plugin 注册）
- Task 7: 书签模块前端（BookmarkView.vue 完整页面）
- Task 8: 笔记模块后端（Note/NoteFolder/NoteTag 完整 CRUD）
- Task 9: 笔记模块前端（文件夹树 + 笔记列表 + Markdown 编辑器 md-editor-v3）
- Task 10: 番茄钟模块后端（Todo CRUD、番茄钟 Session、Redis 存储进行中状态、统计）
- Task 11: 番茄钟模块前端（计时器 + 待办列表 + 统计面板）
- Task 12: Python 爬虫微服务（FastAPI + httpx + BeautifulSoup）
- Task 13: 爬虫模块 Java 后端（调用 Python 服务、任务管理、结果存储）
- Task 14: 爬虫模块前端（URL 输入 + 模式选择 + 结果展示 + 历史任务）
- Git 仓库初始化 + .gitignore

**下次继续：** Task 15 - AI 增强集成，然后 Task 16-17 仪表盘 + Docker 完整部署

**遇到的问题：**
- pom.xml 中 java.version 需要用 21（用户实际版本），不是计划中的 17
- Node.js 20.18.1 与 Vite 8 有版本警告（EBADENGINE），但不影响运行
- 需要额外安装 `unplugin-auto-import`、`unplugin-vue-components`、`@types/node` 来支持 Element Plus 自动导入和 vite config 中的 path alias
- MyBatis-Plus 需要单独添加 `MybatisPlusConfig` 配置分页插件，否则分页查询不生效
- 爬虫模块 ScraperResult 的 data 字段是 JSON 类型，需要用 `@TableField(typeHandler = JacksonTypeHandler.class)` + `autoResultMap = true`

**备注：**
- 后端全部模块编译通过（`mvn compile` 验证）
- 前端未实际启动验证（需要先启动 MySQL + Redis）
- Python 爬虫服务未实际启动验证
- Docker MySQL/Redis 未启动，所有后端功能尚未集成测试

### 会话 3 — 2026-06-12（AI 集成 + 仪表盘 + Docker 部署）

**完成内容：**
- Task 15: AI 增强服务
  - AiService 接口 + AiServiceImpl（调用 OpenAI 兼容 API）
  - AiDisabledService（AI 未配置时的空实现）
  - @ConditionalOnProperty 实现按配置自动切换
  - 书签模块添加 AI 标签推荐接口（POST /bookmarks/suggest-tags）
  - 笔记模块添加 AI 摘要接口（POST /notes/{id}/summary）
  - 笔记前端 NoteEditView 添加"AI 摘要"按钮
- Task 16: 仪表盘页面
  - 后端 DashboardController 聚合各模块概览数据
  - 前端 DashboardView 展示 4 个卡片（书签/笔记/番茄钟/爬虫）
- Task 17: Docker 完整部署
  - workhub-server/Dockerfile（多阶段构建：Maven 编译 + JRE 运行）
  - workhub-web/Dockerfile（Node 构建 + Nginx 部署）
  - scraper-service/Dockerfile（Python FastAPI）
  - workhub-web/nginx.conf（SPA 路由 + API 反向代理）
  - docker-compose.yml 完整版（5 个服务 + 健康检查 + 依赖管理）

**下次继续：** 集成测试——启动 MySQL/Redis → 启动后端 → 启动前端 → 启动爬虫 → 逐模块验证功能

**遇到的问题：**
- @ConditionalOnProperty 注解不支持 `havingValue = "true"` 赋值语法，必须使用 `havingValue = "true"` 或 `name="enabled", havingValue="true"` 带完整参数名
- mvn compile 出现 Lombok getter/setter 找不到的问题，清除 target 目录后解决（旧 class 文件缓存）
- Java 21 与计划中的 Java 17 版本差异：Dockerfile 需要用 eclipse-temurin-21 而非 17

**备注：**
- 所有 17 个 Task 代码编写完成
- 后端编译验证通过
- 前端和 Python 服务尚未实际运行验证
- AI 功能需要配置 AI_API_KEY 才能使用，未配置时降级为空实现
