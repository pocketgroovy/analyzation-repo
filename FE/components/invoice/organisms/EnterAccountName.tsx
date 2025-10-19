import { Box, Divider, FormControl, OutlinedInput, Stack, Typography } from '@mui/material'
import { ChangeEvent } from 'react'

import InputAccountName from '../molecules/InputAccountName'

export type TEnterAccountNameProps = {
  value: string
  setValue: (value: string) => void
  setDisable: (value: boolean) => void
}

const EnterAccountName = ({ value, setValue, setDisable }: TEnterAccountNameProps) => {
  return (
    <Stack flexDirection={'column'}>
      <Box paddingY={2.5} paddingX={1}>
        <Typography color={'#323140'} fontSize={14}>
          口座名義（カナ）
        </Typography>
      </Box>
      <Divider sx={{ borderColor: '#f0f0f6' }} />
      <Stack flexDirection={'column'} rowGap={1.75} paddingY={2.25}>
        <Box paddingX={1}>
          <Typography fontSize={12} color={'#323140'}>
            全角カタカナで正しい口座名義を入力してください
          </Typography>
        </Box>
        <InputAccountName value={value} setValue={setValue} setDisable={setDisable} />
      </Stack>
    </Stack>
  )
}

export default EnterAccountName
