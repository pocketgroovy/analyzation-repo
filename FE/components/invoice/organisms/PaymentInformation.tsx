import { Divider, Stack } from '@mui/material'
import { ItemInfomation, TitleInfomation } from '../molecules'

export type TPaymentInformationProps = {
  index?: number
  remuneration: number
  serviceFee: number
  balance: number
  hasTaxCode: boolean
  increaseType: number
}

const PaymentInformation = ({ index, remuneration, serviceFee, balance, hasTaxCode, increaseType }: TPaymentInformationProps) => {
  return (
    <Stack flexDirection={'column'} bgcolor={'#fff'} paddingX={2}>
      <TitleInfomation title={`お支払い情報 ${!!index ? `(${index + 1})` : ''}`} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation
        title="報酬"
        value={`${new Intl.NumberFormat('ja-JP').format(Math.floor(remuneration))}円 ${hasTaxCode ? '(税込)' : ''} `}
      />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation
        title="CCサービス利用料"
        value={`${new Intl.NumberFormat('ja-JP').format(Math.floor(serviceFee))}円 ${(!hasTaxCode && increaseType == 2) ? '' : '(税込)'} `}
      />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation
        title="差引お支払い金額"
        value={`${new Intl.NumberFormat('ja-JP').format(Math.floor(balance))}円`}
      />
    </Stack>
  )
}

export default PaymentInformation
