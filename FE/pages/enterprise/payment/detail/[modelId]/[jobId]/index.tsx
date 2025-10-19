import { Stack } from '@mui/material'
import { GetServerSideProps } from 'next'
import Head from 'next/head'
import { Fragment } from 'react'
import castInvoiceResourceApi from 'services/castInvoiceResource'
import enterpriseResource from 'services/enterpriseResource'

import { EnterprisePaymentDetail, IPaymentDetail } from '~/invoice'

type TPaymentDetailPageProps = { paymentDetail: IPaymentDetail }

const PaymentDetailPage = ({ paymentDetail }: TPaymentDetailPageProps) => {
  return (
    <Fragment>
      <Head>
        <title>出演明細書｜プロダクション機能</title>
      </Head>
      <div className="main">
        <Stack maxWidth={768} marginX={'auto'} paddingY={3}>
          <EnterprisePaymentDetail paymentDetail={paymentDetail} />
        </Stack>
      </div>
      <style global jsx>{`
        html {
          font-size: 16px;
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
    const paramsPaymentDetail = { config: configAPI, jobId: jobId.toString(), modelId: modelId.toString() }
    const paymentDetail = await enterpriseResource.getPaymentDetail(paramsPaymentDetail)

    if (!paymentDetail) {
      return {
        redirect: {
          permanent: false,
          destination: '/enterprise/login-form',
        },
      }
    }
    if (!paymentDetail?.isStartCCInvoice) {
      throw new Error('404')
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
