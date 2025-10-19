import { GetServerSideProps, NextPage } from 'next'
import Link from 'next/link'
import adminResource from 'services/adminResource'
import clientResource from 'services/clientResource'
import Layout from '~/client/common/Layout'
import HeadStep from '~/simulator/common/HeadStep'
import Notes from '~/simulator/common/Notes'
import Simulator02 from '~/simulator/simulator_2/Simulator02'
import style from '~/simulator/top/style.module.css'

const CalculatorStep2: NextPage = ({ castCount, isLogin, client }: any) => {
  return (
    <>
      <Layout islogin={isLogin} castCount={castCount} client={client}>
        <div
          className={style['container_step1']}
          style={{ marginTop: isLogin ? '62px' : '130px', borderBottom: '1px solid #ddd' }}
        >
          <HeadStep step={2} />
          <Simulator02 />
          <Notes />
          <div style={{marginTop: '40px'}} className={style['home-redirect']}><Link href='/simulator'>キャスティング報酬シミュレーターTOPへ戻る</Link></div>
        </div>
      </Layout>
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ req }) => {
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

export default CalculatorStep2
