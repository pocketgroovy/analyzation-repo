import { GetServerSideProps } from 'next'
import { useRouter } from 'next/router'
import { Fragment, useMemo, useState } from 'react'
import { useCookies } from 'react-cookie'

import castTopApi from 'services/cast-top'
import castInvoiceResourceApi from 'services/castInvoiceResource'
import modelResourceApi from 'services/modelResource'
import { CastInvoiceTemplate, ComfirmMSTInfo, ErrorAPIMSTInfo, ErrorMSTInfo } from '~/invoice'
import BackLayout from '~/layouts/back-layout'
import CastLayout from '~/layouts/cast-layout/cast-layout'

type TCastInvoicePageProps = { auth: any; configAPI: any; dataCountAdmin: any }

const CastInvoicePage = ({ auth, configAPI, dataCountAdmin }: TCastInvoicePageProps) => {
  const router = useRouter()
  const [cookies] = useCookies()

  const [showComfirmInfo, setShowComfirmInfo] = useState<boolean>(false)
  const [showErrorInfo, setShowErrorInfo] = useState<boolean>(false)
  const [showErrorApi, setShowErrorApi] = useState<boolean>(false)
  const [taxCodeComfirm, setTaxCodeComfirm] = useState<string>()
  const [ownerName, setOwnerName] = useState<string>('')
  const [accountHolderName, setAccountHolderName] = useState<string>('')

  const defaultTaxCode = useMemo(() => {
    const { bankAccountInfo } = cookies
    if (bankAccountInfo?.taxCode) {
      return bankAccountInfo?.taxCode
    }
    if (bankAccountInfo?.accountNameType === 'LEGAL' && bankAccountInfo?.businessCode) {
      return bankAccountInfo?.businessCode
    }
    return undefined
  }, [cookies])

  const handleSubmitTaxCode = async (taxCode: string) => {
    try {
      const res = await castInvoiceResourceApi.getBankAccount(configAPI)
      if (res.accountHolderName) {
        setAccountHolderName(res.accountHolderName)
      }
    } catch (error) {
      setShowErrorApi(true)
    }
    try {
      const rs = await castInvoiceResourceApi.getTaxCode({ configAPI, data: { taxCode } })
      if (rs.ownerName) {
        setOwnerName(rs.ownerName)
        setTaxCodeComfirm(taxCode)
        setShowComfirmInfo(true)
      } else {
        setShowErrorInfo(true)
      }
    } catch (error) {
      setShowErrorApi(true)
    }
  }

  const handleSumitTaxCode = async () => {
    try {
      await castInvoiceResourceApi.postTaxCode({ configAPI, data: { taxCode: taxCodeComfirm } })
      router.push('/cast/bank-invoice')
    } catch (error) {
      setShowErrorApi(true)
    }
  }

  return (
    <Fragment>
      <ComfirmMSTInfo
        accountHolderName={accountHolderName}
        ownerName={ownerName}
        open={showComfirmInfo}
        handleClose={() => setShowComfirmInfo(false)}
        handleSumit={handleSumitTaxCode}
      />
      <ErrorMSTInfo open={showErrorInfo} handleClose={() => setShowErrorInfo(false)} />
      <ErrorAPIMSTInfo open={showErrorApi} handleClose={() => setShowErrorApi(false)} />

      <CastLayout
        auth={auth || {}}
        isTopReduce={true}
        displayFooter={false}
        isDisplayPaymentRecord={dataCountAdmin?.result}
      >
        <BackLayout
          title="インボイス課税事業者登録番号の設定"
          handleBack={() => {
            router.push('/cast/bank-invoice')
          }}
        >
          <CastInvoiceTemplate defaultTaxCode={defaultTaxCode} handleSubmitTaxCode={handleSubmitTaxCode} />
        </BackLayout>
      </CastLayout>
    </Fragment>
  )
}

export const getServerSideProps: GetServerSideProps = async (context) => {
  try {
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
    if (!auth && subdomain !== 'localhost:3000') {
      return {
        redirect: {
          permanent: false,
          destination: '/cast/login-form',
        },
      }
    }

    const dataCountAdmin = await modelResourceApi.fetchCountAdminPaymentRecord({
      'X-XSRF-TOKEN': xsrfToken,
      Cookie: authCookie,
      host: subdomain,
      'X-HOST': subdomain,
    })

    return {
      props: {
        configAPI,
        auth,
        dataCountAdmin: typeof dataCountAdmin?.data === 'object' ? dataCountAdmin?.data : null,
      },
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

export default CastInvoicePage
