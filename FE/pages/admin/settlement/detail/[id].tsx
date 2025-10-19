import { Fragment } from 'react'
import BillTemplate from '../../../../components/invoice/templates/BillPrint'
import { GetServerSideProps } from 'next'
import adminResource from '../../../../services/adminResource'
import Head from 'next/head'

const BillContent = ({ settlement }: any) => {
  return (
    <Fragment>
      <Head>
        <title>
          モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING
        </title>
      </Head>
      <BillTemplate billValue={settlement} />
    </Fragment>
  )
}
export const getServerSideProps: GetServerSideProps = async (context) => {
  const xsrfToken = context.req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = context.req.cookies['SESSION'] ?? ''
  const subdomain = context.req.headers['host'] ?? ''
  const authCookie = `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`
  const id = context.query.id
  const settlementData = await adminResource.getSettlementData(id, {
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })

  let auth = settlementData?.data

  if (!auth) {
    return {
      redirect: {
        permanent: false,
        destination: '/admin/login-form',
      },
    }
  }
  if (!settlementData?.data.isStartCCInvoice) {
    return {
      redirect: {
        permanent: false,
        destination: '/404',
      },
    }
  }
  if (settlementData?.data) {
    return {
      props: {
        settlement: settlementData?.data,
      },
    }
  }
  return {
    redirect: {
      permanent: false,
      destination: '/404',
    },
  }
}

export default BillContent
