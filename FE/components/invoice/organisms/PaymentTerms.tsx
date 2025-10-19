import { Divider, Stack } from '@mui/material'
import { ItemInfomation, TitleInfomation } from '../molecules'
import { useEffect, useState } from 'react'

export type TPaymentTermsProps = {
  modelName: string
  profileCode: string
  jobToken: string
  subscriberId?: number
  offerId?: number
  isEnterprise?: boolean
  jobType: number
  isAdmin?: boolean
  inProduction?: boolean
}
const PaymentTerms = ({
  modelName,
  profileCode,
  jobToken,
  subscriberId,
  offerId,
  isEnterprise,
  jobType,
  isAdmin = false,
  inProduction = false,
}: TPaymentTermsProps) => {
  const [link, setLink] = useState<string>('')
  useEffect(() => {
    if (typeof window !== 'undefined') {
      setLink((window as any).location.origin)
    }
    // Client-side-only code
  }, [])
  return (
    <Stack flexDirection={'column'} bgcolor={'#fff'} paddingX={2}>
      <TitleInfomation title={'契約条件'} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation title="キャスト名" value={modelName} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation title="プロフィールコード" value={profileCode} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation
        title="クラウドキャスティング利用規約"
        target="_blank"
        link={isEnterprise ? 'https://guide.cloudcasting.jp/terms/' : 'https://guide.cloudcasting.jp/terms/'}
        isEnterprise={isEnterprise}
      />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation
        title="オファー内容"
        target="_blank"
        link={
          isEnterprise || (isAdmin && inProduction)
            ? `${link}/enterprise/message-client`
            : `${link}/cast/${jobType === 1 ? 'offerDetail' : 'job'}/${jobToken}`
        }
        isEnterprise={isEnterprise}
      />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation
        title="メッセージ"
        target="_blank"
        link={
          isEnterprise || (isAdmin && inProduction)
            ? `${link}/enterprise/message-client`
            : `${link}/cast/message/${jobType === 1 ? `offer/${offerId}` : `job/${subscriberId}`}`
        }
        isEnterprise={isEnterprise}
      />
    </Stack>
  )
}

export default PaymentTerms
