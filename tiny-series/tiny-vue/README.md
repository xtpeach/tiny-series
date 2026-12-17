# tiny-vue

tiny 集群门户：展示「模块做小，集群做大」的理念与各模块信息。纯前端静态页面，无后端依赖。

## 技术栈

Vue 3 + TypeScript + Vite + Tailwind CSS v4。运行时只依赖 `vue`，无路由与 UI 组件库，首屏资源小。

## 目录

```
tiny-vue/
├── index.html
├── public/tiny.png        # 站点图标与 Logo
├── src/
│   ├── App.vue            # 页面骨架与各区块
│   ├── components/
│   │   └── ModuleCard.vue # 模块卡片
│   ├── data/modules.ts    # 模块数据
│   ├── main.ts
│   └── style.css          # Tailwind 入口
├── package.json
├── tsconfig.json
└── vite.config.ts
```

## 开发

```bash
npm install
npm run dev
```

## 构建

```bash
npm run build     # 先跑 vue-tsc 类型检查，再 vite build
npm run preview   # 本地预览构建产物
```

新增或修改模块信息只需编辑 `src/data/modules.ts`。
