import {
  Box,
  Button,
  Divider,
  FormControl,
  FormControlLabel,
  FormHelperText,
  OutlinedInput,
  Radio,
  RadioGroup,
  Stack,
  Typography,
} from '@mui/material'
import { ChangeEvent, useEffect, useMemo, useState } from 'react'
import { NextButton } from '../molecules'

const CustomerRadio = (props: any) => (
  <Radio
    {...props}
    sx={{
      color: '#dddddd',
      padding: 0,
      paddingRight: '16px',
      '&.Mui-checked': {
        color: '#fdb650',
      },
      ':hover': { backgroundColor: 'transparent !important' },
    }}
  />
)

export type Step1Value = {
  accountNameType?: string
  businessCode?: string | null
}
export type TMH0004TemplateProps = {
  defaultValue?: Step1Value
  handleSaveStep?: (value: Step1Value) => void
  handleSaveData?: (value: Step1Value) => void
}

const regex = /^\d{13}$/

const MH0004Template = ({ defaultValue, handleSaveStep, handleSaveData }: TMH0004TemplateProps) => {
  const [accountNameType, setAccountNameType] = useState<string>('PERSONAL')
  const [error, setError] = useState<string>()
  const [businessCode, setBusinessCode] = useState<string>()

  useEffect(() => {
    if (defaultValue) {
      setAccountNameType(defaultValue?.accountNameType || 'PERSONAL')
      setBusinessCode(defaultValue.businessCode || '')
      if (defaultValue.businessCode && !regex.test(defaultValue.businessCode)) {
        setError('13文字で入力してください（半角数字）')
      } else {
        setError(undefined)
      }
    }
  }, [defaultValue])

  const isDisable = useMemo(() => {
    if (accountNameType === 'LEGAL' && (error || !businessCode)) {
      return true
    }
    return false
  }, [businessCode, error, accountNameType])

  const styleInput = useMemo(() => {
    if (error) {
      return { bgcolor: '#feeeef', borderColor: '#e98687' }
    }
    return {}
  }, [error])

  const handleChangeBank = (event: ChangeEvent<HTMLInputElement>) => {
    const value = event.target.value
    setError('')
    setAccountNameType(value)
    handleSaveData?.({ accountNameType: value, businessCode })
  }

  const handleChangeBusinessCode = (event: ChangeEvent<HTMLInputElement>) => {
    const value = event.target.value

    setBusinessCode?.(value)
    handleSaveData?.({ accountNameType, businessCode: value })
    if (!regex.test(value)) {
      setError('13文字で入力してください（半角数字）')
    } else {
      setError(undefined)
    }
  }

  const hanldeNextStep = () => {
    if (accountNameType === 'LEGAL') {
      handleSaveStep?.({ accountNameType, businessCode })
    } else {
      handleSaveStep?.({ accountNameType, businessCode: null })
    }
  }
  return (
    <Stack bgcolor={'#ffffff'} paddingX={2} flexDirection={'column'} alignItems={'center'}>
      <Box paddingX={1} paddingY={2.5} textAlign={'left'} sx={{ width: '100%' }}>
        <Typography variant="h2" fontSize={16} color={'#323140'} fontWeight={500} fontFamily={'HiraginoSans-W4'}>
          振込先口座
        </Typography>
      </Box>
      <Divider sx={{ borderColor: '#f0f0f6', width: '100%' }} />
      <Stack marginTop={4} marginBottom={5} flexDirection={'column'} width={'100%'} rowGap={5}>
        <Stack flexDirection={'column'} rowGap={2}>
          <FormControl sx={{ marginLeft: 2.5 }}>
            <Typography
              fontFamily={'HiraginoSans-W6'}
              variant="caption"
              sx={{ marginLeft: -2.5, marginBottom: 1.5, fontSize: 13, color: '#48485a', fontWeight: 700 }}
            >
              口座名義区分
            </Typography>
            <RadioGroup
              aria-labelledby="aria-labelledby"
              value={accountNameType}
              name="radio-buttons-group"
              sx={{ rowGap: 2 }}
              onChange={handleChangeBank}
            >
              <FormControlLabel
                value={'PERSONAL'}
                control={<CustomerRadio />}
                label={
                  <Typography fontSize={13} fontFamily={'HiraginoSans-W4'}>
                    個人名義
                  </Typography>
                }
              />
              <FormControlLabel
                value={'LEGAL'}
                control={<CustomerRadio />}
                label={
                  <Typography fontSize={13} fontFamily={'HiraginoSans-W4'}>
                    法人名義
                  </Typography>
                }
              />
            </RadioGroup>
          </FormControl>
          <Stack flexDirection={'column'} rowGap={1.75} sx={{ display: accountNameType === 'LEGAL' ? 'flex' : 'none' }}>
            <Box paddingX={1}>
              <Typography fontSize={14} color={'#323140'} fontFamily={'HiraginoSans-W3'}>
                半角数字13桁の法人番号を入力してください
              </Typography>
            </Box>
            <FormControl variant="filled" fullWidth sx={{ paddingBottom: !!error ? 0 : 2.5 }}>
              <OutlinedInput
                value={businessCode}
                onChange={handleChangeBusinessCode}
                size="small"
                className="input-small"
                sx={styleInput}
              />
              <FormHelperText id="component-error-text" sx={{ color: '#da2647', fontFamily: 'HiraginoSans-W3' }}>
                {error}
              </FormHelperText>
            </FormControl>
          </Stack>
        </Stack>
        <NextButton disabled={isDisable} hanleClick={hanldeNextStep} />
      </Stack>
    </Stack>
  )
}

export default MH0004Template
