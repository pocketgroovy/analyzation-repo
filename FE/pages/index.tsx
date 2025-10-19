import { GetServerSideProps, GetStaticProps, NextPage } from 'next'
import PostHeader from '../components/pre/common/post-header'
import Main from '../components/pre/top/main'
import Footer from '../components/pre/common/footer'
import clientResource from '../services/clientResource'
import TagManager from 'react-gtm-module'
import { useEffect } from 'react'
import dynamic from 'next/dynamic'
import Head from 'next/head'

const Tile = dynamic(()=>import('../components/pre/common/tile'))
const Header = dynamic(()=>import('../components/pre/common/header'))

const Page: NextPage = ({ isLogin, client, castCount, allCastCount, castList1, castList2, castList3 }: any) => {
  useEffect(() => {
    TagManager.initialize({ gtmId: 'GTM-K6DXPC6' })
  }, [])
  return (
    <div>
      <Head>
        <title>日本最大級のタレント・モデルの【仕事依頼・講師依頼サイト】クラウドキャスティング｜CLOUDCASTING</title>
        <meta
          name="description"
          content="CM制作・講演会講師・イベント出演・SNSマーケティング など、どんなタレント・キャスティングでも、カンタン、スマートに発注。登録・お仕事依頼は完全無料。日本最大級のタレント・キャスティングのプラットフォーム、それがクラウドキャスティングです。"
        />
        <meta
          name="keywords"
          content="CM制作,番組出演,講師,講演会,イベント出演,SNSマーケティング,オーディション,タレント,芸能人,モデル,インフルエンサー,専門家"
        />
        <meta property="og:type" content="website" />
        <meta property="og:locale" content="ja_JP" />
        <meta property="og:image" content="https://cloudcasting.jp/images/ogp_cc.png" />
        <meta property="og:site_name" content="CLOUDCASTING" />
        <meta property="fb:app_id" content="1730180843936498" />
        <meta
          property="og:description"
          content="CM制作・講演会講師・イベント出演・SNSマーケティング など、どんなタレント・キャスティングでも、カンタン、スマートに発注。登録・お仕事依頼は完全無料。日本最大級のタレント・キャスティングのプラットフォーム、それがクラウドキャスティングです。"
        />
      </Head>
      <>
        {isLogin ? <PostHeader data={isLogin} client={client} /> : <></>}
        {!isLogin ? <Header /> : <></>}
      </>
      <Main
        isLogin={isLogin}
        allCastCount={allCastCount}
        castList1={castList1}
        castList2={castList2}
        castList3={castList3}
      ></Main>
      <Footer castCount={castCount}></Footer>
      <Tile></Tile>
      <style global jsx>{`
        html {
          font-size: 62.5%;
        }
      `}</style>
    </div>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ params, req }) => {
  const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = req.cookies['SESSION'] ?? ''
  const subdomain = req.headers['host'] ?? ''

  const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
  let clientInfo = clientResource.getClientInfo(authCookie, subdomain)
  let isLoginObj = clientResource.isLogin(authCookie, subdomain)
  let castCountObj = clientResource.getCastCount(subdomain)
  let allCastCountObj = clientResource.getAllCastCount(subdomain)
  let castList1 = clientResource.getCastByTagId(856, subdomain)
  let castList2 = clientResource.getCastByTagId(858, subdomain)
  let castList3 = clientResource.getCastByTagId(857, subdomain)
  clientInfo = await clientInfo
  isLoginObj = await isLoginObj
  castCountObj = await castCountObj
  allCastCountObj = await allCastCountObj
  castList1 = await castList1
  castList2 = await castList2
  castList3 = await castList3
  let isLogin = isLoginObj?.data ?? false
  let client = clientInfo?.data ?? null
  let castCount = castCountObj?.data ?? 0
  let allCastCount = allCastCountObj?.data ?? 0
  return {
    props: {
      isLogin: isLogin,
      client: client,
      castCount: castCount,
      allCastCount: allCastCount,
      castList1: castList1?.data,
      castList2: castList2?.data,
      castList3: castList3?.data,
    },
  }
}

export default Page
