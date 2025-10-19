import { Box, Button, Divider, FormHelperText, Stack, Typography } from '@mui/material'
import { InputBusinessCode } from '../molecules'
import { useEffect, useMemo, useState } from 'react'

const regex = /^\d{13}$/

const CastInvoiceTemplate = ({
  defaultTaxCode,
  handleSubmitTaxCode,
}: {
  defaultTaxCode?: string
  handleSubmitTaxCode: (taxCode: string) => void
}) => {
  const [businessCode, setBusinessCode] = useState<string>('')

  useEffect(() => {
    if (defaultTaxCode) {
      setBusinessCode(defaultTaxCode)
    }
  }, [defaultTaxCode])

  const errorInput = useMemo(() => {
    const check = !!businessCode.split('').find((character) => {
      const code = character.charCodeAt(0)
      return (code >= 0x2000 && code <= 0xff60) || code >= 0xffa0
    })

    if (!businessCode) {
      return undefined
    }
    if (!regex.test(businessCode) || check) {
      return '13文字で入力してください（半角数字）'
    }
    return undefined
  }, [businessCode])

  const disableButton = useMemo(() => {
    if (!businessCode || errorInput) {
      return true
    }
    return false
  }, [businessCode, errorInput])
  return (
    <Stack bgcolor={'#ffffff'} paddingX={2} paddingBottom={6} flexDirection={'column'} alignItems={'center'}>
      <Box paddingY={2.5} textAlign={'left'} sx={{ width: '100%' }}>
        <Typography variant="h2" fontSize={16} color={'#48485a'} fontFamily={'HiraginoSans-W4'}>
          適格請求書発行事業者登録番号
        </Typography>
      </Box>
      <Divider sx={{ borderColor: '#dddddd', width: '100%' }} />
      <Stack marginY={2.5} flexDirection={'column'} rowGap={1.25} sx={{ width: '100%' }}>
        <Box textAlign={'left'} sx={{ width: '100%' }}>
          <Typography variant="body1" fontSize={14} color={'#323140'} fontFamily={' HiraginoSans-W3'}>
            登録番号（半角数字）
          </Typography>
        </Box>
        <Stack flexDirection={'row'} alignItems={'center'}>
          <Box flexGrow={0} paddingX={1.5}>
            <Typography variant="body1" fontSize={14} color={'#323140'} fontFamily={' HiraginoSans-W3'}>
              T
            </Typography>
          </Box>
          <Box flexGrow={1}>
            <InputBusinessCode value={businessCode} setValue={setBusinessCode} placeholder="" error={errorInput} />
          </Box>
        </Stack>
        <Box marginTop={0.75}>
          <Typography variant="body1" fontSize={12} color={'#48485a'} fontFamily={'HiraginoSans-W4'}>
            (Tを除く13桁の半角数字）
          </Typography>
        </Box>
      </Stack>
      <Box marginY={1.5} width={'100%'}>
        <Button
          fullWidth
          variant="contained"
          sx={{
            backgroundImage: !disableButton ? 'linear-gradient(262deg, #fcc85b, #fb9943 2%)' : undefined,
            backgroundColor: 'rgba(0, 0, 0, 0.12)',
            paddingY: '10px',
            boxShadow: 'none',
          }}
          onClick={() => handleSubmitTaxCode(businessCode)}
          disabled={disableButton}
        >
          <Typography
            variant="caption"
            color={!disableButton ? '#ffffff' : undefined}
            fontWeight={500}
            fontSize={16}
            fontFamily={'HiraginoSans-W5'}
          >
            登録
          </Typography>
        </Button>
      </Box>
    </Stack>
  )
}

export default CastInvoiceTemplate
