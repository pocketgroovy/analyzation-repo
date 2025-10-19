import { GetServerSideProps, NextPage } from 'next'
import { useEffect, useState, useCallback } from 'react'
import adminResource from 'services/adminResource'
import clientResource from 'services/clientResource'
import allianceRecource from 'services/allianceResource'
import ClientLoginForm from './clientLoginForm'
import AllianceLoginForm from './allianceLoginForm'
import LoginLayout from '~/client/common/LoginLayout'
import MihaModal from './mihaModal'
import MihaTravelModal from './mihaTravelModal'

const LoginForm: NextPage = ({ subdomain, isLogin, isAllianceLogin, alliance, castCount }: any) => {
  const [modalShowStatus, setModalShowStatus] = useState(true)
  const [modalTravelShowStatus, setModalTravelShowStatus] = useState(true)
  const [client, setClient] = useState(null)
  const [csrfToken, setCsrfToken] = useState('')

  const getData = async () => {
    let csrfTokenObj = await clientResource.getCsrfToken()
    setCsrfToken(csrfTokenObj?.data ?? '')
    if (isLogin || isAllianceLogin) {
      let clientInfo = await clientResource.getClientInfo(null, null)
      setClient(clientInfo?.data ?? null)
    }
  }

  useEffect(() => {
    getData()
  }, [])

  const handleCloseModal = useCallback((e: any) => {
    e.preventDefault()
    setModalShowStatus(false)
    window.location.href = '/'
  }, [])

  const handleConfirm = useCallback(() => {
    setModalShowStatus(false)
    localStorage.setItem('alliance_miha_terms', 'true')
  }, [])

  const handleCloseTravelModal = useCallback((e: any) => {
    e.preventDefault()
    setModalTravelShowStatus(false)
    window.location.href = '/'
  }, [])

  const handleConfirmTravelModal = useCallback(() => {
    setModalTravelShowStatus(false)
    localStorage.setItem('alliance_miha-travel_terms', 'true')
  }, [])

  const getSubDomain = (domain: string) => {
    const subDomain = domain?.split('.')
    return subDomain[0]
  }

  useEffect(() => {
    if (localStorage.getItem('alliance_miha_terms') == 'true') {
      setModalShowStatus(false)
    }
    if (localStorage.getItem('alliance_miha-travel_terms') == 'true') {
      setModalTravelShowStatus(false)
    }
  }, [])

  return (
    <>
      {modalShowStatus && getSubDomain(subdomain) == 'miha' && (
        <MihaModal show={modalShowStatus} handleCloseModal={handleCloseModal} handleConfirm={handleConfirm} />
      )}
      {modalTravelShowStatus && getSubDomain(subdomain) == 'miha-travel' && (
        <MihaTravelModal
          show={modalTravelShowStatus}
          handleCloseModal={handleCloseTravelModal}
          handleConfirm={handleConfirmTravelModal}
        />
      )}
      <LoginLayout
        title={
          !alliance
            ? 'クライアントログイン｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING'
            : 'アライアンスクライアントログイン｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING'
        }
        description={
          'モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING キャスティング依頼をご検討の企業様ログインはこちらから。14,500人超のキャストへ仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。'
        }
        islogin={isLogin}
        castCount={castCount}
        client={client}
        alliance={alliance}
        isLoginForm={true}
        isAllianceLogin={isAllianceLogin}
      >
        {alliance && (
          <>
            <AllianceLoginForm
              subdomain={getSubDomain(subdomain)}
              alliance={alliance}
              csrf={csrfToken}
            ></AllianceLoginForm>
          </>
        )}
        {!alliance && (
          <ClientLoginForm isLogin={isLogin} csrf={csrfToken}></ClientLoginForm>
        )}
      </LoginLayout>
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ req }) => {
  const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = req.cookies['SESSION'] ?? ''
  const subdomain = req.headers['host'] ?? ''
  const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
  let isLoginObj = await clientResource.isLogin(authCookie, subdomain)
  let isLoginAllianceObj = await allianceRecource.isAllianceLogin(authCookie, subdomain)
  let isLogin = isLoginObj?.data ?? false
  let isAllianceLogin = isLoginAllianceObj?.data ?? false
  let alliance = await allianceRecource.getAlliance(authCookie, subdomain)
  let allianceInfo = alliance?.data ?? null
  let castCountObj = await adminResource.getCastCount(xsrfToken)
  let castCount = castCountObj.data ?? 0

  return {
    props: {
      isLogin,
      isAllianceLogin,
      subdomain,
      alliance: typeof allianceInfo === 'object' ? allianceInfo : null,
      castCount,
    },
  }
}

export default LoginForm
