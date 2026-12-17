<script setup lang="ts">
import ModuleCard from './components/ModuleCard.vue'
import { modules } from './data/modules'

const principles = [
  {
    title: '小',
    text: '每个模块职责单一、依赖最少，能独立构建与部署。',
  },
  {
    title: '集群',
    text: '模块之间通过 HTTP / Dubbo / 消息等标准方式组合，一个不够就多部署几个。',
  },
  {
    title: '成长',
    text: '模块持续演进：今天的 tiny-file 是网盘，明天可以是文件服务集群里的一块砖。',
  },
]

const quickStart = `# Java 模块：Maven 多模块或单模块
cd tiny-series/tiny-file && mvn package

# 前端模块：Vite
cd tiny-series/tiny-vue && npm install && npm run dev

# Python 工具：直接运行
python tiny-series/tiny-python/tools/create_folder.py`
</script>

<template>
  <div class="relative min-h-screen overflow-x-hidden">
    <!-- 背景光晕 -->
    <div
      aria-hidden="true"
      class="pointer-events-none absolute inset-x-0 top-0 -z-10 h-[520px] bg-[radial-gradient(ellipse_at_top,rgba(245,158,11,0.16),transparent_65%)]"
    />

    <header class="sticky top-0 z-20 border-b border-stone-800/60 bg-stone-950/80 backdrop-blur">
      <div class="mx-auto flex max-w-5xl items-center justify-between px-6 py-3">
        <a href="#" class="flex items-center gap-2">
          <img src="/tiny.png" alt="" width="28" height="28" class="h-7 w-7 rounded-md" />
          <span class="font-mono text-sm font-semibold tracking-tight text-stone-100">tiny</span>
        </a>
        <nav class="flex items-center gap-5 text-sm text-stone-400">
          <a href="#principles" class="transition hover:text-stone-100">理念</a>
          <a href="#modules" class="transition hover:text-stone-100">模块</a>
          <a href="#start" class="transition hover:text-stone-100">开始</a>
          <a
            href="https://github.com/xtpeach/tiny-series"
            target="_blank"
            rel="noreferrer"
            class="rounded-lg border border-stone-700/70 px-3 py-1 text-stone-200 transition hover:border-amber-500/50 hover:text-amber-300"
          >
            GitHub
          </a>
        </nav>
      </div>
    </header>

    <main class="mx-auto max-w-5xl px-6">
      <!-- Hero -->
      <section class="py-20 sm:py-28">
        <img
          src="/tiny.png"
          alt="tiny"
          width="112"
          height="112"
          class="h-24 w-24 rounded-2xl shadow-lg shadow-amber-500/10 sm:h-28 sm:w-28"
        />
        <h1 class="mt-8 text-4xl font-bold tracking-tight text-stone-50 sm:text-6xl">
          模块做小，<span class="text-amber-400">集群做大</span>
        </h1>
        <p class="mt-5 max-w-2xl text-base leading-relaxed text-stone-400 sm:text-lg">
          tiny 取意 Dota 英雄 Tiny——一块小石头人，技能一个个攒起来，后期输出爆炸。
          这里每个模块都刻意做得很小：ID 生成器、网盘、离线部署脚本、Python 小工具……
          单独看只是「一块石头」，组合部署起来就是一套完整系统。
        </p>
        <div class="mt-8 flex flex-wrap gap-3">
          <a
            href="#modules"
            class="rounded-xl bg-amber-500 px-5 py-2.5 text-sm font-medium text-stone-950 transition hover:bg-amber-400"
          >
            看看模块
          </a>
          <a
            href="https://github.com/xtpeach/tiny-series"
            target="_blank"
            rel="noreferrer"
            class="rounded-xl border border-stone-700 px-5 py-2.5 text-sm text-stone-200 transition hover:border-stone-500"
          >
            打开仓库
          </a>
        </div>
      </section>

      <!-- 理念 -->
      <section id="principles" class="scroll-mt-20 py-12">
        <h2 class="text-2xl font-semibold text-stone-100">理念</h2>
        <div class="mt-6 grid gap-4 sm:grid-cols-3">
          <div
            v-for="item in principles"
            :key="item.title"
            class="rounded-2xl border border-stone-800/80 bg-stone-900/40 p-5"
          >
            <h3 class="text-lg font-semibold text-amber-400">{{ item.title }}</h3>
            <p class="mt-2 text-sm leading-relaxed text-stone-400">{{ item.text }}</p>
          </div>
        </div>
      </section>

      <!-- 模块 -->
      <section id="modules" class="scroll-mt-20 py-12">
        <div class="flex items-baseline justify-between">
          <h2 class="text-2xl font-semibold text-stone-100">模块</h2>
          <span class="text-sm text-stone-500">{{ modules.length }} 个</span>
        </div>
        <div class="mt-6 grid gap-4 sm:grid-cols-2">
          <ModuleCard v-for="m in modules" :key="m.name" :module="m" />
        </div>
      </section>

      <!-- 快速开始 -->
      <section id="start" class="scroll-mt-20 py-12">
        <h2 class="text-2xl font-semibold text-stone-100">快速开始</h2>
        <p class="mt-3 text-sm text-stone-400">
          各模块保持原有构建方式，互不干扰，按需单独构建：
        </p>
        <pre
          class="mt-5 overflow-x-auto rounded-2xl border border-stone-800 bg-stone-900/60 p-5 text-sm leading-relaxed text-stone-300"
        ><code>{{ quickStart }}</code></pre>
        <p class="mt-3 text-xs text-stone-500">
          依赖版本、配置项与启动参数以各模块自带的 README、pom.xml、package.json 为准。
        </p>
      </section>
    </main>

    <footer class="mt-12 border-t border-stone-800/60">
      <div class="mx-auto flex max-w-5xl flex-col gap-2 px-6 py-8 text-xs text-stone-500 sm:flex-row sm:items-center sm:justify-between">
        <span>tiny — 模块做小，集群做大</span>
        <a
          href="https://github.com/xtpeach/tiny-series"
          target="_blank"
          rel="noreferrer"
          class="transition hover:text-stone-300"
        >
          github.com/xtpeach/tiny-series
        </a>
      </div>
    </footer>
  </div>
</template>
