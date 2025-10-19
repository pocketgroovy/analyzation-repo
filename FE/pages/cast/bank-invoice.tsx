// MH-0002, MH-0003, MH-0024
import React, { useState, useEffect } from 'react'
import { useRouter } from 'next/router'
import { Box, Divider, Grid, IconButton, Stack, Typography } from '@mui/material'
import ArrowForwardIosIcon from '@mui/icons-material/ArrowForwardIos'
import { get, keys, omit } from 'lodash'
import { useCookies } from 'react-cookie'

import Button from '~/common/Button/Button'
import Loading from '~/common/Loading/Loading'
import BackLayout from '~/layouts/back-layout'
import CastLayout from '~/layouts/cast-layout/cast-layout'
import { castInfo, castBankAccount } from 'utils/constants'

import castInvoiceResourceApi from 'services/castInvoiceResource'
import { GetServerSideProps } from 'next'
import castTopApi from 'services/cast-top'
import modelResourceApi from 'services/modelResource'

import { formatAuthToken } from 'utils/formats'

const CastBankAccountRegisterPage = ({ xsrfToken, sessionToken, host, auth, dataCountAdmin }: any) => {
  const router = useRouter()
  const [cookies, setCookie, removeToken] = useCookies()

  const [castBankAccountInfo, setCastBankAccountInfo] = useState<any>(null)
  const [castInfo, setCastInfo] = useState<any>(null)
  const [loading, setLoading] = useState<boolean>(false)

  useEffect(() => {
    const fetchData = async () => {
      try {
        const config = {
          Cookie: formatAuthToken(sessionToken, xsrfToken),
          'X-Xsrf-Token': xsrfToken,
        }

        setLoading(true)
        const bankAccountInfoData = await castInvoiceResourceApi.getBankAccount(config)
        setCastBankAccountInfo(bankAccountInfoData)

        // store bank account data for bank steps
        setCookie('bankAccountInfo', bankAccountInfoData, { path: '/' })

        const castInfoData = await castInvoiceResourceApi.getCastInfo(config)
        setCastInfo(castInfoData)

        setLoading(false)
      } catch (error) {
        console.error('Error fetching data:', error)
        setLoading(false)
      }
    }

    fetchData()
  }, [])

  const isRegistered = castBankAccountInfo?.accountNumber
  const isRegisteredAccountNameType = castBankAccountInfo?.accountNameType
  const isRegisteredBusinessCode = castBankAccountInfo?.businessCode
  const isRegisteredBankCode = castBankAccountInfo?.bankCode
  const isRegisteredBranchCode = castBankAccountInfo?.branchCode
  const isRegisteredAccountType = castBankAccountInfo?.accountType
  const isRegisteredAccountHolderNameKana = castBankAccountInfo?.accountHolderNameKana
  const isRegisteredAccountHolderName = castBankAccountInfo?.accountHolderName
  

  const isEnterpriseAccount = castBankAccountInfo?.businessCode
  const belongToEnterprise = castInfo?.inProduction
  const haveTaxCode = castBankAccountInfo?.taxCode

  let castBankAccountDisplayData: any = { ...castBankAccount }
  if (!isEnterpriseAccount) {
    castBankAccountDisplayData = omit(castBankAccountDisplayData, 'businessCode')
  }
  if (!castBankAccountInfo?.bankName) {
    castBankAccountDisplayData = omit(castBankAccountDisplayData, 'bankName')
  }
  if (!castBankAccountInfo?.branchName) {
    castBankAccountDisplayData = omit(castBankAccountDisplayData, 'branchCode')
  }
  if (belongToEnterprise) {
    castBankAccountDisplayData = omit(castBankAccountDisplayData, 'remarks')
  }

  const pageTitle = belongToEnterprise ? '振込口座・課税事業者登録番号の確認' : '振込口座・課税事業者登録番号の設定'
  const { firstName, lastName, lastNameKana, firstNameKana, zipcode, prefectureName, address } = castInfo || {}

  const displayCastBankAccountInfo = (castBankAccountInfo: any, key: string) => {
    if (key === 'accountType') {
      return castBankAccountInfo?.accountType === 'NORMAL' ? '普通' : '当座'
    } else if (key === 'bankName') {
      const bankName = castBankAccountInfo?.bankName

      return bankName.includes('銀行') ? bankName : `${bankName}銀行`
    } else if (key === 'branchName') {
      const bankName = castBankAccountInfo?.branchName

      return bankName.includes('支店') ? bankName : `${bankName}支店`
    } else if (key === 'accountNameType') {
      return castBankAccountInfo?.accountNameType === 'PERSONAL' ? '個人名義' : '法人名義'
    } else {
      return get(castBankAccountInfo, key, '')
    }
  }

  return (
    <>
      {loading && <Loading />}
      <CastLayout auth={auth} isTopReduce={true} displayFooter={false} isDisplayPaymentRecord={dataCountAdmin?.result}>
        <BackLayout
          title={pageTitle}
          handleBack={() => {
            router.push('/cast/setting')
          }}
        >
          {!belongToEnterprise && (
            <Stack
              bgcolor={'#ffffff'}
              paddingX={2}
              paddingBottom={5}
              flexDirection={'column'}
              alignItems={'center'}
              marginBottom={5}
              width={'100%'}
            >
              <Box paddingX={1} paddingY={2.5} textAlign={'left'} sx={{ width: '100%' }} display={'flex'}>
                <Typography
                  variant="h2"
                  fontSize={16}
                  color={'#323140'}
                  fontWeight={700}
                  display={'inline'}
                  lineHeight={'24px'}
                >
                  本名（ご本人確認）
                </Typography>
                <Typography
                  display={'inline'}
                  fontSize={10}
                  color={'#a8a8a8'}
                  fontWeight={300}
                  fontFamily={'HiraginoSans-W3 !important'}
                  lineHeight={'10px'}
                  padding={'6px'}
                  marginLeft={'8px'}
                  border={'solid 1px #a8a8a8'}
                  borderRadius={'2px'}
                >
                  非公開
                </Typography>
              </Box>
              <Divider sx={{ borderColor: '#f0f0f6', width: '100%' }} />
              <Stack marginTop={4} flexDirection={'column'} alignItems={'center'} width={'100%'}>
                <Stack width={'50%'} flexDirection={'row'} bgcolor={'#ffffff'} paddingX={2} sx={{ width: '100%' }}>
                  <Box paddingY={1} textAlign={'left'} sx={{ width: '100%' }}>
                    <Typography variant="h2" fontSize={13} color={'#48485a'} fontWeight={700}>
                      本名（漢字）
                    </Typography>
                  </Box>
                  <Box paddingX={1} paddingY={1} textAlign={'left'} sx={{ width: '100%' }}>
                    <Typography variant="h2" fontSize={13} color={'#323140'} fontWeight={500}>
                      {`${lastName || ''} ${firstName || ''}`}
                    </Typography>
                  </Box>
                </Stack>
                <Stack width={'50%'} flexDirection={'row'} bgcolor={'#ffffff'} paddingX={2} sx={{ width: '100%' }}>
                  <Box paddingY={1} textAlign={'left'} sx={{ width: '100%' }}>
                    <Typography variant="h2" fontSize={13} color={'#48485a'} fontWeight={700}>
                      本名（カナ）
                    </Typography>
                  </Box>
                  <Box paddingX={1} paddingY={1} textAlign={'left'} sx={{ width: '100%' }}>
                    <Typography variant="h2" fontSize={13} color={'#323140'} fontWeight={500}>
                      {`${lastNameKana || ''} ${firstNameKana || ''}`}
                    </Typography>
                  </Box>
                </Stack>
                <Stack
                  marginBottom={5}
                  width={'50%'}
                  flexDirection={'row'}
                  bgcolor={'#ffffff'}
                  paddingX={2}
                  sx={{ width: '100%' }}
                >
                  <Box paddingY={1} textAlign={'left'} sx={{ width: '100%' }}>
                    <Typography variant="h2" fontSize={13} color={'#48485a'} fontWeight={700}>
                      現住所
                    </Typography>
                  </Box>
                  <Box paddingX={1} paddingY={1} textAlign={'left'} sx={{ width: '100%' }}>
                    <Typography variant="h2" fontSize={13} color={'#323140'} fontWeight={500}>
                      {`〒 ${zipcode || ''}`}
                    </Typography>
                    {(prefectureName || address) && (
                      <Typography variant="h2" fontSize={13} color={'#323140'} fontWeight={500}>
                        {`${prefectureName || ''} ${address || ''}`}
                      </Typography>
                    )}
                  </Box>
                </Stack>
                <Button
                  onClick={() => {
                    router.push('/cast/profile/info')
                  }}
                >
                  <Typography variant="h2" fontSize={16} fontWeight={500} color={'#ffffff'}>
                    ご本人確認の再設定
                  </Typography>
                </Button>
              </Stack>
            </Stack>
          )}
          <Stack
            bgcolor={'#ffffff'}
            paddingX={2}
            flexDirection={'column'}
            paddingBottom={5}
            alignItems={'center'}
            marginBottom={5}
            width={'100%'}
          >
            <Box paddingX={1} paddingY={2.5} textAlign={'left'} sx={{ width: '100%' }} display={'flex'}>
              <Typography
                variant="h2"
                fontSize={16}
                color={'#323140'}
                fontWeight={700}
                display={'inline'}
                lineHeight={'24px'}
              >
                振込先口座
              </Typography>
              <Typography
                display={'inline'}
                fontSize={10}
                color={'#a8a8a8'}
                fontWeight={300}
                fontFamily={'HiraginoSans-W3 !important'}
                lineHeight={'10px'}
                padding={'6px'}
                marginLeft={'8px'}
                border={'solid 1px #a8a8a8'}
                borderRadius={'2px'}
              >
                非公開
              </Typography>
            </Box>
            <Divider sx={{ borderColor: '#f0f0f6', width: '100%' }} />
            {!belongToEnterprise && !isRegistered && (
              <Stack paddingX={2} marginTop={4} flexDirection={'column'} width={'100%'}>
                <Typography variant="caption" sx={{ fontSize: 14, color: '#48485a', fontWeight: 500 }}>
                  振込先口座が登録されていません。
                </Typography>
                <Typography variant="caption" sx={{ fontSize: 14, color: '#48485a', fontWeight: 500 }}>
                  オファーを受けるには振込先口座が必要です。
                </Typography>
                <Typography variant="caption" sx={{ fontSize: 14, color: '#48485a', fontWeight: 500 }}>
                  口座の登録をお願いします。
                </Typography>
              </Stack>
            )}
            {belongToEnterprise && !isRegistered && (
              <Stack paddingX={2} marginTop={4} flexDirection={'column'} width={'100%'}>
                <Typography variant="caption" sx={{ fontSize: 14, color: '#48485a', fontWeight: 500 }}>
                  登録されていません
                </Typography>
              </Stack>
            )}
            {isRegistered && (
              <Stack marginTop={4} sx={{ width: '100%' }}>
                {keys(castBankAccountDisplayData).map((key, index) => {
                  const label = castBankAccountDisplayData[key]

                  return (
                    <Stack
                      key={index}
                      width={'50%'}
                      flexDirection={'row'}
                      bgcolor={'#ffffff'}
                      paddingX={1}
                      sx={{ width: '100%' }}
                    >
                      <Box paddingX={1} paddingY={1} textAlign={'left'} sx={{ width: '100%' }}>
                        <Typography variant="h2" fontSize={13} color={'#48485a'} fontWeight={700}>
                          {label}
                        </Typography>
                      </Box>
                      <Box paddingX={1} paddingY={1} textAlign={'left'} sx={{ width: '100%' }}>
                        <Typography
                          variant="h2"
                          fontSize={13}
                          color={'#323140'}
                          fontWeight={500}
                          style={{ whiteSpace: 'pre-line' }}
                        >
                          {displayCastBankAccountInfo(castBankAccountInfo, key)}
                        </Typography>
                      </Box>
                    </Stack>
                  )
                })}
              </Stack>
            )}
            {!belongToEnterprise && (
              <Stack
                marginY={4}
                padding={'6px'}
                flexDirection={'column'}
                width={'100%'}
                border={'1px solid #e98687'}
                borderRadius={'3px'}
                sx={{ background: '#feeeef' }}
              >
                <Typography
                  variant="caption"
                  paddingX={1}
                  paddingTop={1}
                  sx={{ fontSize: 14, color: '#da2647', fontWeight: 500 }}
                >
                  ※振込先銀行の変更には対応まで1ヶ月程度のお時間をいただく場合がございます。予めご了承ください。
                </Typography>
                <br />
                <Typography variant="caption" paddingX={1} sx={{ fontSize: 14, color: '#da2647', fontWeight: 500 }}>
                  ※口座情報の誤りを原因として報酬の振込が失敗した場合、次回振込の際に振込手数料相当額をご負担いただくことになります。
                </Typography>
                <Typography
                  variant="caption"
                  paddingX={1}
                  paddingBottom={1}
                  sx={{ fontSize: 14, color: '#da2647', fontWeight: 500 }}
                >
                  入力内容にお間違いのないよう十分ご注意ください。
                </Typography>
              </Stack>
            )}
            {!belongToEnterprise && (
              <Button
                onClick={() => {
                  router.push('/cast/bank/1')
                }}
              >
                <Typography variant="h2" fontSize={16} color={'#ffffff'} fontWeight={500}>
                  振込先口座の設定
                </Typography>
              </Button>
            )}
          </Stack>
          <Stack
            bgcolor={'#ffffff'}
            paddingX={2}
            flexDirection={'column'}
            paddingBottom={5}
            alignItems={'center'}
            marginBottom={5}
            width={'100%'}
          >
            <Box paddingX={1} paddingY={2.5} textAlign={'left'} sx={{ width: '100%' }} display={'flex'}>
              <Typography variant="h2" fontSize={16} color={'#323140'} fontWeight={700} display={'inline'} lineHeight={'24px'}>
                適格請求書発行事業者登録番号
              </Typography>
              <Typography
                display={'inline'}
                fontSize={10}
                color={'#a8a8a8'}
                fontWeight={300}
                fontFamily={'HiraginoSans-W3 !important'}
                lineHeight={'10px'}
                padding={'6px'}
                marginLeft={'8px'}
                border={'solid 1px #a8a8a8'}
                borderRadius={'2px'}
              >
                非公開
              </Typography>
            </Box>
            <Divider sx={{ borderColor: '#f0f0f6', width: '100%' }} />
            {!belongToEnterprise && !haveTaxCode && (
              <Stack paddingX={2} marginY={4} flexDirection={'column'} width={'100%'}>
                <Typography variant="caption" sx={{ fontSize: 14, color: '#48485a', fontWeight: 500 }}>
                  課税事業者登録番号が登録されていません。
                </Typography>
                <Typography variant="caption" sx={{ fontSize: 14, color: '#48485a', fontWeight: 500 }}>
                  課税事業者登録番号の設定には振込先口座の登録が必要です。口座の登録をお願いします。
                </Typography>
              </Stack>
            )}
            {belongToEnterprise && !haveTaxCode && (
              <Stack paddingX={2} marginY={4} flexDirection={'column'} width={'100%'}>
                <Typography variant="caption" sx={{ fontSize: 14, color: '#48485a', fontWeight: 500 }}>
                  登録されていません
                </Typography>
              </Stack>
            )}
            {haveTaxCode && (
              <Stack
                width={'50%'}
                flexDirection={'row'}
                bgcolor={'#ffffff'}
                marginY={4}
                paddingX={1}
                sx={{ width: '100%' }}
              >
                <Box paddingX={1} paddingY={2.5} textAlign={'left'} sx={{ width: '100%' }}>
                  <Typography variant="h2" fontSize={13} color={'#48485a'} fontWeight={700}>
                    登録番号
                  </Typography>
                </Box>
                <Box paddingX={1} paddingY={2.5} textAlign={'left'} sx={{ width: '100%' }}>
                  <Typography variant="h2" fontSize={13} color={'#323140'} fontWeight={500}>
                    {`T${castBankAccountInfo?.taxCode}`}
                  </Typography>
                </Box>
              </Stack>
            )}
            {!belongToEnterprise && (
              <Button
                disabled={
                      !isRegistered 
                  || !isRegisteredAccountNameType 
                  || !isRegisteredBankCode 
                  || !isRegisteredBranchCode
                  || !isRegisteredAccountType
                  || !isRegisteredAccountHolderName
                  || !isRegisteredAccountHolderNameKana
                  || (isRegisteredAccountNameType && castBankAccountInfo.accountNameType === 'LEGAL' && !isRegisteredBusinessCode)
                }
                onClick={() => {
                  router.push('/cast/invoice')
                }}
              >
                <Typography variant="h2" fontSize={16} color={'#ffffff'} fontWeight={500}>
                  登録番号の設定
                </Typography>
              </Button>
            )}
          </Stack>
          <Stack bgcolor={'#ffffff'} paddingX={2} flexDirection={'row'} flexWrap={'wrap'} marginBottom={5}>
            <Box
              onClick={() => {
                router.push('/cast/top')
              }}
              paddingX={1}
              paddingY={2.5}
              alignItems={'center'}
              textAlign={'left'}
              sx={{
                display: 'flex',
                justifyContent: 'space-between',
                width: '50%',
                border: '1px solid #f7f7fb',
                borderLeft: 'none',
                cursor: 'pointer',
              }}
            >
              <Typography variant="h2" fontSize={16} color={'#323140'} fontWeight={500}>
                トップ
              </Typography>
              <IconButton aria-label="next">
                <ArrowForwardIosIcon sx={{ fontSize: '12px' }} />
              </IconButton>
            </Box>
            <Box
              onClick={() => {
                router.push('/cast/mypage')
              }}
              paddingX={1}
              paddingY={2.5}
              alignItems={'center'}
              textAlign={'left'}
              sx={{
                display: 'flex',
                justifyContent: 'space-between',
                width: '50%',
                border: '1px solid #f7f7fb',
                borderRight: 'none',
                cursor: 'pointer',
              }}
            >
              <Typography variant="h2" fontSize={16} color={'#323140'} fontWeight={500}>
                マイページ
              </Typography>
              <IconButton aria-label="next">
                <ArrowForwardIosIcon sx={{ fontSize: '12px' }} />
              </IconButton>
            </Box>
            <Box
              onClick={() => {
                router.push('/cast/message')
              }}
              paddingX={1}
              paddingY={2.5}
              alignItems={'center'}
              textAlign={'left'}
              sx={{
                display: 'flex',
                justifyContent: 'space-between',
                width: '50%',
                border: '1px solid #f7f7fb',
                borderLeft: 'none',
                cursor: 'pointer',
              }}
            >
              <Typography variant="h2" fontSize={16} color={'#323140'} fontWeight={500}>
                メッセージ
              </Typography>
              <IconButton aria-label="next">
                <ArrowForwardIosIcon sx={{ fontSize: '12px' }} />
              </IconButton>
            </Box>
            <Box
              onClick={() => {
                router.push('/cast/history')
              }}
              paddingX={1}
              paddingY={2.5}
              alignItems={'center'}
              textAlign={'left'}
              sx={{
                display: 'flex',
                justifyContent: 'space-between',
                width: '50%',
                border: '1px solid #f7f7fb',
                borderRight: 'none',
                cursor: 'pointer',
              }}
            >
              <Typography variant="h2" fontSize={16} color={'#323140'} fontWeight={500}>
                出演履歴
              </Typography>
              <IconButton aria-label="next">
                <ArrowForwardIosIcon sx={{ fontSize: '12px' }} />
              </IconButton>
            </Box>
            <Box
              onClick={() => {
                router.push('/cast/notice')
              }}
              paddingX={1}
              paddingY={2.5}
              alignItems={'center'}
              textAlign={'left'}
              sx={{
                display: 'flex',
                justifyContent: 'space-between',
                width: '50%',
                border: '1px solid #f7f7fb',
                borderLeft: 'none',
                cursor: 'pointer',
              }}
            >
              <Typography variant="h2" fontSize={16} color={'#323140'} fontWeight={500}>
                お知らせ一覧
              </Typography>
              <IconButton aria-label="next">
                <ArrowForwardIosIcon sx={{ fontSize: '12px' }} />
              </IconButton>
            </Box>
            <Box
              onClick={() => {
                router.push('/cast/setting')
              }}
              paddingX={1}
              paddingY={2.5}
              alignItems={'center'}
              textAlign={'left'}
              sx={{
                display: 'flex',
                justifyContent: 'space-between',
                width: '50%',
                border: '1px solid #f7f7fb',
                borderRight: 'none',
                cursor: 'pointer',
              }}
            >
              <Typography variant="h2" fontSize={16} color={'#323140'} fontWeight={500}>
                各種設定
              </Typography>
              <IconButton aria-label="next">
                <ArrowForwardIosIcon sx={{ fontSize: '12px' }} />
              </IconButton>
            </Box>
          </Stack>
          <Stack
            textAlign={'center'}
            bgcolor={'#f7f7fb'}
            width={'100%'}
            height={'62px'}
            justifyContent={'center'}
            alignItems={'center'}
          >
            <Typography variant="h2" fontSize={10} color={'#a8a8a8'} fontWeight={500}>
              © BIJIN&Co.
            </Typography>
          </Stack>
        </BackLayout>
      </CastLayout>
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async (context) => {
  const xsrfToken = context.req.cookies['XSRF-TOKEN']
  const sessionToken = context.req.cookies['SESSION']
  const subdomain = context.req.headers['host'] ?? ''
  const authCookie = `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`
  const host = context.req.headers['host'] ?? ''

  const res = await castTopApi.fetchDataPage({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })
  if(!xsrfToken || !sessionToken){
   return {
        redirect: {
          permanent: false,
          destination: '/cast/login-form',
        },
      }
  }
  let auth = res?.data?.auth?.obj
  if (!auth) {
    auth = await modelResourceApi.fetchAuth({
      'X-XSRF-TOKEN': xsrfToken,
      Cookie: authCookie,
      host: subdomain,
      'X-HOST': subdomain,
    })
  }

  const dataCountAdmin = await modelResourceApi.fetchCountAdminPaymentRecord({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })

  if (!auth) {
    return {
      redirect: {
        permanent: false,
        destination: '/cast/login-form',
      },
    }
  }

  return {
    props: {
      xsrfToken,
      sessionToken,
      host,
      auth,
      dataCountAdmin: typeof dataCountAdmin?.data === 'object' ? dataCountAdmin?.data : null,
    },
  }
}

export default CastBankAccountRegisterPage
