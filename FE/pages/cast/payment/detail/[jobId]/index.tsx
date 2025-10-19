import { Stack } from '@mui/material'
import { GetServerSideProps } from 'next'
import { Fragment } from 'react'

import castTopApi from 'services/cast-top'
import castInvoiceResourceApi from 'services/castInvoiceResource'
import modelResourceApi from 'services/modelResource'
import { IPaymentDetail, PaymentDetail } from '~/invoice'
import CastLayout from '~/layouts/cast-layout/cast-layout'
import style from '~/cast/mypage/mypage.module.css'

type TPaymentDetailPageProps = { auth: any; paymentDetail: IPaymentDetail }

const PaymentDetailPage = ({ auth, paymentDetail }: TPaymentDetailPageProps) => {
  return (
    <Fragment>
      <CastLayout auth={auth || {}} isTopReduce={true} displayFooter={false} isDisplayPaymentRecord={true}>
        <Stack maxWidth={768} marginX={'auto'} paddingY={3}>
          <PaymentDetail paymentDetail={paymentDetail} />
        </Stack>
        <div className={style['mypage-footer']}>© BIJIN&Co.</div>
      </CastLayout>
    </Fragment>
  )
}

export const getServerSideProps: GetServerSideProps = async (context) => {
  try {
    const { jobId } = context.query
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

    const res = await castTopApi.fetchDataPage({
      'X-XSRF-TOKEN': xsrfToken,
      Cookie: authCookie,
      host: subdomain,
      'X-HOST': subdomain,
    })

    let auth = res?.data?.auth?.obj
    if (!auth) {
      auth = await modelResourceApi.fetchAuth({
        'X-XSRF-TOKEN': xsrfToken,
        Cookie: authCookie,
        host: subdomain,
        'X-HOST': subdomain,
      })
    }
    if (!jobId) {
      throw new Error('404')
    }
    if (!auth && subdomain !== 'localhost:3000') {
      return {
        redirect: {
          permanent: false,
          destination: '/cast/login-form',
        },
      }
    }
    const paramsPaymentDetail = { config: configAPI, jobId: jobId.toString() }
    const paymentDetail = await castInvoiceResourceApi.getPaymentDetail(paramsPaymentDetail)

    return {
      props: { auth, paymentDetail },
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
