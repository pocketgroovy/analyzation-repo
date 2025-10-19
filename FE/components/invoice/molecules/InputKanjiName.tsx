import { FormControl, FormHelperText, OutlinedInput } from '@mui/material'
import { ChangeEvent, useEffect, useState } from 'react'
import { hasAnySpecialCharacters } from '../organisms/validate'

const regexPattern = /^[\u4E00-\u9FFF0-9a-zA-Z\s]{1,50}$/g

export type TInputKanjiNameProps = {
  value?: string
  setValue?: (value: string) => void
  setDisable: (value: boolean) => void
}

const InputKanjiName = ({ value, setValue, setDisable }: TInputKanjiNameProps) => {
  const [error, setError] = useState<string>()
  useEffect(() => {
    if (value === undefined) {
      return
    }
    if (!value) {
      setDisable(true)
      setError(undefined)
      return
    }
    const isValid = hasAnySpecialCharacters(value)
    if (isValid) {
      setError('機種依存文字や絵文字は使用できません。')
      setDisable(true)
      return
    }
    if (value.length > 50) {
      setError('機種依存文字（※半角カナを除く）や絵文字は使用できません。50文字以下で入力してください。')
      setDisable(true)
      return
    }
    setError(undefined)
    setDisable(false)
  }, [setDisable, value])

  const handleChangeValue = (e: ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value || ''
    setValue?.(value.trimStart())
  }

  return (
    <FormControl variant="filled" fullWidth>
      <OutlinedInput
        value={value}
        onChange={handleChangeValue}
        size="small"
        className="invoice-search"
        type="text"
        onFocus={() => {
          setValue?.((value || '')?.trimEnd())
        }}
      />
      <FormHelperText id="component-error-text" sx={{ color: '#da2647' }}>
        {error}
      </FormHelperText>
    </FormControl>
  )
}

export default InputKanjiName
