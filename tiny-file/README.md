# tiny-file

tiny-file 是在线文件管理与网盘程序，可挂载多种存储源，在浏览器中管理文件和预览媒体。

本项目以 [ZFile](https://github.com/zfile-dev/zfile) 5.1.4 为基线，按 MIT 许可证分发（见 [LICENSE](LICENSE)）。相对上游的改动：

- Maven 坐标改为 `com.xtpeach:tiny-file`，Java 包名由 `im.zhaojun.zfile` 改为 `com.xtpeach.tiny.file`；
- 前端源码作为子目录 `tiny-file-vue/` 随本模块一起维护，构建产物输出到 `static/`；
- 保留了上游的配置键（`zfile.*`）与数据目录（`~/.zfile-v4`），以便沿用原有数据库与配置。

## 主要功能

- 同时挂载多个存储源，支持本地存储、S3 及兼容对象存储、FTP、SFTP、SMB、WebDAV、OneDrive、SharePoint、Google Drive 和多家网盘。
- 支持拖拽或粘贴上传，以及批量选择、移动、复制和删除文件。
- 支持在线预览图片、音视频和文本，提供图片画廊和调用本地播放器的入口。
- 支持生成短链、永久直链和二维码，可隐藏文件、设置目录密码和显示目录说明。
- 后台登录支持验证码和双重认证。文件页、登录页和管理后台可分别配置自定义 JS 与 CSS。

## 目录结构

```
tiny-file/
├── pom.xml
├── src/               # 后端源码
├── static/            # 前端构建产物（由 tiny-file-vue 复制而来）
└── tiny-file-vue/     # 前端源码
```

## 构建

后端需要 JDK 25 与 Maven 3.9，前端需要 Node >= 20.19 与 pnpm（版本见 `tiny-file-vue/package.json`）。

```bash
# 1. 构建前端，并把产物复制到 static/
cd tiny-file-vue
pnpm install
pnpm build:server

# 2. 构建后端
cd ..
mvn -DskipTests package

# 3. 运行
java -jar target/tiny-file-5.1.4.jar
```

浏览器访问 `http://localhost:8080` 完成安装。

## 本地开发前端

启动后端后，在 `tiny-file-vue/public/zfile.config.json` 中把 `baseUrl` 设为后端地址，再运行 `pnpm dev`。用户前台为 `/`，初始安装为 `/install`，管理后台为 `/admin`。

## 许可

上游 ZFile 及本项目均按 MIT 许可证分发，版权归原作者所有，详见 [LICENSE](LICENSE)。
