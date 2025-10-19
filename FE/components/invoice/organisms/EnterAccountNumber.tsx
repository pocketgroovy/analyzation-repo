import { Box, Stack, Typography } from '@mui/material'
import { InputAccountNumber } from '../molecules'

export type TEnterAccountNumberProps = { value: string; setValue?: (value: string) => void }

const EnterAccountNumber = ({ value, setValue }: TEnterAccountNumberProps) => {
  return (
    <Stack flexDirection={'column'} rowGap={1.75}>
      <Box paddingX={1}>
        <Typography fontSize={12} color={'#323140'}>
          半角数字7桁以下の口座番号を入力してください。
        </Typography>
      </Box>
      <InputAccountNumber value={value} setValue={setValue} />
    </Stack>
  )
}

export default EnterAccountNumber
