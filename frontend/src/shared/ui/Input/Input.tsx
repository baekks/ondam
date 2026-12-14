import { forwardRef, useId, type InputHTMLAttributes } from 'react'
import styles from './Input.module.css'

type InputProps = {
  label?: string
} & InputHTMLAttributes<HTMLInputElement>

export const Input = forwardRef<HTMLInputElement, InputProps>(function Input(
  { label, id, className, ...rest },
  ref,
) {
  const generatedId = useId()
  const inputId = id ?? generatedId

  return (
    <div className={[styles.field, className].filter(Boolean).join(' ')}>
      {label && (
        <label className={styles.label} htmlFor={inputId}>
          {label}
        </label>
      )}
      <input ref={ref} id={inputId} className={styles.input} {...rest} />
    </div>
  )
})
