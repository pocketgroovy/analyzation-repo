import { Divider, Grid, Link, Stack, Typography } from '@mui/material'
import { ItemInfomation, TitleInfomation } from '../molecules'
import moment from 'moment'

export type TOfferInformationProps = {
  jobToken: string
  jobName: string
  clientName: string
  clientUrl: string
  transactionDatetime: string
  operationEndDatetime: string
  isEnterprise?: boolean
}
const OfferInformation = ({
  jobName,
  jobToken,
  clientName,
  clientUrl,
  transactionDatetime,
  operationEndDatetime,
  isEnterprise,
}: TOfferInformationProps) => {
  return (
    <Stack flexDirection={'column'} bgcolor={'#fff'} paddingX={2}>
      <TitleInfomation title={'オファー情報'} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation title="オファー名" value={jobName} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation title="オファーID" value={jobToken} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation title="クライアント名" value={clientName} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation title="クライアントURL" link={clientUrl} target="_blank" isEnterprise={isEnterprise} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation title="個別契約成立日" value={moment(new Date(transactionDatetime)).format('yyyy年MM月D日')} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation
        title="出演日（撮影・投稿・納品などの完了日）"
        value={moment(new Date(operationEndDatetime)).format('yyyy年MM月D日')}
      />
    </Stack>
  )
}

export default OfferInformation
