<script setup lang="ts">
import { computed, ref } from 'vue'
import { StarButton, StarCard, StarShapes, StarSlider, StarSwitch, StarTextField, vStarShape } from '@star/ui'
import type { StarCornerStyle } from '@star/ui'
import shapeLicenseUrl from '@star/ui/shape-license.txt?url&no-inline'
import Spec from './Spec.vue'

const width = ref(200)
const height = ref(116)
const radius = ref(32)
const uneven = ref(false)
const rtl = ref(false)
const input = ref('连续曲率圆角')
const direction = computed(() => rtl.value ? 'rtl' as const : 'ltr' as const)
const makeShape = (style: StarCornerStyle) => uneven.value
  ? StarShapes.uneven({ topStart: radius.value, topEnd: radius.value / 2, bottomEnd: 0, bottomStart: radius.value }, style)
  : StarShapes.rounded(radius.value, style)
const continuous = computed(() => makeShape('continuous'))
const circular = computed(() => makeShape('circular'))
const continuousPath = computed(() => StarShapes.path(width.value, height.value, continuous.value, direction.value))
const circularPath = computed(() => StarShapes.path(width.value, height.value, circular.value, direction.value))
const presets = [
  { key: 'card', label: '卡片', shape: StarShapes.card },
  { key: 'button', label: '按钮', shape: StarShapes.button },
  { key: 'input', label: '输入框', shape: StarShapes.input },
  { key: 'segmentTrack', label: '分段容器', shape: StarShapes.segmentTrack },
  { key: 'segment', label: '分段', shape: StarShapes.segment },
  { key: 'iconBadge', label: '图标容器', shape: StarShapes.iconBadge },
  { key: 'navigationItem', label: '导航项', shape: StarShapes.navigationItem },
  { key: 'navigationRailItem', label: '图标栏导航', shape: StarShapes.navigationRailItem },
  { key: 'brand', label: '品牌图标', shape: StarShapes.brand },
  { key: 'pill', label: '圆形胶囊', shape: StarShapes.pill }
]
</script>

<template>
  <Spec id="shapes" title="连续曲率形状" note="Vue 移植 Kyant0/Shapes 的三次贝塞尔路径算法。下方以相同逻辑宽高、半径与布局方向对比连续曲率和普通圆弧，组件使用共享 StarShapes 令牌。">
    <div class="grid gap-star-lg sm:grid-cols-2">
      <div class="space-y-star-sm">
        <p class="text-star-label">连续曲率与普通圆弧</p>
        <div class="grid h-56 place-items-center rounded-star-card bg-star-background p-star-md">
          <svg :viewBox="`-2 -2 ${width + 4} ${height + 4}`" :width="width + 4" :height="height + 4" class="block max-h-full max-w-full" aria-label="连续曲率轮廓与普通圆弧对比">
            <path :d="continuousPath" fill="var(--star-color-primary-container)" stroke="var(--star-color-primary)" stroke-width="1" />
            <path :d="circularPath" fill="none" stroke="var(--star-color-on-surface-variant)" stroke-width="1" stroke-dasharray="4 3" />
          </svg>
        </div>
        <div class="flex flex-wrap gap-star-md text-star-caption">
          <span class="text-star-primary">实线：连续曲率</span>
          <span class="text-star-on-surface-variant">虚线：普通圆弧</span>
        </div>
      </div>
      <div class="space-y-star-lg">
        <StarSlider v-model="width" label="宽度" :min="96" :max="280" :step="1" :value-label="`${width}px`" />
        <StarSlider v-model="height" label="高度" :min="40" :max="168" :step="1" :value-label="`${height}px`" />
        <StarSlider v-model="radius" label="圆角半径" :min="0" :max="100" :step="1" :value-label="`${radius}px`" />
        <StarSwitch v-model="uneven" label="不等半径圆角" />
        <StarSwitch v-model="rtl" label="RTL 布局方向" />
      </div>
    </div>
    <div class="grid gap-star-md sm:grid-cols-2">
      <div class="min-w-0 space-y-star-sm">
        <p class="text-star-label">真实 DOM 裁剪与边框</p>
        <div class="flex min-h-48 items-center justify-center overflow-auto rounded-star-card bg-star-background p-star-sm">
          <div v-star-shape="continuous" :dir="direction" class="grid shrink-0 place-items-center text-star-label" :style="{ width: `${width}px`, height: `${height}px`, border: 'var(--star-size-border) solid var(--star-shape-border-color)', background: 'var(--star-color-surface)', '--star-shape-border-color': 'var(--star-color-outline)' }">
            <span>{{ width }} × {{ height }}</span>
          </div>
        </div>
      </div>
      <div class="min-w-0 space-y-star-sm">
        <p class="text-star-label">组件实际轮廓</p>
        <StarCard>
          <div class="space-y-star-md">
            <StarTextField v-model="input" label="输入框" />
            <div class="flex flex-wrap gap-star-sm">
              <StarButton>确认</StarButton>
              <StarButton variant="quiet">取消</StarButton>
            </div>
          </div>
        </StarCard>
      </div>
    </div>
    <div class="grid gap-star-md sm:grid-cols-2">
      <div class="space-y-star-sm">
        <div v-star-shape="StarShapes.capsule()" class="grid h-star-toolbar place-items-center bg-star-primary-container text-star-primary">连续曲率胶囊</div>
        <p class="text-star-caption text-star-on-surface-variant">按较短边的一半计算半径，保留 Kyant 的曲率过渡。</p>
      </div>
      <div class="space-y-star-sm">
        <div v-star-shape="StarShapes.pill" class="grid h-star-toolbar place-items-center bg-star-primary-container text-star-primary">圆弧胶囊</div>
        <p class="text-star-caption text-star-on-surface-variant">对应 Compose 的普通圆形胶囊，用于开关、标签和进度轨道。</p>
      </div>
    </div>
    <div class="grid grid-cols-2 gap-star-md sm:grid-cols-3 xl:grid-cols-5">
      <div v-for="preset in presets" :key="preset.key" class="min-w-0 space-y-star-sm">
        <div v-star-shape="preset.shape" class="grid h-star-toolbar place-items-center bg-star-primary-container text-star-primary" :style="{ borderRadius: `${preset.shape.radius}px` }">
          <span class="text-star-caption">{{ preset.shape.radius }}</span>
        </div>
        <p class="text-star-caption text-star-on-surface">{{ preset.label }}</p>
        <p class="break-words text-star-micro text-star-on-surface-variant">{{ preset.key }}</p>
      </div>
    </div>
    <code class="block break-words">{{ 'v-star-shape="StarShapes.rounded(16)"' }}</code>
    <p class="text-star-caption text-star-on-surface-variant">Based on Kyant0/Shapes · Copyright Kyant · <a :href="shapeLicenseUrl" target="_blank" rel="noreferrer" class="underline hover:text-star-primary">Apache-2.0 许可</a></p>
  </Spec>
</template>
