export interface TinyModule {
  name: string
  path: string
  tagline: string
  description: string
  stack: string[]
  build: string
  repo?: string
  notes?: string
}

export const modules: TinyModule[] = [
  {
    name: 'tiny-basics',
    path: 'tiny-series/tiny-basics',
    tagline: '分布式任务基础服务框架',
    description: '微服务底座 + 任务调度：Dubbo / HTTP 双协议服务、XXL-Job 调度中心与执行器。',
    stack: ['Java', 'Spring Cloud Alibaba', 'Dubbo', 'XXL-Job', 'Maven'],
    build: 'Maven 多模块',
    repo: 'https://github.com/xtpeach/tiny-basics',
    notes: 'Nacos / Seata / Sentinel 等中间件安装包未纳入仓库。',
  },
  {
    name: 'tiny-file',
    path: 'tiny-series/tiny-file',
    tagline: '在线文件管理与网盘',
    description: '支持多存储源与在线预览的文件服务，提供用户前台与管理后台两套 API。',
    stack: ['Java', 'Spring Boot', 'Maven'],
    build: 'Maven 多模块',
    repo: 'https://github.com/xtpeach/tiny-file',
    notes: '部分预览组件打包产物未纳入仓库。',
  },
  {
    name: 'tiny-file-vue',
    path: 'tiny-series/tiny-file-vue',
    tagline: 'tiny-file 的前端',
    description: '用户前台 + 管理后台，调用 tiny-file 后端 API，是唯一的跨模块依赖。',
    stack: ['Vue 3', 'TypeScript', 'Vite', 'Tailwind'],
    build: 'npm install && npm run dev',
    repo: 'https://github.com/xtpeach/tiny-file-vue',
  },
  {
    name: 'tiny-id',
    path: 'tiny-series/tiny-id',
    tagline: '分布式 ID 生成器',
    description: 'base / common / server 三模块拆分，服务端独立部署，客户端轻量接入。',
    stack: ['Java', 'Spring Boot', 'Maven'],
    build: 'Maven 三模块',
    repo: 'https://github.com/xtpeach/tiny-id',
  },
  {
    name: 'tiny-java',
    path: 'tiny-series/tiny-java',
    tagline: 'Spring Boot 最小可运行模板',
    description: '一个能跑起来的最小项目骨架，附带启动脚本，适合作为新服务的起点。',
    stack: ['Java', 'Spring Boot', 'Maven'],
    build: 'Maven 单模块',
    repo: 'https://github.com/xtpeach/tiny-java',
    notes: '内置的精简 JRE（mini_jre）未纳入仓库。',
  },
  {
    name: 'tiny-python',
    path: 'tiny-series/tiny-python',
    tagline: 'Python 工具脚本',
    description: '平时会用到的零散脚本：建目录、占位目录、占内存、占端口。',
    stack: ['Python'],
    build: 'python tools/<script>.py',
    repo: 'https://github.com/xtpeach/tiny-python',
  },
  {
    name: 'tiny-setup',
    path: 'tiny-series/tiny-setup',
    tagline: '离线环境一键部署脚本',
    description: 'Docker / JDK / Python 与各类中间件的离线安装脚本与配置，面向 CentOS 7。',
    stack: ['Shell', '配置文件'],
    build: '按脚本说明执行',
    repo: 'https://github.com/xtpeach/tiny-setup',
    notes: '离线安装包（约 1 GB）未纳入仓库，原仓库 README 提供网盘下载入口。',
  },
  {
    name: 'tiny-vue',
    path: 'tiny-series/tiny-vue',
    tagline: 'tiny 集群门户',
    description: '你正在看的这个页面：展示 tiny 集群理念与各模块，静态构建，无后端依赖。',
    stack: ['Vue 3', 'TypeScript', 'Vite', 'Tailwind'],
    build: 'npm install && npm run dev',
  },
]
