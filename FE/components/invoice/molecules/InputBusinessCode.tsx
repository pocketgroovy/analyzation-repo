import { FormControl, FormHelperText, OutlinedInput } from '@mui/material'
import { ChangeEvent, useState } from 'react'

export type TInputBusinessCodeProps = {
  error?: string
  value?: string
  placeholder?: string
  setValue?: (value: string) => void
}

const InputBusinessCode = ({ error, value, placeholder = '1234567', setValue }: TInputBusinessCodeProps) => {
  const handleChangeValue = (e: ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value
    // if (value.length > 13) {
    //   return
    // }
    setValue?.(value)
  }
  return (
    <FormControl variant="filled" fullWidth sx={{ position: 'relative' }}>
      <OutlinedInput
        value={value}
        onChange={handleChangeValue}
        size="small"
        className="input-small"
        placeholder={placeholder}
      />
      <FormHelperText id="component-error-text" sx={{ color: '#da2647', position: 'absolute', bottom: -20 }}>
        {error}
      </FormHelperText>
    </FormControl>
  )
}

export default InputBusinessCode
