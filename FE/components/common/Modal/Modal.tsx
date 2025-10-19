import React, { ReactElement, ReactNode, useEffect, useRef, useState } from 'react'
import { createPortal } from 'react-dom'
import styles from './Modal.module.css'

type PortalProps = {
  children: ReactNode
  show: boolean
  center?: boolean
  index?: number
  maxWidth?: any
  animate?: boolean
}
const Portal: React.FC<PortalProps> = ({
  animate = true,
  maxWidth = 343,
  index = 99,
  center = false,
  children,
  show,
  ...props
}) => {
  const [element, setElement] = useState<any>()

  useEffect(() => {
    if (document) setElement(document.body)
  }, [])

  useEffect(() => {
    if (document) {
      if (document.querySelector('.show')) {
        document.body.style.overflowY = 'hidden'
      } else {
        document.body.style.overflowY = 'auto'
      }
    }
  }, [show])

  if (!element) {
    return null
  }

  return createPortal(
    <>
      <div
        className={['overlay', show ? 'show' : '', animate ? styles.animate : ''].join(' ')}
        style={{ zIndex: index }}
      >
        <div className={[styles.modal, center ? styles.center : null, show ? '' : styles.hide].join(' ')} {...props}>
          <div className={[styles.content].join(' ')} style={{ zIndex: index + 1, maxWidth: maxWidth }}>
            {children}
          </div>
        </div>
      </div>
    </>,
    element as Element
  )
}

export default Portal
