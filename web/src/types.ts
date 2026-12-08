export type StarButtonVariant = 'primary' | 'tonal' | 'quiet' | 'danger' | 'text'
export type StarButtonSize = 'sm' | 'md' | 'lg'

export type StarChipVariant = 'neutral' | 'brand'

export type StarBadgeTone = 'neutral' | 'hq' | 'sq' | 'hr'

export interface StarAdaptiveNavigationItem<Id extends string | number = string | number> {
  id: Id
  label: string
  disabled?: boolean
}
