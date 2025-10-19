import { Box, Divider, Stack } from '@mui/material'
import { useEffect, useMemo, useState } from 'react'

import { TitlePageMolecule } from '../molecules'
import { CancelNextStep, EAccountType, EnterAccountNumber, SelectAccountType } from '../organisms'
import { useRouter } from 'next/router'

export type Step4Value = {
  accountType?: string
  accountNumber?: string
}

export type TStep4TemplateProps = {
  defaultValue?: any
  handleCancelStep?: () => void
  handleSaveData?: (value?: any) => void
}

const regex = /^\d{1,7}$/

const Step4Template = ({ defaultValue, handleSaveData, handleCancelStep }: TStep4TemplateProps) => {
  const router = useRouter()

  const [accountType, setAccountType] = useState<EAccountType>(defaultValue?.accountType || EAccountType.COMMON)
  const [accountNumber, setAccountNumber] = useState<string>(defaultValue?.accountNumber || '')

  const disableNext = useMemo(() => !accountType || !regex.test(accountNumber), [accountNumber, accountType])

  const handleNextStep = () => {
    router.push('/cast/bank/5')
  }

  useEffect(() => {
    handleSaveData?.({ accountType, accountNumber })
  }, [accountType, accountNumber])

  return (
    <Stack direction="column" flexGrow={1} pb={5}>
      <TitlePageMolecule title="振込先の口座番号を入力" />
      <Box paddingX={2} paddingBottom={2.5}>
        <SelectAccountType selectType={accountType} handleChangeType={setAccountType} />
      </Box>
      <Divider sx={{ borderColor: '#f0f0f6' }} />
      <Box flexGrow={1} paddingX={2} paddingY={2.5}>
        <EnterAccountNumber value={accountNumber} setValue={setAccountNumber} />
      </Box>
      <Box paddingX={2}>
        <CancelNextStep disable={disableNext} handleNextStep={handleNextStep} handleCancelStep={handleCancelStep} />
      </Box>
    </Stack>
  )
}

export default Step4Template
