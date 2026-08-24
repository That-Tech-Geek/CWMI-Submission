import type { ReactNode } from 'react'

export function IconWell({
  size = 46,
  iconSize = 24,
  variant,
  children,
}: {
  size?: number
  iconSize?: number
  variant: 'saffron' | 'navy' | 'green' | 'dark'
  children: ReactNode
}) {
  return (
    <span className={`icon-well well-${variant}`} style={{ width: size, height: size }} aria-hidden>
      <span style={{ display: 'grid', placeItems: 'center', width: iconSize, height: iconSize }}>{children}</span>
    </span>
  )
}

export function ExpandCollapse({ open, children }: { open: boolean; children: ReactNode }) {
  return (
    <div className={`collapsible${open ? ' open' : ''}`}>
      <div>{children}</div>
    </div>
  )
}
