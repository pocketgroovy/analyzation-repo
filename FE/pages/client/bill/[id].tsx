import { Fragment } from 'react'
import BillTemplate from '../../../components/invoice/templates/BillPrint'
import { GetServerSideProps } from 'next'
import clientResource from '../../../services/clientResource'
import Head from 'next/head'
import { serialize } from 'cookie'
import allianceRecource from 'services/allianceResource'

const BillContent = ({ settlement }: any) => {
  return (
    <Fragment>
      <Head>
        <title>利用明細</title>
      </Head>
      <BillTemplate isDetail={false} billValue={settlement} />
    </Fragment>
  )
}
export const getServerSideProps: GetServerSideProps = async (context) => {
  const xsrfToken = context.req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = context.req.cookies['SESSION'] ?? ''
  const subdomain = context.req.headers['host'] ?? ''
  const authCookie = `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`
  const id = context.query.id
  const settlementData = await clientResource.getSettlementData(id, {
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })
  let auth = settlementData?.data
  let isLoginObj = await clientResource.isLogin(authCookie, subdomain)
  let isLoginAllianceObj = await allianceRecource.isAllianceLogin(authCookie, subdomain)
  let isLogin = isLoginObj?.data ?? false
  let isAllianceLogin = isLoginAllianceObj?.data ?? false
  
  if (!isLogin && !isAllianceLogin) {
    const reqUrl = context?.req?.url ?? '/client/top'
    const cookieStrings = serialize('redirect-url', reqUrl, {
      path: '/',
      httpOnly: false,
      expires: new Date(Date.now() + 300000),
    })
    context.res.setHeader('Set-Cookie', cookieStrings)
    return {
      redirect: {
        permanent: false,
        destination: '/client/login-form',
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
