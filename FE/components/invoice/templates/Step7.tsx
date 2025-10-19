import { Box, Stack } from '@mui/material'
import { TitlePageMolecule } from '../molecules'
import { CancelNextStep, EnterNote } from '../organisms'
import { useEffect, useState } from 'react'

export type TStep7TemplateProps = {
  defaultValue?: any,
  handleCancelStep?: () => void,
  handleNextStep?: () => void,
  handleSaveData?: (value?: any) => void
}

const Step7Template = ({ defaultValue, handleSaveData, handleCancelStep, handleNextStep }: TStep7TemplateProps) => {
  const [note, setNote] = useState<string>(defaultValue?.remarks || '')
  const [disable, setDisable] = useState(true)

  useEffect(() => {
    handleSaveData?.(note)
  }, [note])

  return (
    <Stack direction="column" flexGrow={1} pb={5}>
      <TitlePageMolecule title="【備考】" />
      <Box flexGrow={1} paddingX={2} mb={2}>
        <EnterNote value={note} setValue={setNote} setDisable={setDisable} />
      </Box>
      <Box paddingX={2}>
        <CancelNextStep disable={disable} lastStep={true} handleNextStep={handleNextStep} handleCancelStep={handleCancelStep} />
      </Box>
    </Stack>
  )
}

export default Step7Template
