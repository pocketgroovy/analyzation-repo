import { Box, Button, Divider, Grid, Stack, Typography } from '@mui/material'

export enum EAccountType {
  COMMON = 'NORMAL',
  CURRENT = 'TEMP',
}
export type TSelectAccountTypeProps = {
  selectType?: EAccountType
  handleChangeType?: (value: EAccountType) => void
}

const SelectAccountType = ({ selectType, handleChangeType }: TSelectAccountTypeProps) => {
  const getStyleButton = (value: EAccountType) => {
    if (value === selectType) {
      return {
        backgroundColor: '#fdb650 !important',
        paddingY: 2,
        ':hover': { opacity: 0.8 },
      }
    }
    return {
      borderColor: '#979797 !important',
      backgroundColor: '#ffffff !important',
      paddingY: 2,
      ':hover': { opacity: 0.8 },
    }
  }

  const getVariant = (value: EAccountType) => {
    if (value === selectType) {
      return 'contained'
    }
    return 'outlined'
  }

  const getColorButton = (value: EAccountType) => {
    if (value === selectType) {
      return '#fff'
    }
    return '#48485a'
  }
  return (
    <Stack flexDirection={'column'}>
      <Box paddingY={2.5} paddingX={1}>
        <Typography color={'#323140'} fontSize={14}>
          口座種別の選択
        </Typography>
      </Box>
      <Divider sx={{ borderColor: '#f0f0f6' }} />
      <Grid container columnSpacing={3.5} paddingY={2.5}>
        <Grid item xs={6}>
          <Button
            variant={getVariant(EAccountType.COMMON)}
            fullWidth
            sx={getStyleButton(EAccountType.COMMON)}
            onClick={() => handleChangeType?.(EAccountType.COMMON)}
          >
            <Typography color={getColorButton(EAccountType.COMMON)} fontSize={16} fontWeight={500}>
              普通
            </Typography>
          </Button>
        </Grid>
        <Grid item xs={6}>
          <Button
            variant={getVariant(EAccountType.CURRENT)}
            fullWidth
            sx={getStyleButton(EAccountType.CURRENT)}
            onClick={() => handleChangeType?.(EAccountType.CURRENT)}
          >
            <Typography color={getColorButton(EAccountType.CURRENT)} fontSize={16} fontWeight={500}>
              当座
            </Typography>
          </Button>
        </Grid>
      </Grid>
    </Stack>
  )
}

export default SelectAccountType
