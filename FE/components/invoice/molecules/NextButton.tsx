import { Button, Typography } from '@mui/material'
import { MouseEvent } from 'react'

export type TNextButtonProps = {
  lastStep?: boolean
  disabled?: boolean
  hanleClick?: (event?: MouseEvent<HTMLButtonElement>) => void
}

const NextButton = ({ lastStep = false, disabled, hanleClick }: TNextButtonProps) => {
  return (
    <Button
      variant="contained"
      fullWidth
      sx={{
        backgroundColor: '#fdb650',
        paddingY: 2,
        ':hover': { opacity: 0.8, backgroundColor: '#fdb650' },
      }}
      disabled={disabled}
      onClick={hanleClick}
    >
      <Typography color={'#fff'} fontSize={16} fontWeight={500} fontFamily={'HiraginoSans-W5'}>
        {lastStep ? '保存する' : '次へ'}
      </Typography>
    </Button>
  )
}

export default NextButton
