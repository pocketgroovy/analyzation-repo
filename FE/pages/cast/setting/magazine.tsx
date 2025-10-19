import React, { useCallback, useEffect, useState } from 'react'
import CastLayout from '../../../components/layouts/cast-layout/cast-layout'
import { GetServerSideProps } from 'next'
import castTopApi from 'services/cast-top'
import modelResourceApi from 'services/modelResource'
import style from './style.module.css'
import castSettingResource from '../../../services/castSettingResource'
import ErrorModal from '../../../components/message-detail/error-modal/error-modal'
import Footer from './footer'
import ContentText from './contentText'
import SelectOption from './selectOption'
import PageHeader from './pageHeader'
import { footerLink } from 'utils/constants'

const MagazinePage = ({ authCookie, auth, dataCountAdmin }: any) => {
  const [selectedOption, setSelectedOption] = useState<number>()
  const [modal, setModal] = useState<any>({ content: '', show: false })

  const handleSave = async (mailMagazine: any) => {
    try {
      const response = await castSettingResource.updateCastSettingMailMagazine(authCookie, mailMagazine)
      if (response?.status == 200) {
        setModal({
          show: true,
          content: 'メールマガジン受信設定を変更しました',
        })
      }
    } catch (error) {
      setModal({
        show: true,
        content: 'メールマガジン受信設定が変更されていません',
      })
    }
  }
  const handleChangeInput = useCallback((type: number) => {
    setSelectedOption(type)
  }, [])

  useEffect(() => {
    const fetchData = async () => {
      const response = await castSettingResource.getCastSettingMailMagazine(authCookie)
      const result = response?.data?.data
      if (result !== undefined) {
        if(result === true) {
          setSelectedOption(1)
        } else {
          setSelectedOption(0)
        }
        
      }
    }
    fetchData()
  }, [authCookie])

  return (
    <CastLayout auth={auth} isTopReduce={true} displayFooter={false} isDisplayPaymentRecord={dataCountAdmin?.result}>
      <PageHeader />
      <div className={style['body']}>
        <SelectOption selectedOption={selectedOption} handleChangeInput={handleChangeInput} handleSave={handleSave} />
        <ContentText />
        <Footer items={footerLink} />
      </div>
      <ErrorModal
        show={modal.show}
        onClose={() => setModal({ ...modal, show: false })}
        title={modal.title}
        content={modal.content}
        displayCloseBtn={true}
      />
    </CastLayout>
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
      authCookie,
      host,
      auth,
      dataCountAdmin: typeof dataCountAdmin?.data === 'object' ? dataCountAdmin?.data : null,
    },
  }
}
export default MagazinePage
