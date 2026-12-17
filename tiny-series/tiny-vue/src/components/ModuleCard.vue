<script setup lang="ts">
import { ref } from 'vue'
import type { TinyModule } from '../data/modules'

const props = defineProps<{ module: TinyModule }>()
const expanded = ref(false)
</script>

<template>
  <article
    class="group relative flex flex-col rounded-2xl border border-stone-800/80 bg-stone-900/50 p-5 transition duration-200 hover:-translate-y-0.5 hover:border-amber-500/40 hover:bg-stone-900"
  >
    <div class="flex items-start justify-between gap-3">
      <div>
        <h3 class="font-mono text-base font-semibold text-stone-100">
          {{ props.module.name }}
        </h3>
        <p class="mt-1 text-sm text-amber-400/90">{{ props.module.tagline }}</p>
      </div>
      <span class="shrink-0 rounded-full border border-stone-700/70 px-2.5 py-0.5 text-xs text-stone-400">
        {{ props.module.build }}
      </span>
    </div>

    <p class="mt-3 text-sm leading-relaxed text-stone-400">
      {{ props.module.description }}
    </p>

    <ul class="mt-4 flex flex-wrap gap-1.5">
      <li
        v-for="tech in props.module.stack"
        :key="tech"
        class="rounded-md bg-stone-800/70 px-2 py-0.5 text-xs text-stone-300"
      >
        {{ tech }}
      </li>
    </ul>

    <div v-if="expanded" class="mt-4 space-y-2 border-t border-stone-800 pt-3 text-xs text-stone-400">
      <p class="font-mono text-stone-500">{{ props.module.path }}</p>
      <p v-if="props.module.notes" class="text-stone-400">{{ props.module.notes }}</p>
      <a
        v-if="props.module.repo"
        :href="props.module.repo"
        target="_blank"
        rel="noreferrer"
        class="inline-block text-amber-400 underline-offset-4 hover:underline"
      >
        原仓库 →
      </a>
    </div>

    <button
      type="button"
      class="mt-4 self-start text-xs text-stone-500 transition hover:text-amber-400"
      :aria-expanded="expanded"
      @click="expanded = !expanded"
    >
      {{ expanded ? '收起' : '详情' }}
    </button>
  </article>
</template>
