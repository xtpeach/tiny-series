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
| tiny-basics | `tiny-basics/` | 分布式任务基础服务框架：微服务底座 + 调度 | Java / Spring Cloud Alibaba / Dubbo / XXL-Job | [tiny-basics](https://github.com/xtpeach/tiny-basics) |
| tiny-file | `tiny-file/` | 在线文件管理与网盘系统，支持多存储源与在线预览；前端 `tiny-file/tiny-file-vue` 作为子目录，构建产物输出到 `tiny-file/static` | Java 25 / Spring Boot 4.2 / MyBatis-Plus / Vue 3 + Vite | [tiny-file](https://github.com/xtpeach/tiny-file)、[tiny-file-vue](https://github.com/xtpeach/tiny-file-vue) |
| tiny-id | `tiny-id/` | 分布式 ID 生成器 | Java / Spring Boot / Maven 三模块 | [tiny-id](https://github.com/xtpeach/tiny-id) |
| tiny-java | `tiny-java/` | Spring Boot 最小可运行项目模板 | Java / Spring Boot / Maven | [tiny-java](https://github.com/xtpeach/tiny-java) |
| tiny-python | `tiny-python/` | 平时会用到的 Python 工具脚本 | Python | [tiny-python](https://github.com/xtpeach/tiny-python) |
| tiny-setup | `tiny-setup/` | 离线环境一键部署脚本合集（Docker / JDK / Python / 中间件） | Shell / 配置文件 | [tiny-setup](https://github.com/xtpeach/tiny-setup) |
| tiny-vue | `tiny-vue/` | tiny 集群门户：展示理念与各模块 | Vue 3 / TypeScript / Vite / Tailwind | 本仓库新增 |

模块关系：

- `tiny-file` 内部自带前端（`tiny-file/tiny-file-vue`），前后端在同一个模块内构建，不跨模块依赖；
- `tiny-setup` 中的安装包里也打包了 `tiny-file`、`tiny-id` 等模块的发布产物，用于离线环境一键部署；
- `tiny-basics`、`tiny-id`、`tiny-java`、`tiny-python`、`tiny-vue` 相互独立，可单独构建部署。

## 目录结构

```
tiny-series/
├── tiny-basics/      # 分布式任务基础服务框架
├── tiny-file/        # 网盘（后端 + 前端子目录 tiny-file-vue）
├── tiny-id/          # 分布式 ID 生成器
├── tiny-java/        # Spring Boot 最小模板
├── tiny-python/      # Python 工具脚本
├── tiny-setup/       # 离线部署脚本与配置
├── tiny-vue/         # tiny 集群门户（Vue 3 + Vite）
├── docs/             # 图标与说明文档
└── README.md
```

## 快速开始

各模块保持原有构建方式，互不干扰，按需单独构建：

```bash
# Java 模块（tiny-basics / tiny-file / tiny-id / tiny-java）：Maven
cd tiny-file && mvn -DskipTests package

# tiny-file 前端：构建并把产物复制到 tiny-file/static（后端从 static 读取静态资源）
cd tiny-file/tiny-file-vue && pnpm install && pnpm build:server

# tiny-vue 门户：Vite
cd tiny-vue && npm install && npm run dev

# Python 工具（tiny-python）：直接运行脚本
python tiny-python/tools/create_folder.py
```

`tiny-file` 需要 JDK 25（Spring Boot 4.2），前端需要 Node >= 20.19 与 pnpm。

具体依赖版本、配置项与启动参数以各模块自带的 `README.md`、`pom.xml`、`package.json` 为准。

## 关于二进制产物

本仓库只收录源码、脚本、文档与 1 MB 以下的静态资源（图片等）。以下大体积二进制**未纳入**，需要时从对应原仓库或文中给出的下载地址获取：

- `tiny-setup/`：Docker / JDK / Python / 中间件的离线安装包（约 1 GB），原仓库 README 提供百度网盘下载入口；
- `tiny-java/`：内置的精简 JRE（`mini_jre/`）；
- `tiny-basics/`：Nacos / Seata / Sentinel 等中间件的安装包与 jar、Kettle UI 依赖 jar、文档 PPT；
- `tiny-file/`：预览组件的部分打包产物与截图。

完整清单见 [docs/excluded-binaries.md](docs/excluded-binaries.md)。

## 来源

各模块内容迁移自 xtpeach 名下的 tiny- 系列独立仓库（原仓库已全部归档，未删除）。本次合并以当前代码快照为准，不携带原仓库的 git 历史。

`tiny-file` 以 [zfile](https://github.com/zfile-dev/zfile) 5.1.4（MIT）为基线升级，包名改为 `com.xtpeach.tiny.file`，保留 zfile 的 MIT 许可声明，详见 `tiny-file/README.md`。
