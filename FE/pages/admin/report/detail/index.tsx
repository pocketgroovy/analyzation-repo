import { Stack } from '@mui/material'
import { GetServerSideProps } from 'next'
import { Fragment } from 'react'

import castTopApi from 'services/cast-top'
import modelResourceApi from 'services/modelResource'
import { IPaymentDetail, PaymentDetail } from '~/invoice'
import adminResource from '../../../../services/adminResource'
import style from '~/cast/mypage/mypage.module.css'
import Head from 'next/head'

type TPaymentDetailPageProps = { paymentDetail: IPaymentDetail }

const PaymentDetailPage = ({ paymentDetail }: TPaymentDetailPageProps) => {
  return (
    <Fragment>
      <Head>
        <title>
          モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING
        </title>
      </Head>
      <Stack maxWidth={768} marginX={'auto'} paddingY={3}>
        <PaymentDetail paymentDetail={paymentDetail} isAdmin />
      </Stack>
      <style global jsx>{`
        html {
          font-size: 16px;
          background-color: #f7f7fb;
        }
      `}</style>
    </Fragment>
  )
}

export const getServerSideProps: GetServerSideProps = async (context) => {
  try {
    const { jobId, modelId } = context.query
    const xsrfToken = context.req.cookies['XSRF-TOKEN'] ?? ''
    const sessionToken = context.req.cookies['SESSION'] ?? ''
    const subdomain = context.req.headers['host'] ?? ''
    const authCookie = `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`
    const configAPI = {
      'X-XSRF-TOKEN': xsrfToken,
      Cookie: authCookie,
      host: subdomain,
      'X-HOST': subdomain,
    }
    if (!jobId || !modelId) {
      throw new Error('404')
    }
    const paramsPaymentDetail = {
      config: configAPI,
      param: {
        jobId: jobId,
        modelId: modelId,
      },
    }

    const paymentDetail = await adminResource.getPaymentDetail(paramsPaymentDetail)
    let auth = paymentDetail
    console.log(paymentDetail)
    if (!auth) {
      return {
        redirect: {
          permanent: false,
          destination: '/admin/login-form',
        },
      }
    }
    if (!paymentDetail?.isStartCCInvoice) {
      return {
        redirect: {
          permanent: false,
          destination: '/404',
        },
      }
    }
    return {
      props: { paymentDetail },
    }
  } catch (error) {
    return {
      redirect: {
        permanent: false,
        destination: '/404',
      },
    }
  }
}

export default PaymentDetailPage
