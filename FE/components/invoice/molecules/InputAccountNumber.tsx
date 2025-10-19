import { FormControl, FormHelperText, OutlinedInput, Typography } from '@mui/material'
import { set } from 'lodash'
import { ChangeEvent, useEffect, useState } from 'react'

export type TInputAccountNumberProps = {
  value?: string
  placeholder?: string
  setValue?: (value: string) => void
}

const InputAccountNumber = ({ value, placeholder = '1234567', setValue }: TInputAccountNumberProps) => {
  const [error, setError] = useState<string>()

  useEffect(() => {
    if (value === undefined) {
      return
    }
    if (value.length > 7) {
      setError('口座番号の文字数は、7文字以下でなければいけません。')
    } else {
      setError(undefined)
    }
  }, [value])
  const handleChangeValue = (e: ChangeEvent<HTMLInputElement>) => {
    const data = e.target.value
    setValue?.(data)
  }
  return (
    <FormControl variant="filled" fullWidth>
      <OutlinedInput
        value={value}
        onChange={handleChangeValue}
        size="small"
        className="input-small"
        placeholder={placeholder}
      />
      <FormHelperText id="component-error-text" sx={{ color: '#da2647', margin: '8px' }}>
        <Typography variant="body2" paddingLeft={1.75}>
          {error}
        </Typography>
        <Typography variant="body2">
          ※口座番号のお間違いが非常に多いです。特に「ゆうちょ銀行」の方は今一度お確かめの上ご記入ください。
        </Typography>
      </FormHelperText>
    </FormControl>
  )
}

export default InputAccountNumber
