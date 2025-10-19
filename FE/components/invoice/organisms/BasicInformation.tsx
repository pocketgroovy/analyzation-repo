import { Box, Divider, Grid, Stack, Typography } from '@mui/material'
import { ItemInfomation, TitleInfomation } from '../molecules'
import Link from 'next/link'
import { EAccountNameType } from '../types'
import { Fragment, useEffect, useMemo, useState } from 'react'
import moment from 'moment'

export type TBasicInformationProps = {
  paymentDueDate: string
  accountHolderName: string
  accountHolderNameKana: string
  hasTaxCode: boolean
  isEnterprise?: boolean
}

const BasicInformation = ({
  paymentDueDate,
  accountHolderName,
  accountHolderNameKana,
  hasTaxCode,
  isEnterprise,
}: TBasicInformationProps) => {
  const [link, setLink] = useState<string>('')
  useEffect(() => {
    if (typeof window !== 'undefined') {
      setLink((window as any).location.origin)
    }
    // Client-side-only code
  }, [])
  const classificationAccountName = useMemo(() => {
    return hasTaxCode ? '適格請求書発行事業者（登録番号あり）' : '免税事業者（登録番号なし）'
  }, [hasTaxCode])

  const noteLink = useMemo(() => {
    if (isEnterprise) {
      // return (
      //   <Link href={`${link}/enterprise/statement-payment`} passHref>
      //     <Typography variant="caption" color={'#1faede'} style={{ cursor: 'pointer' }}>
      //       {link}/enterprise/statement-payment
      //     </Typography>
      //   </Link>
      // )
      return null
    }
    return (
      <Link href={`${link}/cast/history`} passHref>
        <a target="_blank" rel="noopener noreferrer">
          <Typography variant="caption" color={'#f9a826'} style={{ cursor: 'pointer' }}>
            {link}/cast/history
          </Typography>
        </a>
      </Link>
    )
  }, [isEnterprise, link])

  return (
    <Stack flexDirection={'column'} bgcolor={'#fff'} paddingX={2}>
      <TitleInfomation title={'基本情報'} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation
        title="お支払い予定日"
        value={moment(new Date(paymentDueDate)).add(1, 'M').format('yyyy年MM月末日')}
      />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation title="振込先口座名義" value={accountHolderName} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation title="振込先口座名義（カナ）" value={accountHolderNameKana} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <ItemInfomation title="振込先口座名義の区分" value={classificationAccountName} />
      <Divider sx={{ borderColor: '#e5e8ec' }} />
      <Stack paddingX={1} paddingY={2.5} rowGap={2.5}>
        <Stack flexDirection={'column'} rowGap={1}>
          <Typography fontSize={12} fontWeight={600} color={'#333333'}>
            ※源泉徴収について
          </Typography>
          <Typography fontSize={12} color={'#333333'}>
            個人の方は、報酬金額から税法に基づき所得税を源泉徴収した金額をお支払いいたします。
          </Typography>
        </Stack>
        <Stack flexDirection={'column'} rowGap={1}>
          <Typography fontSize={12} fontWeight={600} color={'#333333'}>
            ※支払明細書について
          </Typography>
          <Box>
            <Typography fontSize={12}>
              お支払い後、3営業日以内に適格様式の支払明細書を掲載いたしますので、ご確認ください。
            </Typography>
            {!isEnterprise && (
              <Typography fontSize={12} variant="body1" maxWidth={480} color={'#48485a'}>
                [支払明細書]
                {noteLink}
              </Typography>
            )}

            <Typography fontSize={12} variant="body1" width={280} color={'#48485a'}>
              （支払明細書には源泉徴収税額も掲載しています）
            </Typography>
          </Box>
        </Stack>
      </Stack>
    </Stack>
  )
}

export default BasicInformation
