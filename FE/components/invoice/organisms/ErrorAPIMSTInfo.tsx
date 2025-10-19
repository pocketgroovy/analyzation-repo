import { Box, Button, Modal, Stack, Typography } from '@mui/material'
import ClearIcon from '@mui/icons-material/Clear'

const style = {
  position: 'absolute',
  top: '50%',
  left: '50%',
  transform: 'translate(-50%, -50%)',
  width: 342,
  height: 264,
  backgroundColor: '#ffffff',
  boxShadow: '0 2px 8px 0 rgba(133, 139, 148, 0.3)',
}

export type TErrorAPIMSTInfoProps = {
  open: boolean
  handleClose: () => void
}
const ErrorAPIMSTInfo = ({ open, handleClose }: TErrorAPIMSTInfoProps) => {
  return (
    <Modal open={open}>
      <Box sx={style}>
        <Stack height={'100%'} flexDirection={'column'} position={'relative'}>
          <Box position={'absolute'} right={16} top={16} sx={{ cursor: 'pointer' }} onClick={handleClose}>
            <ClearIcon sx={{ fontSize: '16px', color: '#a8a8a8' }} />
          </Box>
          <Stack alignItems={'center'} justifyContent={'center'} flexGrow={1}>
            <Typography fontSize={16} fontFamily={'HiraginoSans-W4'} color={'#39374f'}>
              エラーが発生されました。
            </Typography>
            <Typography fontSize={16} fontFamily={'HiraginoSans-W4'} color={'#39374f'}>
              再度に試してください。
            </Typography>
          </Stack>
          <Box flexGrow={0} width={'100%'}>
            <Button
              variant={'contained'}
              fullWidth
              sx={{
                backgroundColor: '#fdb650 !important',
                paddingY: 1.5,
                borderRadius: 0,
                boxShadow: 'none',
                ':hover': { opacity: 0.8 },
              }}
              onClick={handleClose}
            >
              <Typography color={'#ffffff'} fontSize={16} fontWeight={500} fontFamily={'HiraginoSans-W5'}>
                OK
              </Typography>
            </Button>
          </Box>
        </Stack>
      </Box>
    </Modal>
  )
}

export default ErrorAPIMSTInfo
