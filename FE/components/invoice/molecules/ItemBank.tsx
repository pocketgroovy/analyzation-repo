import { Box, IconButton, Stack, Typography } from '@mui/material'
import ArrowForwardIosIcon from '@mui/icons-material/ArrowForwardIos'

export type TItemBankProps = {
  selected?: boolean
  title: string
  subTitle?: string
  onClick?: () => void
}
const ItemBank = ({ title, selected, subTitle, onClick }: TItemBankProps) => {
  return (
    <Stack
      flexDirection={'row'}
      paddingX={2}
      paddingY={2}
      sx={{ cursor: 'pointer', backgroundColor: selected ? '#FEE4CE' : 'white' }}
      alignItems={'center'}
      onClick={onClick}
    >
      <Stack flexGrow={1} marginX={1} flexDirection={'column'} gap={0.5}>
        <Typography variant="body1" fontSize={15} color={'#48485a'} fontFamily={'HiraginoSans-W6'}>
          {title}
        </Typography>
        <Typography variant="body2" fontSize={12} color={'#7a7a7a'} fontFamily={'HiraginoSans-W3'}>
          {subTitle}
        </Typography>
      </Stack>
      <Box flexGrow={0}>
        <IconButton>
          <ArrowForwardIosIcon fontSize="small" sx={{ color: '#48485a' }} />
        </IconButton>
      </Box>
    </Stack>
  )
}

export default ItemBank
