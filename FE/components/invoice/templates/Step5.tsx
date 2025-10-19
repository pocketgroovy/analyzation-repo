import { useEffect, useState } from 'react'
import { Box, Stack } from '@mui/material'
import { useRouter } from 'next/router'

import { TitlePageMolecule } from '../molecules'
import EnterAccountName from '../organisms/EnterAccountName'
import { CancelNextStep } from '../organisms'

export type TStep5TemplateProps = {
  defaultValue?: any
  handleCancelStep?: () => void
  handleSaveData?: (value?: any) => void
}
const Step5Template = ({ defaultValue, handleCancelStep, handleSaveData }: TStep5TemplateProps) => {
  const router = useRouter()

  const [accountName, setAccountName] = useState<string>(defaultValue?.accountHolderNameKana)
  const [disable, setDisable] = useState(true)

  const handleNextStep = () => {
    router.push('/cast/bank/6')
  }

  // useEffect(() => {
  //   if (accountName) {
  //     setDisable(false)
  //   }
  // }, [])

  useEffect(() => {
    handleSaveData?.(accountName)
  }, [accountName])

  return (
    <Stack direction="column" flexGrow={1} pb={5}>
      <TitlePageMolecule title="振込先の口座名義を入力" />
      <Box flexGrow={1} paddingX={2}>
        <EnterAccountName value={accountName} setValue={setAccountName} setDisable={setDisable} />
      </Box>
      <Box paddingX={2} marginTop={4}>
        <CancelNextStep disable={disable} handleNextStep={handleNextStep} handleCancelStep={handleCancelStep} />
      </Box>
    </Stack>
  )
}

export default Step5Template
