import type { Directive, DirectiveBinding } from 'vue'
import { usePermissionStore } from '@/stores/permission'

type PermissionEl = HTMLElement & {
  __vp_unsub__?: () => void
  __vp_code__?: string
}

const applyPermission = (el: PermissionEl) => {
  const permissionStore = usePermissionStore()
  const code = el.__vp_code__ || ''
  el.style.display = permissionStore.hasPermission(code) ? '' : 'none'
}

export const vPermission: Directive = {
  mounted(el: PermissionEl, binding: DirectiveBinding) {
    el.__vp_code__ = binding.value
    applyPermission(el)
    const permissionStore = usePermissionStore()
    el.__vp_unsub__ = permissionStore.$subscribe(() => {
      applyPermission(el)
    })
  },
  updated(el: PermissionEl, binding: DirectiveBinding) {
    el.__vp_code__ = binding.value
    applyPermission(el)
  },
  unmounted(el: PermissionEl) {
    el.__vp_unsub__?.()
    delete el.__vp_unsub__
    delete el.__vp_code__
  }
}

export function hasPermission(code: string): boolean {
  const permissionStore = usePermissionStore()
  return permissionStore.hasPermission(code)
}

export function hasMenu(code: string): boolean {
  const permissionStore = usePermissionStore()
  return permissionStore.hasMenu(code)
}