import { GetServerSideProps, NextPage } from 'next'
import { useEffect, useState } from 'react'
import clientResource from 'services/clientResource'
import Head from 'next/head'
import IntroBox from './introBox'
import IntroBoxMobile from './introBoxMobile'
import MemberBox from './memberBox'
import MemberBoxMobile from './memberBoxMobile'
import TabBox from './tabBox'
import TabBoxMobile from './tabBoxMobile'
import Banner from './banner'
import BannerMobile from './bannerMobile'
import Footer from './footer'
import FooterMobile from './footerMobile'
import style from './style.module.css'

const Top: NextPage = ({ castList }: any) => {
  const [windowSize, setWindowSize] = useState(1024)

  useEffect(() => {
    const handleSize = () => {
      setWindowSize(window.innerWidth)
    }
    handleSize()
    window.addEventListener('resize', handleSize)
    return () => {
      window.removeEventListener('resize', handleSize)
    }
  }, [])

  const [tab, setTab] = useState(1)
  const changeTab = (number: any) => {
    setTab(number)
  }
  return (
    <>
      <Head>
        <link rel="icon" href="/favicon.ico" />
        <title>HOKKAIDO FREAKS｜北海道フリークス</title>
        <meta
          name="Description"
          content='各界のリーダーたちを筆頭に組織された"北海道フリークス"たちが、世界中を魅了する北海道の自然・文化・食材・観光などの魅力を発信、ビジネス・人あらゆる面で全国をつないでいくプロジェクトです。'
        />
        <meta property="og:image" content="https://cloudcasting.jp/images/ogp_cc.png" />
        <meta property="og:type" content="website" />
        <meta property="og:locale" content="ja_JP" />
        <meta property="og:site_name" content="CLOUDCASTING" />
        <meta
          property="og:description"
          content='各界のリーダーたちを筆頭に組織された"北海道フリークス"たちが、世界中を魅了する北海道の自然・文化・食材・観光などの魅力を発信、ビジネス・人あらゆる面で全国をつないでいくプロジェクトです。'
        />
        <meta name="twitter:card" content="summary_large_image" />
      </Head>
      {windowSize >= 1024 && (
        <div className={style['container']}>
          <Banner />
          <IntroBox />
          <MemberBox castList={castList} />
          <TabBox tab={tab} changeTab={changeTab} size={windowSize} />
          <Footer />
          <div className={style['contact-parent']}>
            <div className={style['contact']}>
              <a
                href="https://forms.gle/oG951JvZxeTTY9CG7"
                target="_blank"
                rel="noreferrer"
                style={{ width: '190px', height: '88px', display: 'block' }}
              ></a>
            </div>
          </div>
        </div>
      )}

      {windowSize < 1024 && (
        <>
          <BannerMobile />
          <IntroBoxMobile />
          <MemberBoxMobile castList={castList} />
          <TabBoxMobile size={windowSize} />
          <FooterMobile />
        </>
      )}
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ req }) => {
  const subdomain = req.headers['host'] ?? ''
  let castList = clientResource.getCastByTagId(923, subdomain)
  castList = await castList
  return {
    props: {
      castList: castList?.data,
    },
  }
}

export default Top
