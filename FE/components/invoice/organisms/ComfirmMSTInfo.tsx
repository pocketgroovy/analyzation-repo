import { Box, Button, Grid, Modal, Stack, Typography } from '@mui/material'
import ClearIcon from '@mui/icons-material/Clear'

const style = {
  position: 'absolute',
  top: '50%',
  left: '50%',
  transform: 'translate(-50%, -50%)',
  width: 342,
  backgroundColor: '#ffffff',
  boxShadow: '0 2px 8px 0 rgba(133, 139, 148, 0.3)',
}

export type TComfirmMSTInfoProps = {
  ownerName: string
  accountHolderName: string
  open: boolean
  handleClose: () => void
  handleSumit: () => void
}
const ComfirmMSTInfo = ({ ownerName, accountHolderName, open, handleClose, handleSumit }: TComfirmMSTInfoProps) => {
  return (
    // 登録番号の氏名または名称
    <Modal open={open}>
      <Box sx={style}>
        <Stack flexDirection={'column'} position={'relative'}>
          <Box position={'absolute'} right={16} top={16} sx={{ cursor: 'pointer' }} onClick={handleClose}>
            <ClearIcon sx={{ fontSize: '16px', color: '#a8a8a8' }} />
          </Box>
          <Box textAlign={'center'} width={'100%'} marginBottom={'54px'} marginTop={2.75}>
            <Typography fontSize={16} fontFamily={' HiraginoSans-W4 !important'} color={'#39374f'}>
              氏名または名称の確認
            </Typography>
          </Box>
          {accountHolderName != null && accountHolderName != '' && (
            <>
              <Box textAlign={'center'} width={'100%'} marginBottom={'13px'}>
                <Typography fontSize={12} fontFamily={' HiraginoSans-W3 !important'} color={'#000'}>
                  {'登録されている口座名義'}
                </Typography>
              </Box>
              <Box textAlign={'center'} width={'100%'} marginBottom={'30px'}>
                <Typography fontSize={14} fontFamily={' HiraginoSans-W6 !important'} color={'#000'} fontWeight={600}>
                  {accountHolderName}
                </Typography>
              </Box>
            </>
          )}

          <Box textAlign={'center'} width={'100%'} marginBottom={'13px'}>
            <Typography fontSize={12} fontFamily={' HiraginoSans-W3 !important'} color={'#000'}>
              {'登録番号の氏名または名称'}
            </Typography>
          </Box>
          <Box textAlign={'center'} width={'100%'} marginBottom={'37px'}>
            <Typography fontSize={14} fontFamily={' HiraginoSans-W6 !important'} color={'#000'} fontWeight={600}>
              {ownerName}
            </Typography>
          </Box>
          <Box textAlign={'center'} width={'100%'} marginBottom={'6px'}>
            <Typography fontSize={13} fontFamily={' HiraginoSans-W3 !important'} color={'#858b94'}>
              お間違いないですか？
            </Typography>
          </Box>
          <Box textAlign={'center'} width={'100%'}>
            <Typography fontSize={13} fontFamily={'HiraginoSans-W3 !important'} color={'#dc5851'} lineHeight={'18px'}>
              口座名義と登録番号の氏名または名称が違う場合、
            </Typography>
            <Typography fontSize={13} fontFamily={'HiraginoSans-W3 !important'} color={'#dc5851'} lineHeight={'18px'}>
              報酬の振込ができない可能性がございます。
            </Typography>
          </Box>
          <Grid container marginTop={'30px'}>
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
                  キャンセル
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
                  OK
                </Typography>
              </Button>
            </Grid>
          </Grid>
        </Stack>
      </Box>
    </Modal>
  )
}

export default ComfirmMSTInfo
