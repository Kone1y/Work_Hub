# WorkHub 个人工作台 - 设计文档

> **项目定位：** 插件化全栈个人工具平台，集成多种实用工具到一个统一 Web 应用中

---

## 1. 项目概述

### 目标

构建一个个人使用的多功能工具平台，以插件化架构支持灵活扩展。用户可以在一个统一的 Web 界面中使用网页爬虫、智能笔记、书签收藏、番茄钟待办等工具，后续可随时添加新工具模块。

### 核心原则

- **实用优先**：每个工具都是日常真正能用到的，不是演示项目
- **插件化架构**：新增工具只需实现 Plugin 接口，注册到系统即可
- **本地部署**：Docker Compose 一键启动，数据完全自控
- **AI 增强**：AI 作为辅助能力（摘要、搜索、分类），不依赖 AI 也能正常使用

---

## 2. 技术栈

| 层级 | 技术选型 | 说明 |
|------|---------|------|
| **前端** | Vue 3 + TypeScript + Element Plus | SPA 单页应用 |
| **状态管理** | Pinia | Vue 3 官方推荐 |
| **构建工具** | Vite | 快速开发构建 |
| **后端** | Java 17 + Spring Boot 3.2 | 核心业务服务 |
| **ORM** | MyBatis-Plus | 灵活的数据库操作 |
| **数据库** | MySQL 8.0 | 主数据存储 |
| **缓存** | Redis | 缓存 + 会话 + 任务队列 |
| **爬虫服务** | Python 3.11 + FastAPI | 独立微服务处理爬虫任务 |
| **爬虫框架** | httpx + BeautifulSoup4 + Selenium | 静态/动态页面爬取 |
| **AI 服务** | OpenAI 兼容 API | 摘要、分类、搜索增强 |
| **反向代理** | Nginx | 统一入口，前后端路由 |
| **部署** | Docker Compose | 一键启动所有服务 |

---

## 3. 系统架构

```
                    ┌──────────────┐
                    │   Nginx      │
                    │  (反向代理)   │
                    └──────┬───────┘
                           │
              ┌────────────┼────────────┐
              │            │            │
       ┌──────▼─────┐  ┌──▼───┐  ┌────▼──────┐
       │  Vue 3 SPA │  │ API  │  │ Python    │
       │  (前端)    │  │ 网关 │  │ 爬虫服务  │
       └────────────┘  └──┬───┘  └───────────┘
                         │             ▲
              ┌──────────┼─────────────┘
              │          │
       ┌──────▼─────┐ ┌─▼────┐
       │  MySQL 8   │ │ Redis │
       └────────────┘ └──────┘
```

### 通信方式

- **前端 → Java 后端**：RESTful API（JSON）
- **Java 后端 → Python 爬虫**：RESTful API（内部调用）
- **Java 后端 → AI 服务**：RESTful API（外部 OpenAI 兼容接口）

---

## 4. 插件化架构

### 4.1 插件接口定义

每个工具模块实现统一的插件接口：

```java
public interface WorkHubPlugin {
    /** 插件唯一标识 */
    String getId();

    /** 显示名称 */
    String getName();

    /** 菜单图标 (Element Plus 图标名) */
    String getIcon();

    /** 路由路径 */
    String getRoute();

    /** 是否在侧边栏显示 */
    boolean isVisible();

    /** 排序权重 */
    int getOrder();
}
```

### 4.2 插件注册机制

```java
@Component
public class PluginRegistry {
    private final List<WorkHubPlugin> plugins = new ArrayList<>();

    public void register(WorkHubPlugin plugin) { ... }
    public List<WorkHubPlugin> getAllPlugins() { ... }
    public WorkHubPlugin getById(String id) { ... }
}
```

### 4.3 前端路由动态加载

前端根据后端返回的插件列表动态生成侧边栏菜单和路由：

```typescript
// plugins.ts
interface WorkHubPlugin {
  id: string
  name: string
  icon: string
  route: string
  visible: boolean
  order: number
}
```

### 4.4 新增工具流程

1. 后端：新建 Spring Boot Module，实现 `WorkHubPlugin` 接口
2. 前端：新建 Vue 页面组件，放入 `src/views/plugins/` 目录
3. 注册：插件通过 `@Component` 自动发现，无需手动配置

---

## 5. MVP 工具模块详细设计

### 5.1 书签收藏 (Bookmarks)

**优先级：** P1（最简单，作为第一个实现的模块验证架构）

**功能：**
- 添加书签：输入 URL，自动抓取网页标题、描述、favicon
- 标签管理：多标签分类，标签增删改
- 全文搜索：搜索标题、描述、标签
- AI 自动分类：AI 根据内容建议标签
- 导入导出：支持 HTML 书签文件导入、JSON 导出

**数据模型：**

```sql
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
);

CREATE TABLE bookmark_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    bookmark_id BIGINT NOT NULL,
    name VARCHAR(64) NOT NULL,
    INDEX idx_bookmark_id (bookmark_id),
    INDEX idx_name (name)
);
```

**API：**
- `GET /api/v1/bookmarks` - 分页查询，支持搜索和标签过滤
- `POST /api/v1/bookmarks` - 添加书签（自动抓取元数据）
- `PUT /api/v1/bookmarks/{id}` - 更新书签
- `DELETE /api/v1/bookmarks/{id}` - 删除书签
- `POST /api/v1/bookmarks/{id}/star` - 切换星标
- `GET /api/v1/bookmarks/tags` - 获取所有标签
- `POST /api/v1/bookmarks/import` - 导入书签文件
- `GET /api/v1/bookmarks/export` - 导出书签

---

### 5.2 智能笔记 (Smart Notes)

**优先级：** P1

**功能：**
- Markdown 编辑器：实时预览，支持代码高亮、表格、图片
- 笔记组织：文件夹树形结构 + 标签
- 全文搜索：基于 MySQL FULLTEXT 索引
- AI 摘要：一键生成笔记摘要
- 笔记统计：字数、创建时间、修改时间

**数据模型：**

```sql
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
);

CREATE TABLE note_folder (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    parent_id BIGINT,
    sort_order INT DEFAULT 0,
    INDEX idx_parent_id (parent_id)
);

CREATE TABLE note_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    note_id BIGINT NOT NULL,
    name VARCHAR(64) NOT NULL,
    INDEX idx_note_id (note_id),
    INDEX idx_name (name)
);
```

**API：**
- `GET /api/v1/notes` - 查询笔记列表（支持文件夹、标签、搜索过滤）
- `POST /api/v1/notes` - 创建笔记
- `GET /api/v1/notes/{id}` - 获取笔记详情
- `PUT /api/v1/notes/{id}` - 更新笔记
- `DELETE /api/v1/notes/{id}` - 删除笔记
- `POST /api/v1/notes/{id}/summary` - AI 生成摘要
- CRUD for folders and tags

---

### 5.3 番茄钟 & 待办 (Pomodoro & Todo)

**优先级：** P1

**功能：**
- 待办管理：标题、描述、优先级（高/中/低）、截止日期、完成状态
- 番茄钟计时器：25 分钟工作 / 5 分钟短休息 / 15 分钟长休息
- 关联待办：番茄钟关联到具体待办任务
- 统计看板：每日/每周/每月专注时间、完成任务数
- 今日概览：今日任务列表 + 当前番茄钟状态

**数据模型：**

```sql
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
);

CREATE TABLE pomodoro_session (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    todo_id BIGINT,
    duration INT NOT NULL COMMENT '实际时长(秒)',
    type ENUM('work', 'short_break', 'long_break') NOT NULL,
    completed TINYINT DEFAULT 0,
    started_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    ended_at DATETIME,
    INDEX idx_started_at (started_at)
);
```

**API：**
- CRUD for todos
- `POST /api/v1/pomodoro/start` - 开始番茄钟
- `POST /api/v1/pomodoro/stop` - 结束番茄钟
- `GET /api/v1/pomodoro/current` - 获取当前番茄钟状态
- `GET /api/v1/pomodoro/stats` - 获取统计数据

---

### 5.4 网页爬虫工具 (Web Scraper)

**优先级：** P1（最复杂，放在最后实现）

**功能：**
- URL 爬取：输入网址，抓取页面内容
- 数据提取模式：
  - **CSS 选择器模式**：用户输入 CSS 选择器，提取匹配元素的文本/属性
  - **XPath 模式**：支持 XPath 表达式提取
  - **表格提取模式**：自动识别页面中的 `<table>` 并提取为结构化数据
  - **全文模式**：提取页面正文（去除导航、广告等噪音）
- 结果预览：表格形式展示提取结果
- 导出：CSV / JSON 格式导出
- 任务历史：保存爬取任务和结果
- Python 微服务：实际爬取逻辑由 Python FastAPI 服务处理

**数据模型：**

```sql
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
);

CREATE TABLE scraper_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    row_index INT NOT NULL,
    data JSON NOT NULL COMMENT '提取的数据行',
    INDEX idx_task_id (task_id)
);
```

**Python 爬虫服务 API（内部调用）：**

```
POST /scraper/fetch          - 抓取页面
POST /scraper/extract        - 提取数据
GET  /scraper/health          - 健康检查
```

**Java 后端转发 API：**
- `POST /api/v1/scraper/tasks` - 创建爬取任务
- `GET /api/v1/scraper/tasks` - 查询任务列表
- `GET /api/v1/scraper/tasks/{id}` - 获取任务详情和结果
- `DELETE /api/v1/scraper/tasks/{id}` - 删除任务
- `GET /api/v1/scraper/tasks/{id}/export?format=csv|json` - 导出结果

---

## 6. AI 增强服务

### 6.1 AI 服务接口

```java
public interface AiService {
    /** 生成文本摘要 */
    String summarize(String text, int maxLength);

    /** 根据内容建议标签 */
    List<String> suggestTags(String title, String content);

    /** 智能搜索增强 */
    String enhanceSearchQuery(String rawQuery);
}
```

### 6.2 AI 集成点

| 功能模块 | AI 用途 | 必要性 |
|---------|---------|--------|
| 书签收藏 | 自动分类建议标签 | 可选增强 |
| 智能笔记 | 生成笔记摘要 | 可选增强 |
| 网页爬虫 | 正文智能提取 | 可选增强 |

### 6.3 AI 服务配置

通过 `application.yml` 配置：

```yaml
workhub:
  ai:
    enabled: true
    api-base-url: https://api.openai.com/v1
    api-key: ${AI_API_KEY}
    model: gpt-4o-mini
    max-tokens: 1024
```

AI 服务不可用时，所有功能降级为手动操作，不影响核心流程。

---

## 7. 前端设计

### 7.1 整体布局

```
┌─────────────────────────────────────────────────┐
│  Logo   WorkHub 个人工作台          [设置] [主题] │
├──────────┬──────────────────────────────────────┤
│          │                                      │
│  📑 仪表盘 │                                      │
│          │                                      │
│  🔖 书签   │         内容区域                      │
│          │     （各工具模块页面）                   │
│  📝 笔记   │                                      │
│          │                                      │
│  🍅 番茄钟 │                                      │
│          │                                      │
│  🕷 爬虫   │                                      │
│          │                                      │
├──────────┴──────────────────────────────────────┤
│  状态栏                                           │
└─────────────────────────────────────────────────┘
```

### 7.2 仪表盘

首页展示各模块的概览卡片：
- 书签：最近添加的书签
- 笔记：最近编辑的笔记
- 番茄钟：今日专注时间 + 待完成任务
- 爬虫：最近爬取任务状态

### 7.3 前端目录结构

```
src/
├── views/
│   ├── dashboard/           # 仪表盘
│   ├── bookmarks/           # 书签收藏
│   ├── notes/               # 智能笔记
│   ├── pomodoro/            # 番茄钟 & 待办
│   └── scraper/             # 网页爬虫
├── components/
│   ├── layout/              # 布局组件
│   │   ├── AppLayout.vue    # 主布局
│   │   ├── Sidebar.vue      # 侧边栏
│   │   └── Header.vue       # 顶部栏
│   └── common/              # 通用组件
├── stores/                  # Pinia 状态管理
├── api/                     # API 请求封装
├── plugins/                 # 插件相关逻辑
├── router/                  # 路由配置
└── utils/                   # 工具函数
```

---

## 8. 后端项目结构

```
workhub-server/
├── pom.xml
└── src/main/java/com/workhub/
    ├── WorkHubApplication.java
    ├── common/                        # 通用模块
    │   ├── config/                   # 配置类
    │   ├── exception/                # 异常处理
    │   ├── result/                   # 统一响应
    │   └── util/                     # 工具类
    ├── plugin/                        # 插件系统
    │   ├── WorkHubPlugin.java        # 插件接口
    │   ├── PluginRegistry.java       # 插件注册中心
    │   └── PluginController.java     # 插件列表 API
    ├── ai/                            # AI 增强服务
    │   ├── AiService.java            # AI 服务接口
    │   ├── AiServiceImpl.java         # OpenAI 实现
    │   └── AiConfig.java             # AI 配置
    ├── bookmark/                      # 书签模块
    │   ├── controller/
    │   ├── service/
    │   ├── mapper/
    │   └── entity/
    ├── note/                          # 笔记模块
    ├── pomodoro/                      # 番茄钟模块
    └── scraper/                       # 爬虫模块（转发到 Python）
```

---

## 9. Docker Compose 部署

```yaml
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD}
      MYSQL_DATABASE: workhub
    volumes:
      - mysql-data:/var/lib/mysql
    ports:
      - "3306:3306"

  redis:
    image: redis:7-alpine
    volumes:
      - redis-data:/data
    ports:
      - "6379:6379"

  workhub-server:
    build: ./workhub-server
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis

  scraper-service:
    build: ./scraper-service
    ports:
      - "8001:8001"

  workhub-web:
    build: ./workhub-web
    ports:
      - "80:80"
    depends_on:
      - workhub-server

volumes:
  mysql-data:
  redis-data:
```

---

## 10. 第二期扩展工具（规划，不实现）

| 工具 | 描述 | 技术要点 |
|------|------|---------|
| API 调试工具 | 类 Postman 的 HTTP 客户端 | 请求构建、响应格式化、历史记录 |
| RSS 阅读器 | 订阅管理 + AI 摘要 + 关键词过滤 | feed 解析、定时抓取、推送 |
| JSON/代码工具 | 格式化、加密解密、正则测试、编解码 | 纯前端实现 |
| 个人看板 | 习惯追踪、财务记录、数据可视化 | 图表库、数据导入 |
| 图片处理 | 压缩、裁剪、格式转换、水印 | Python Pillow / 前端 Canvas |
| 文件管理 | 网盘式文件存储、预览、分享 | MinIO 对象存储 |

---

## 11. 项目里程碑

| 阶段 | 内容 | 预计耗时 |
|------|------|---------|
| **Phase 1** | 项目脚手架 + 插件系统 + 布局框架 | 3-5 天 |
| **Phase 2** | 书签收藏模块（验证架构） | 3-4 天 |
| **Phase 3** | 智能笔记模块 | 4-5 天 |
| **Phase 4** | 番茄钟 & 待办模块 | 3-4 天 |
| **Phase 5** | 网页爬虫模块（含 Python 服务） | 5-7 天 |
| **Phase 6** | AI 增强集成 | 2-3 天 |
| **Phase 7** | 仪表盘 + Docker 部署 + 文档 | 2-3 天 |

**MVP 总计：** 约 22-31 天
