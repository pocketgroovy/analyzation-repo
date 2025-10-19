import { Box, Divider, FormControl, FormHelperText, OutlinedInput, Stack, Typography } from '@mui/material'
import { ChangeEvent, useEffect, useState } from 'react'
import { hasAnySpecialCharacters } from './validate'

export type TEnterNoteProps = {
  value: string
  setDisable?: (value: boolean) => void
  setValue?: (value: string) => void
}

const EnterNote = ({ value, setValue, setDisable }: TEnterNoteProps) => {
  const [error, setError] = useState<string>()
  useEffect(() => {
    if (value === undefined) {
      return
    }
    const isValid = hasAnySpecialCharacters(value)
    if (isValid) {
      setError('機種依存文字や絵文字は使用できません。')
      setDisable?.(true)
      return
    }
    if (value.length > 500) {
      setError('機種依存文字（※半角カナを除く）や絵文字は使用できません。500文字以下で入力してください。')
      setDisable?.(false)
      return
    }
    setError(undefined)
    setDisable?.(false)
  }, [setDisable, value])

  const handleChangeValue = (e: ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value || ''
    if (value.length > 500) {
      setDisable?.(true)
    } else {
      setDisable?.(false)
    }
    setValue?.(value)
  }

  return (
    <Stack flexDirection={'column'}>
      <Box paddingY={2.5} paddingX={1}>
        <Typography color={'#323140'} fontSize={14}>
          口座名義が本名と異なる理由
        </Typography>
      </Box>
      <Divider sx={{ borderColor: '#f0f0f6' }} />
      <Stack flexDirection={'column'} rowGap={1.75} paddingY={2.25}>
        <Box paddingX={1}>
          <Typography fontSize={12} color={'#323140'}>
            口座名義と本名が同じ場合は入力不要です{' '}
          </Typography>
        </Box>
        <FormControl variant="filled" fullWidth>
          <OutlinedInput
            value={value}
            onChange={handleChangeValue}
            size="small"
            className="invoice-search"
            multiline
            rows={7}
          />
          <FormHelperText id="component-error-text" sx={{ color: '#da2647' }}>
            {error}
          </FormHelperText>
        </FormControl>
      </Stack>
    </Stack>
  )
}

export default EnterNote
