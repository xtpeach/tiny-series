// 把前端构建产物复制到后端的 static 目录（zfile 后端从 file:static/ 读取静态资源）。
// 用法：pnpm build:server（或 node scripts/copy-dist.mjs）
import { cp, rm, mkdir } from 'node:fs/promises'
import { existsSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const here = dirname(fileURLToPath(import.meta.url))
const dist = resolve(here, '../dist')
const target = resolve(here, '../../static')

if (!existsSync(dist)) {
  console.error('未找到 dist 目录，请先执行 vite build')
  process.exit(1)
}

await rm(target, { recursive: true, force: true })
await mkdir(target, { recursive: true })
await cp(dist, target, { recursive: true })

console.log(`已复制 ${dist} -> ${target}`)
