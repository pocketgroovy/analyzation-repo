import { Box, Button, Grid, Modal, Stack, Typography } from '@mui/material'
import ClearIcon from '@mui/icons-material/Clear'

const style = {
  position: 'absolute',
  top: '50%',
  left: '50%',
  transform: 'translate(-50%, -50%)',
  width: 400,
  backgroundColor: '#ffffff',
  boxShadow: '0 2px 8px 0 rgba(133, 139, 148, 0.3)',
}

export type TNotExitsBankProps = {
  open: boolean
  content: string
  content2?: string
  submitTitle?: string
  handleClose: () => void
  handleSumit: () => void
}
const NotExitsBank = ({ open, content, content2, submitTitle, handleClose, handleSumit }: TNotExitsBankProps) => {
  return (
    <Modal open={open}>
      <Box sx={style}>
        <Stack flexDirection={'column'} position={'relative'}>
          <Box position={'absolute'} right={16} top={16} sx={{ cursor: 'pointer' }} onClick={handleClose}>
            <ClearIcon sx={{ fontSize: '16px', color: '#a8a8a8' }} />
          </Box>
          <Stack alignItems={'center'} justifyContent={'center'} flexGrow={1} height={36}></Stack>
          <Box textAlign={'center'} width={'100%'} marginBottom={4}>
            <Typography fontSize={16} fontFamily={'HiraginoSans-W3'} color={'#dc5851'}>
              {content}
            </Typography>
            <Typography fontSize={16} fontFamily={'HiraginoSans-W3'} color={'#dc5851'}>
              {content2}
            </Typography>
          </Box>
          <Grid container marginTop={1.5}>
            <Grid item xs={6}>
              <Button
                variant={'contained'}
                onClick={handleClose}
                fullWidth
                sx={{
                  backgroundColor: '#e5e8ec !important',
                  paddingY: 1.5,
                  borderRadius: 0,
                  boxShadow: 'none',
                  ':hover': { opacity: 0.8 },
                }}
              >
                <Typography color={'#858b94'} fontSize={16} fontWeight={500} fontFamily={'HiraginoSans-W5'}>
                  いいえ
                </Typography>
              </Button>
            </Grid>
            <Grid item xs={6}>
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
                onClick={handleSumit}
              >
                <Typography color={'#ffffff'} fontSize={16} fontWeight={500} fontFamily={'HiraginoSans-W5'}>
                  {submitTitle || 'OK'}
                </Typography>
              </Button>
            </Grid>
          </Grid>
        </Stack>
      </Box>
    </Modal>
  )
}

export default NotExitsBank
