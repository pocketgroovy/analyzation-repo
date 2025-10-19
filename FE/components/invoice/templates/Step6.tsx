import { Box, Stack } from '@mui/material'
import { useEffect, useState } from 'react'
import { useRouter } from 'next/router'

import { TitlePageMolecule } from '../molecules'
import { CancelNextStep, EnterKanjiName } from '../organisms'

export type TStep6TemplateProps = {
  defaultValue?: any
  handleCancelStep?: () => void
  handleSaveData?: (value?: any) => void
}

const Step6Template = ({ defaultValue, handleCancelStep, handleSaveData }: TStep6TemplateProps) => {
  const router = useRouter()

  const [nameKanji, setNameKanji] = useState<string>(defaultValue?.accountHolderName || '')
  const [disable, setDisable] = useState(true)

  const handleNextStep = () => {
    router.push('/cast/bank/7')
  }

  useEffect(() => {
    handleSaveData?.(nameKanji)
  }, [nameKanji])

  return (
    <Stack direction="column" flexGrow={1} pb={5}>
      <TitlePageMolecule title="振込先の口座名義を入力" />
      <Box flexGrow={1} paddingX={2}>
        <EnterKanjiName value={nameKanji} setValue={setNameKanji} setDisable={setDisable} />
      </Box>
      <Box paddingX={2}>
        <CancelNextStep disable={disable} handleNextStep={handleNextStep} handleCancelStep={handleCancelStep} />
      </Box>
    </Stack>
  )
}

export default Step6Template
