import { ref, watch } from 'vue'

/** Match Compose's 7.5% jump threshold. Playback or drag updates should follow their source directly. */
export function useProgressJump(readValue: () => number | undefined) {
  const jump = ref(false)
  watch(readValue, (value, previous) => {
    jump.value = value !== undefined && previous !== undefined && Math.abs(value - previous) >= 7.5
  })
  return jump
}
