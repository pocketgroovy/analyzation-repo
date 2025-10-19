import React, { ReactNode } from 'react'

import styles from './Button.module.css'

interface ButtonProps extends React.DetailsHTMLAttributes<HTMLDivElement> {
  children?: ReactNode
  disabled?: boolean
  variant?: string
  icon?: string
  rest?: any[]
}
const Button: React.FC<ButtonProps> = (props) => {
  const { children, icon, variant = 'rounded-yellow', disabled, ...rest } = props
  const buttonClassNames = [styles.buttonWrap, styles[variant], icon ? styles.buttonIcon : '', disabled ? styles.disabled : '']
    .filter((x) => x)
    .join('  ')
  return (
    <div className={buttonClassNames} {...rest}>
      {icon && <img src={icon} alt="icon button" style={{ width: 55, height: 55 }} />}
      <p className={styles.buttonContent}>{children}</p>
    </div>
  )
}

export default Button
