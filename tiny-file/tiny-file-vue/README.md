# tiny-file 前端

tiny-file 的前端源码，作为 `tiny-file` 模块的子目录维护。基于 [zfile-vue](https://github.com/zfile-dev/zfile-vue) 5.1.4，按 MIT 许可证分发。

项目使用 Vue 3、Vite、TypeScript、Pinia、Vue Router、Element Plus 和 Tailwind CSS。

## 本地开发

Node.js 和 pnpm 版本见 [package.json](package.json) 的 `engines` 和 `packageManager`。

1. 运行 `pnpm install --frozen-lockfile` 安装依赖。CI 环境使用 `CI=true pnpm install --frozen-lockfile`。
2. 启动 tiny-file 后端，在 [public/zfile.config.json](public/zfile.config.json) 中把 `baseUrl` 设为后端地址。
3. 运行 `pnpm dev`，以终端输出为准访问前端。用户前台为 `/`，初始安装为 `/install`，管理后台为 `/admin`。

## 构建

- `pnpm build`：仅生成 `dist/`。
- `pnpm build:server`：生成 `dist/` 后由 [scripts/copy-dist.mjs](scripts/copy-dist.mjs) 复制到后端的 `tiny-file/static/`，后端从该目录读取静态资源。

与后端同源部署时，将 `baseUrl` 留空。
