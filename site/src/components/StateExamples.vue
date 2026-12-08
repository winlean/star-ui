<script setup lang="ts">
import { ref } from 'vue'
import { StarButton, StarContentState, StarProgress, StarSlidingPanel, StarSpinner, StarStats, StarToast } from '@star/ui'
import Spec from './Spec.vue'

const state = ref<'loading' | 'empty' | 'error' | 'content'>('error')
let toast = ref<{ post: (message: string) => void }>()
const expanded = ref(false)
const panelAction = ref(0)
const stats = [
  { value: '1,284', label: '条记录' },
  { value: 32, label: '项目' },
  { value: '98%', label: '完成度' }
]
</script>

<template>
  <Spec id="states" title="状态反馈" note="从 Star Music 的 ContentState 与 ComposeToast 提取：空状态、加载中、失败重试、轻量提示。">
    <div class="flex flex-wrap gap-star-md">
      <StarButton size="sm" :variant="state === 'loading' ? 'primary' : 'quiet'" @click="state = 'loading'">加载中</StarButton>
      <StarButton size="sm" :variant="state === 'empty' ? 'primary' : 'quiet'" @click="state = 'empty'">空状态</StarButton>
      <StarButton size="sm" :variant="state === 'error' ? 'primary' : 'quiet'" @click="state = 'error'">失败</StarButton>
      <StarButton size="sm" :variant="state === 'content' ? 'primary' : 'quiet'" @click="state = 'content'">正常内容</StarButton>
    </div>
    <div class="rounded-star-card border border-star-outline p-star-md">
      <StarContentState
        :state="state"
        :title="{ loading: '加载中', empty: '暂无内容', error: '加载失败', content: '' }[state]"
        :description="state === 'error' ? '连接暂时不可用，请重试。' : state === 'empty' ? '创建项目后会在这里显示。' : undefined"
        retry-label="重试"
        @retry="state = 'content'"
      >
        <div class="grid min-h-44 place-items-center text-star-label text-star-on-surface-variant">内容已就绪</div>
      </StarContentState>
    </div>
    <div class="flex flex-wrap items-center gap-star-xl">
      <StarSpinner size="sm" label="加载中" />
      <StarSpinner label="加载中" />
      <StarSpinner :value="65" label="加载进度" />
      <div class="min-w-32 flex-1"><StarProgress indeterminate :value="0" label="同步中" /></div>
    </div>
    <div class="flex flex-wrap gap-star-md">
      <StarButton variant="tonal" @click="toast?.post('保存成功')">显示提示</StarButton>
      <StarButton variant="quiet" @click="toast?.post('已提交'); toast?.post('同步完成')">连续提示</StarButton>
      <StarToast ref="toast" />
    </div>
    <code class="block break-words">{{ '<StarContentState state="empty" title="暂无内容" />' }}</code>
  </Spec>

  <Spec id="details" title="统计与拖动面板" note="纯展示数据的统计行，以及从 SlidingPanel 泛化的可展开、可拖动容器，不包含播放器逻辑。">
    <StarStats :items="stats" />
    <div class="h-72 overflow-hidden rounded-star-input border border-star-outline">
      <StarSlidingPanel v-model="expanded" label="详细信息" :collapsed-height="64" collapse-on-overscroll>
        <div class="space-y-star-md p-star-xl">
          <h3 class="text-star-detail-title">主内容</h3>
          <p class="text-star-body text-star-on-surface-variant">独立底部按钮不会触发展开；拖动把手或点击展开按钮切换面板。</p>
        </div>
        <template #collapsed>
          <div class="flex min-w-0 flex-1 items-center justify-between gap-star-sm px-star-md">
            <span class="truncate text-star-label">详情摘要 · {{ panelAction }}</span>
            <StarButton variant="tonal" size="sm" @click="panelAction++">独立操作</StarButton>
          </div>
        </template>
        <template #panel="{ collapse }">
          <p class="text-star-body text-star-on-surface-variant">面板内容可以是表单、选项、详情或任何其他布局。在滚动到顶部后继续下拉可收起面板。</p>
          <div class="space-y-star-md py-star-lg">
            <p v-for="item in 12" :key="item" class="text-star-body">详情 {{ item }}</p>
          </div>
          <StarButton variant="tonal" @click="collapse()">收起面板</StarButton>
        </template>
      </StarSlidingPanel>
    </div>
    <code class="block break-words">{{ '<StarSlidingPanel v-model="expanded" label="详细信息">…</StarSlidingPanel>' }}</code>
  </Spec>
</template>
