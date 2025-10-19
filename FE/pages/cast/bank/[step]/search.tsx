import BackLayout from '~/layouts/back-layout'
import CastLayout from '~/layouts/cast-layout/cast-layout'
import { Step2SearchTemplate } from '~/invoice'
import { useCallback, useMemo } from 'react'
import { GetServerSideProps } from 'next'
import { EStep } from '.'
import { useRouter } from 'next/router'
import castTopApi from 'services/cast-top'
import modelResourceApi from 'services/modelResource'
import { useCookies } from 'react-cookie'

type TBankStepSearchPageProps = {
  step: EStep
  configAPI: any
  auth: any
  dataCountAdmin: any
}

const SearchBankInvoice = ({ step, configAPI, auth, dataCountAdmin }: TBankStepSearchPageProps) => {
  const router = useRouter()
  const [cookies, setCookie] = useCookies()

  const handleBack = () => {
    if (step === EStep.STEP2) {
      router.push(`/cast/bank/${EStep.STEP2}`)
    }
  }

  const handleCancelStep = useCallback(() => {
    router.push('/cast/bank-invoice')
  }, [router])

  const handleNextStep2 = useCallback(
    (value: any = {}) => {
      const { bankAccountInfo } = cookies
      if (value.code !== bankAccountInfo.bankCode) {
        const step = {
          ...bankAccountInfo,
          bankCode: value.code,
          bankName: value.name,
          branchCode: null,
          branchName: null,
        }
        setTimeout(() => {
          setCookie('bankAccountInfo', step, { path: '/' })
        }, 250)
      }
      router.push('/cast/bank/3')
    },
    [cookies, router, setCookie]
  )

  const handleNextStep = useMemo(() => {
    if (step === EStep.STEP2) {
      return handleNextStep2
    }
    return undefined
  }, [handleNextStep2, step])

  const stepContent = useMemo(() => {
    if (step === EStep.STEP2) {
      return (
        <Step2SearchTemplate
          handleNextStep={handleNextStep}
          handleCancelStep={handleCancelStep}
          configAPI={configAPI}
        />
      )
    }
    return null
  }, [configAPI, handleCancelStep, handleNextStep, step])

  return (
    <CastLayout 
      auth={auth} 
      isTopReduce={true} 
      displayFooter={false} 
      isDisplayPaymentRecord={dataCountAdmin?.result}
    >
      <BackLayout title="振込口座・課税事業者登録番号の設定" handleBack={handleBack}>
        {stepContent}
      </BackLayout>
    </CastLayout>
  )
}

export const getServerSideProps: GetServerSideProps = async (context) => {
  try {
    const { query } = context
    const step = Number(query.step?.toString())

    if (![EStep.STEP2, EStep.STEP3].includes(step)) {
      throw new Error('not avalible')
    }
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
        step, 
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

export default SearchBankInvoice
