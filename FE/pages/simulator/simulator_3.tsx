import { useDataParent } from 'hooks/useDataParent'
import { GetServerSideProps, NextPage } from 'next'
import Link from 'next/link'
import { useEffect } from 'react'
import adminResource from 'services/adminResource'
import clientResource from 'services/clientResource'
import Layout from '~/client/common/Layout'
import Tile from '~/pre/common/tile'
import HeadStep from '~/simulator/common/HeadStep'
import Notes from '~/simulator/common/Notes'
import OfferAgreementResult from '~/simulator/simulator_3/OfferAgreementResult'
import OfferEventResult from '~/simulator/simulator_3/OfferEventResult'
import OfferSNSResult from '~/simulator/simulator_3/OfferSNSResult'
import style from '~/simulator/top/style.module.css'

const CalculatorStep3: NextPage = ({castCount, isLogin, client }: any) => {
  const [dataParent, handleSubmit] = useDataParent()
  useEffect(() => {
    window.scrollTo({
      top: 0,
    });
  }, [dataParent.childOfStep2])
  
  return (
    <>
      <Layout isShowContact islogin={isLogin} castCount={castCount} client={client}>
        <div
          className={style['container_step1']}
          style={{ marginTop: isLogin ? '62px' : '130px', borderBottom: '1px solid #ddd' }}
        >
          <HeadStep step={3} />
          {dataParent.childOfStep2 == 1 && <OfferEventResult />}
          {dataParent.childOfStep2 == 2 && <OfferAgreementResult />}
          {dataParent.childOfStep2 == 3 && <OfferSNSResult />}
          <Notes />
          <div style={{marginTop: '40px'}} className={style['home-redirect']}><Link href='/simulator'>キャスティング報酬シミュレーターTOPへ戻る</Link></div>
        </div>
      </Layout>
      <Tile isShowGoTop/>
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ params, req }) => {
  const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = req.cookies['SESSION'] ?? ''
  const subdomain = req.headers['host'] ?? ''

  const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
  let castCountObj = await adminResource.getCastCount(xsrfToken)
  let isLoginObj = await clientResource.isLogin(authCookie, subdomain)
  let clientInfo = await clientResource.getClientInfo(authCookie, subdomain)
  let castCount = castCountObj.data ?? 0
  let isLogin = isLoginObj?.data ?? false
  let client = clientInfo?.data ?? null
  
  return {
    props: {
      isLogin: isLogin,
      client: client,
      castCount: castCount
    },
  }
}

export default CalculatorStep3
