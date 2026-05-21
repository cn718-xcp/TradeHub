import type { Category } from '../api/product'

type RawCategory = Category & {
  parent_id?: number
  sort_order?: number
}

export const normalizeCategory = (raw: RawCategory): Category => ({
  ...raw,
  parentId: raw.parentId ?? raw.parent_id ?? 0,
  sortOrder: raw.sortOrder ?? raw.sort_order ?? 0,
})

const bySortOrder = (a: Category, b: Category) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0)

export const partitionCategories = (list: RawCategory[]) => {
  const normalized = list
    .map(normalizeCategory)
    .filter((item) => item.status !== 0)

  const level1 = normalized.filter((item) => (item.parentId ?? 0) === 0).sort(bySortOrder)

  const childrenMap = new Map<number, Category[]>()
  for (const item of normalized) {
    const parentId = item.parentId ?? 0
    if (parentId === 0) continue
    const bucket = childrenMap.get(parentId) ?? []
    bucket.push(item)
    childrenMap.set(parentId, bucket)
  }
  for (const children of childrenMap.values()) {
    children.sort(bySortOrder)
  }

  return { level1, childrenMap }
}

export const getChildCategoryIds = (childrenMap: Map<number, Category[]>, parentId: number) =>
  (childrenMap.get(parentId) ?? []).map((item) => item.id).filter((id): id is number => id != null)

export type CategoryCascaderOption = {
  value: number
  label: string
  children?: CategoryCascaderOption[]
}

export const buildCategoryCascaderOptions = (
  level1: Category[],
  childrenMap: Map<number, Category[]>,
): CategoryCascaderOption[] =>
  level1
    .filter((item) => item.id != null)
    .map((parent) => {
      const id = parent.id!
      const children = childrenMap.get(id) ?? []
      const option: CategoryCascaderOption = {
        value: id,
        label: parent.name ?? '未命名',
      }
      if (children.length > 0) {
        option.children = children
          .filter((child) => child.id != null)
          .map((child) => ({
            value: child.id!,
            label: child.name ?? '未命名',
          }))
      }
      return option
    })

export const buildCategoryLookup = (
  level1: Category[],
  childrenMap: Map<number, Category[]>,
): Map<number, Category> => {
  const lookup = new Map<number, Category>()
  for (const item of level1) {
    if (item.id != null) lookup.set(item.id, item)
  }
  for (const children of childrenMap.values()) {
    for (const item of children) {
      if (item.id != null) lookup.set(item.id, item)
    }
  }
  return lookup
}

export const formatCategoryPath = (
  category: Category | undefined,
  lookup: Map<number, Category>,
): string | undefined => {
  if (!category?.name) return undefined
  const parentId = category.parentId ?? 0
  if (parentId === 0) return category.name
  const parent = lookup.get(parentId)
  return parent?.name ? `${parent.name} / ${category.name}` : category.name
}
