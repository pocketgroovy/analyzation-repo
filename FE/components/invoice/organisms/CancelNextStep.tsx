import { Button, Stack, Typography } from '@mui/material'
import { NextButton } from '../molecules'

export type TCancelNextStepProps = {
  lastStep?: boolean
  disable?: boolean
  handleNextStep?: () => void
  handleCancelStep?: () => void
}

const CancelNextStep = ({ lastStep, disable, handleNextStep, handleCancelStep }: TCancelNextStepProps) => {
  return (
    <Stack flexDirection={'column'} gap={6.25}>
      <NextButton lastStep={lastStep} disabled={disable} hanleClick={handleNextStep} />
      <Button
        variant="outlined"
        fullWidth
        sx={{
          borderColor: '#979797 !important',
          backgroundColor: '#fff',
          paddingY: 2,
          ':hover': { opacity: 0.8 },
        }}
        onClick={handleCancelStep}
      >
        <Typography color={'#48485a'} fontSize={16} fontWeight={500}>
          キャンセル
        </Typography>
      </Button>
    </Stack>
  )
}

export default CancelNextStep
