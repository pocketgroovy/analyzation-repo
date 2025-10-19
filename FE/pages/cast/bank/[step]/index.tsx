import { GetServerSideProps } from 'next'
import { useRouter } from 'next/router'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { useCookies } from 'react-cookie'

import castInvoiceResourceApi from 'services/castInvoiceResource'
import castTopApi from 'services/cast-top'
import modelResourceApi from 'services/modelResource'
import {
  MH0004Template,
  MH0005Template,
  NotExitsBank,
  Step1Value,
  Step3Template,
  Step4Template,
  Step5Template,
  Step6Template,
  Step7Template,
} from '~/invoice'
import { Step4Value } from '~/invoice/templates/Step4'
import BackLayout from '~/layouts/back-layout'
import CastLayout from '~/layouts/cast-layout/cast-layout'

export enum EStep {
  STEP1 = 1,
  STEP2 = 2,
  STEP3 = 3,
  STEP4 = 4,
  STEP5 = 5,
  STEP6 = 6,
  STEP7 = 7,
}

type TBankStepPageProps = {
  step: EStep
  configAPI: any
  auth: any
  dataCountAdmin: any
}
const stepAvalible = [EStep.STEP1, EStep.STEP2, EStep.STEP3, EStep.STEP4, EStep.STEP5, EStep.STEP6, EStep.STEP7]

const BankStepPage = ({ step, configAPI, auth, dataCountAdmin }: TBankStepPageProps) => {
  const [cookies, setCookie] = useCookies()
  const router = useRouter()
  const [showNotBank, setShowNotBank] = useState<boolean>(false)
  const [showNotBranch, setShowNotBranch] = useState<boolean>(false)

  useEffect(() => {
    if (!router.asPath.includes('/cast/bank')) {
      setCookie('step', undefined)
    }
  }, [router, setCookie])

  const handleBack = () => {
    if (step === EStep.STEP1) {
      router.push('/cast/bank-invoice')
      return
    }
    if (step === EStep.STEP2) {
      router.push(`/cast/bank/${EStep.STEP1}`)
      return
    }
    if (step === EStep.STEP3) {
      router.push(`/cast/bank/${EStep.STEP2}`)
      return
    }
    if (step === EStep.STEP4) {
      router.push(`/cast/bank/${EStep.STEP3}`)
      return
    }
    if (step === EStep.STEP5) {
      router.push(`/cast/bank/${EStep.STEP4}`)
      return
    }
    if (step === EStep.STEP6) {
      router.push(`/cast/bank/${EStep.STEP5}`)
      return
    }
    if (step === EStep.STEP7) {
      router.push(`/cast/bank/${EStep.STEP6}`)
      return
    }
    router.push('/cast/bank-invoice')
  }

  const defaultValue = useMemo(() => {
    const { bankAccountInfo } = cookies
    return bankAccountInfo
  }, [cookies])

  const handleNextStep1 = useCallback(
    (value: Step1Value) => {
      const { bankAccountInfo } = cookies
      const step = { ...bankAccountInfo, ...value }
      setCookie('bankAccountInfo', step, { path: '/' })
      router.push('/cast/bank/2')
    },
    [cookies, router, setCookie]
  )
  const handleSaveDataStep1 = useCallback(
    (value: Step1Value) => {
      const { bankAccountInfo } = cookies
      const step = { ...bankAccountInfo, ...value }
      setCookie('bankAccountInfo', step, { path: '/' })
    },
    [cookies, setCookie]
  )

  const handleSaveDataStep4 = useCallback(
    (value: Step4Value) => {
      const { bankAccountInfo } = cookies
      const step = {
        ...bankAccountInfo,
        ...value,
      }
      setCookie('bankAccountInfo', step, { path: '/' })
    },
    [cookies, setCookie]
  )

  const handleSaveDataStep5 = useCallback(
    (value: any = '') => {
      const { bankAccountInfo } = cookies
      const step = {
        ...bankAccountInfo,
        accountHolderNameKana: value,
      }
      setCookie('bankAccountInfo', step, { path: '/' })
    },
    [cookies, setCookie]
  )

  const handleSaveDataStep6 = useCallback(
    (value: any = '') => {
      const { bankAccountInfo } = cookies
      const step = {
        ...bankAccountInfo,
        accountHolderName: value,
      }
      setCookie('bankAccountInfo', step, { path: '/' })
    },
    [cookies, setCookie]
  )

  const handleSaveDataStep7 = useCallback(
    (value: any = '') => {
      const { bankAccountInfo } = cookies
      const step = {
        ...bankAccountInfo,
        remarks: value,
      }
      setCookie('bankAccountInfo', step, { path: '/' })
    },
    [cookies, setCookie]
  )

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

  const handleClearBank = () => {
    const { bankAccountInfo } = cookies
    const step = {
      ...bankAccountInfo,
      bankCode: null,
      bankName: null,
      branchCode: null,
      branchName: null,
    }
    setShowNotBank(false)
    setCookie('bankAccountInfo', step, { path: '/' })
    router.push('/cast/bank/2')
  }

  const handleClearBranch = () => {
    const { bankAccountInfo } = cookies
    const step = {
      ...bankAccountInfo,
      branchCode: null,
      branchName: null,
    }
    setShowNotBranch(false)
    setCookie('bankAccountInfo', step, { path: '/' })
    router.push('/cast/bank/3')
  }

  const handleNextStep3 = useCallback(
    (value: any = {}) => {
      const { bankAccountInfo } = cookies
      const step = {
        ...bankAccountInfo,
        branchCode: value.branchCode,
        branchName: value.branchName,
      }
      setTimeout(() => {
        setCookie('bankAccountInfo', step, { path: '/' })
      }, 250)
      router.push('/cast/bank/4')
    },
    [cookies, router, setCookie]
  )

  const handleNextStep7 = useCallback(async () => {
    try {
      const { bankAccountInfo } = cookies

      const params = {
        data: bankAccountInfo,
        config: configAPI,
      }

      await castInvoiceResourceApi.postBankAccount(params)

      router.push('/cast/bank-invoice')
    } catch (error: any) {
      const { data } = error?.response || {}
      if (data.errorCode === 'BANK_NOT_EXIST') {
        setShowNotBank(true)
      }
      if (data.errorCode === 'BRANCH_NOT_EXIST') {
        setShowNotBranch(true)
      }
    }
  }, [configAPI, cookies, router])

  const handleCancelStep = useCallback(() => {
    router.push('/cast/bank-invoice')
  }, [router])

  const handleNextStep = useMemo(() => {
    if (step === EStep.STEP1) {
      return handleNextStep1
    }
    if (step === EStep.STEP2) {
      return handleNextStep2
    }
    if (step === EStep.STEP3) {
      return handleNextStep3
    }
    return undefined
  }, [handleNextStep1, handleNextStep2, handleNextStep3, step])

  const stepContent = useMemo(() => {
    if (step === EStep.STEP1) {
      return (
        <MH0004Template
          handleSaveStep={handleNextStep}
          defaultValue={defaultValue}
          handleSaveData={handleSaveDataStep1}
        />
      )
    }
    if (step === EStep.STEP2) {
      return <MH0005Template defaultValue={defaultValue} handleNextStep={handleNextStep} configAPI={configAPI} />
    }
    if (step === EStep.STEP3) {
      return (
        <Step3Template
          defaultValue={defaultValue}
          handleNextStep={handleNextStep}
          handleCancelStep={handleCancelStep}
          configAPI={configAPI}
        />
      )
    }
    if (step === EStep.STEP4) {
      return (
        <Step4Template
          defaultValue={defaultValue}
          handleSaveData={handleSaveDataStep4}
          handleCancelStep={handleCancelStep}
        />
      )
    }
    if (step === EStep.STEP5) {
      return (
        <Step5Template
          defaultValue={defaultValue}
          handleSaveData={handleSaveDataStep5}
          handleCancelStep={handleCancelStep}
        />
      )
    }
    if (step === EStep.STEP6) {
      return (
        <Step6Template
          defaultValue={defaultValue}
          handleSaveData={handleSaveDataStep6}
          handleCancelStep={handleCancelStep}
        />
      )
    }
    if (step === EStep.STEP7) {
      return (
        <Step7Template
          defaultValue={defaultValue}
          handleSaveData={handleSaveDataStep7}
          handleCancelStep={handleCancelStep}
          handleNextStep={handleNextStep7}
        />
      )
    }
    return null
  }, [
    configAPI,
    defaultValue,
    handleCancelStep,
    handleNextStep,
    handleSaveDataStep1,
    handleSaveDataStep4,
    handleSaveDataStep5,
    handleSaveDataStep6,
    handleSaveDataStep7,
    step,
  ])

  return (
    <CastLayout 
      auth={auth || {}} 
      isTopReduce={true} 
      displayFooter={false} 
      isDisplayPaymentRecord={dataCountAdmin?.result}
    >
      <BackLayout title="振込口座・課税事業者登録番号の設定" handleBack={handleBack}>
        {stepContent}
      </BackLayout>
      <NotExitsBank
        open={showNotBank}
        content="該当する金融機関はありません"
        content2="別のキーワードで再度検索してください。"
        submitTitle="銀行を再度に選択する"
        handleClose={() => {
          setShowNotBank(false)
        }}
        handleSumit={handleClearBank}
      />
      <NotExitsBank
        open={showNotBranch}
        content="該当する金融機関の支店はありません"
        content2="別のキーワードで再度検索してください。"
        handleClose={() => {
          setShowNotBranch(false)
        }}
        submitTitle="支店を再度に選択する"
        handleSumit={handleClearBranch}
      />
    </CastLayout>
  )
}

export const getServerSideProps: GetServerSideProps = async (context) => {
  try {
    const { query } = context
    const step = Number(query.step?.toString())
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

    if (!stepAvalible.includes(step)) {
      throw new Error('not avalible')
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

export default BankStepPage
