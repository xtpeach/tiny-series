<div align="center">

<img src="docs/tiny.png" width="160" alt="tiny" />

# tiny

**模块做小，集群做大。**

</div>

## tiny 集群理念

tiny 取意 Dota 英雄 Tiny——一块小石头人，技能一个个攒起来，后期输出爆炸。

这里的每个模块都刻意做得很小：一个 ID 生成器、一个网盘、一个离线安装包、一组 Python 小工具……单独看都只是「一块石头」。但把它们摆在一起、按需组合部署，就能撑起一套完整的系统：

- **小**：每个模块职责单一、依赖最少、能独立构建与部署；
- **集群**：模块之间通过 HTTP / Dubbo / 消息等标准方式组合，一个不够就多部署几个；
- **成长**：模块可以持续演进，今天的 tiny-file 是网盘，明天可以是整个文件服务集群的一块砖。

## 架构总览

| 模块 | 目录 | 一句话定位 | 技术栈 | 原仓库 |
|---|---|---|---|---|
| basics | `basics/` | 分布式任务基础服务框架：微服务底座 + 调度 | Java / Spring Cloud Alibaba / Dubbo / XXL-Job | [tiny-basics](https://github.com/xtpeach/tiny-basics) |
| file | `file/` | 在线文件管理与网盘系统，支持多存储源与在线预览 | Java / Spring Boot / Maven 多模块 | [tiny-file](https://github.com/xtpeach/tiny-file) |
| file-vue | `file-vue/` | tiny-file 的前端：用户前台 + 管理后台 | Vue 3 / TypeScript / Vite / Tailwind | [tiny-file-vue](https://github.com/xtpeach/tiny-file-vue) |
| id | `id/` | 分布式 ID 生成器 | Java / Spring Boot / Maven 三模块 | [tiny-id](https://github.com/xtpeach/tiny-id) |
| java | `java/` | Spring Boot 最小可运行项目模板 | Java / Spring Boot / Maven | [tiny-java](https://github.com/xtpeach/tiny-java) |
| python | `python/` | 平时会用到的 Python 工具脚本 | Python | [tiny-python](https://github.com/xtpeach/tiny-python) |
| setup | `setup/` | 离线环境一键部署脚本合集（Docker / JDK / Python / 中间件） | Shell / 配置文件 | [tiny-setup](https://github.com/xtpeach/tiny-setup) |

模块关系：

- `file-vue` → `file`：前端调用 tiny-file 后端 API，是唯一明确的跨模块依赖；
- `setup` 中的安装包里也打包了 `tiny-file`、`tiny-id` 等模块的发布产物，用于离线环境一键部署；
- `basics`、`id`、`java`、`python` 相互独立，可单独构建部署。

## 目录结构

```
tiny/
├── basics/      # 分布式任务基础服务框架
├── file/        # 网盘后端
├── file-vue/    # 网盘前端
├── id/          # 分布式 ID 生成器
├── java/        # Spring Boot 最小模板
├── python/      # Python 工具脚本
├── setup/       # 离线部署脚本与配置
└── docs/        # 图标与说明文档
```

## 快速开始

各模块保持原有构建方式，互不干扰，按需单独构建：

```bash
# Java 模块（basics / file / id / java）：Maven 多模块或单模块
cd file && mvn package

# 前端（file-vue）：Vite
cd file-vue && npm install && npm run dev

# Python 工具（python）：直接运行脚本
python python/tools/create_folder.py
```

具体依赖版本、配置项与启动参数以各模块自带的 `README.md`、`pom.xml`、`package.json` 为准。

## 关于二进制产物

本仓库只收录源码、脚本、文档与 1 MB 以下的静态资源（图片等）。以下大体积二进制**未纳入**，需要时从对应原仓库或文中给出的下载地址获取：

- `setup/`：Docker / JDK / Python / 中间件的离线安装包（约 1 GB），原仓库 README 提供百度网盘下载入口；
- `java/`：内置的精简 JRE（`mini_jre/`）；
- `basics/`：Nacos / Seata / Sentinel 等中间件的安装包与 jar、Kettle UI 依赖 jar、文档 PPT；
- `file/`：预览组件的部分打包产物与截图。

完整清单见 [docs/excluded-binaries.md](docs/excluded-binaries.md)。

## 来源

各模块内容迁移自 xtpeach 名下的 tiny- 系列独立仓库（原仓库均保留，未删除或归档）。本次合并以当前代码快照为准，不携带原仓库的 git 历史。
