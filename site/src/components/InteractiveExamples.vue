<script setup lang="ts">
import { ref } from 'vue'
import {
  StarAlertDialog,
  StarBottomSheet,
  StarButton,
  StarCheckbox,
  StarChoiceRow,
  StarDialog,
  StarPasswordField,
  StarSearchField,
  StarSlider,
  StarTabs,
  StarTextField
} from '@star/ui'
import Spec from './Spec.vue'

const keyword = ref('')
const searchMessage = ref('输入关键词，按回车执行搜索。')
const description = ref('可在多行输入框中填写任意备注。')
const outlined = ref('描边变体')
const password = ref('demo-password')
const choice = ref<string | number>('system')
const choices = [
  { value: 'system', label: '系统默认' },
  { value: 'light', label: '浅色' },
  { value: 'dark', label: '深色' }
]
const checked = ref(true)
const checkmark = ref(false)
const volume = ref(65)
const brightness = ref(0.4)
const tab = ref<string | number>('general')
const segmented = ref<string | number>('general')
const tabs = [
  { value: 'general', label: '通用' },
  { value: 'appearance', label: '外观' },
  { value: 'advanced', label: '高级' },
  { value: 'disabled', label: '不可用', disabled: true }
]
const tabDescriptions: Record<string, string> = {
  general: '调整应用的通用偏好与语言。',
  appearance: '设置界面颜色和主题。',
  advanced: '管理高级选项。'
}
const dialogOpen = ref(false)
const alertOpen = ref(false)
const sheetOpen = ref(false)
const sheetPosition = ref<'half' | 'expanded'>('half')
const sheetOptions = ref([
  { label: '显示摘要', enabled: true },
  { label: '显示修改时间', enabled: true },
  { label: '显示创建者', enabled: false },
  { label: '显示标签', enabled: true },
  { label: '显示状态', enabled: false },
  { label: '显示统计数据', enabled: true },
  { label: '显示备注', enabled: false },
  { label: '显示归档项目', enabled: false },
  { label: '记住本次选择', enabled: true }
])
const name = ref('新项目')
const result = ref('尚未执行操作')

function search() {
  searchMessage.value = keyword.value.trim() ? `搜索：${keyword.value}` : '请输入关键词。'
}
</script>

<template>
  <Spec id="fields" title="输入组件" note="常用填充式、可选描边、多行输入、密码显隐与带清除按钮的搜索框。">
    <div class="grid grid-cols-1 gap-star-xl sm:grid-cols-2">
      <div class="min-w-0 space-y-star-sm">
        <StarSearchField v-model="keyword" label="搜索" placeholder="搜索项目或设置" @search="search" @clear="searchMessage = '已清除关键词'" />
        <p class="text-star-caption text-star-on-surface-variant" aria-live="polite">{{ searchMessage }}</p>
      </div>
      <StarTextField v-model="outlined" label="描边变体" variant="outlined" />
      <StarTextField v-model="description" label="备注" multiline :rows="3" />
      <StarPasswordField v-model="password" label="密码" hint="点击眼睛图标切换可见状态" show-label="显示密码" hide-label="隐藏密码" />
      <div class="min-w-0 space-y-star-lg sm:col-span-2">
        <StarTextField label="只读字段" model-value="这段内容可以复制" read-only />
        <StarSearchField label="不可用的搜索" model-value="不可编辑" disabled />
      </div>
    </div>
    <code class="block break-words">{{ '<StarSearchField v-model="keyword" @search="search" />' }}</code>
  </Spec>

  <Spec id="selection" title="选择与调节" note="分段控件、互斥选项、复选框和滑动条，示例值可直接操作。">
    <div class="space-y-star-md">
      <StarTabs v-model="tab" :items="tabs" label="设置分类">
        <template #panel="{ item }">
          <div class="py-star-md text-star-body text-star-on-surface-variant">{{ tabDescriptions[String(item.value)] }}</div>
        </template>
      </StarTabs>
      <StarTabs v-model="segmented" variant="segmented" :items="tabs" label="分段选择" />
    </div>
    <div class="space-y-star-sm">
      <p class="text-star-caption text-star-on-surface-variant">主题偏好</p>
      <StarChoiceRow v-model="choice" :items="choices" label="主题偏好" />
      <p class="text-star-caption text-star-on-surface-variant">已选择：{{ choices.find(item => item.value === choice)?.label }}</p>
    </div>
    <div class="grid gap-star-xl sm:grid-cols-2">
      <div class="flex flex-col gap-star-md">
        <StarCheckbox v-model="checked" label="启用通知" hint="接收更新提醒" />
        <StarCheckbox v-model="checkmark" label="记住我的选择" variant="checkmark" />
        <StarCheckbox :model-value="true" label="不可更改" disabled />
      </div>
      <div class="min-w-0 space-y-star-xl">
        <StarSlider v-model="volume" label="音量" :max="100" :step="5">
          <template #value>{{ volume }}%</template>
        </StarSlider>
        <StarSlider v-model="brightness" label="亮度" :step="0.1">
          <template #value>{{ Math.round(brightness * 100) }}%</template>
        </StarSlider>
        <StarSlider :model-value="0.6" label="不可调节" disabled />
      </div>
    </div>
    <code class="block break-words">{{ '<StarSlider v-model="volume" :max="100" :step="5" />' }}</code>
  </Spec>

  <Spec id="dialogs" title="对话框与底部面板" note="普通对话框、确认操作、可交互的模态底部面板，均保留键盘退出与焦点恢复。">
    <div class="flex flex-wrap gap-star-md">
      <StarButton @click="dialogOpen = true">普通对话框</StarButton>
      <StarButton variant="tonal" @click="alertOpen = true">确认对话框</StarButton>
      <StarButton variant="quiet" @click="sheetPosition = 'half'; sheetOpen = true">底部面板</StarButton>
    </div>
    <div class="text-star-caption text-star-on-surface-variant" aria-live="polite">{{ result }}</div>
    <StarDialog v-model="dialogOpen" title="编辑项目">
      <StarTextField v-model="name" label="项目名称" />
      <template #negative="{ close }">
        <StarButton variant="quiet" @click="close()">取消</StarButton>
      </template>
      <template #positive="{ close }">
        <StarButton @click="result = `已保存 ${name}`; close()">保存</StarButton>
      </template>
    </StarDialog>
    <StarAlertDialog v-model="alertOpen" title="删除项目？" message="这是一项示例操作，不会修改真实数据。" confirm-label="删除" cancel-label="取消" danger @confirm="result = '已确认删除（示例）'" @cancel="result = '已取消操作'" />
    <StarBottomSheet v-model="sheetOpen" v-model:position="sheetPosition" title="显示选项" allow-half expand-label="展开面板" collapse-label="收起面板" close-label="关闭面板">
      <p class="text-star-body text-star-on-surface-variant">向上拖动把手可展开面板，向下拖动则收起或关闭。</p>
      <div class="mt-star-xl space-y-star-md">
        <StarChoiceRow v-model="choice" :items="choices" label="显示主题" />
        <div class="flex flex-col gap-star-lg py-star-md">
          <StarCheckbox v-for="option in sheetOptions" :key="option.label" v-model="option.enabled" :label="option.label" />
        </div>
      </div>
      <template #actions="{ close, expand }">
        <StarButton variant="quiet" @click="expand()">展开</StarButton>
        <StarButton @click="result = '已应用显示选项'; close()">应用</StarButton>
      </template>
    </StarBottomSheet>
    <code class="block break-words">{{ '<StarAlertDialog v-model="open" title="确认操作" @confirm="confirm" />' }}</code>
  </Spec>
</template>
