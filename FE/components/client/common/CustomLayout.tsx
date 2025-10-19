import Head from 'next/head'
import Header from '~/ProfilePage/Header/default'
import HeaderUnavaiable from '~/ProfilePage/Header/headerUnavaiable'
import Style from '~/ProfilePage/layout.module.css'
import Footer from '~/pre/common/footer'
import PostHeader from '~/pre/common/post-header'
import Contact from '~/simulator/common/Contact'
import FooterAlliance from '~/ProfilePage/Footer/alliance'
import HeaderLoginAlliance from '~/ProfilePage/Header/headerLoginAlliance'
import PostFooter from '~/ProfilePage/Footer/alliance/PostFooter'
import CastFooter from '~/pre/common/cast-footer'
export const siteTitle = 'Next.js Sample Website'

export default function CustomLayout({
  children,
  islogin,
  data,
  client,
  isShowContact,
  castCount,
  alliance,
  title,
  description,
}: {
  children: React.ReactNode
  home?: boolean
  islogin: any
  data?: any
  client?: any
  isShowContact?: boolean
  castCount?: any
  alliance?: any
  title?: string
  description?: string
}) {
  return (
    <>
      <style global jsx>{`
        html {
          font-size: 62.5%;
        }
      `}</style>
      <div>
        <Head>
          <link rel="icon" href="/favicon.ico" />
          <title>{title}</title>
          <meta name="Description" content={description} />
          <meta property="og:image" content="https://cloudcasting.jp/images/ogp_cc.png" />
          <meta property="og:type" content="website" />
          <meta property="og:locale" content="ja_JP" />
          <meta property="og:site_name" content="CLOUDCASTING" />
          <meta property="og:description" content={description} />
          <meta name="twitter:card" content="summary_large_image" />
        </Head>
        <div className={Style['area-pubprof']}>
          <div className={[Style.pc].join(' ')}>
            <div className={Style['area-pubprof-main']}>
              {data?.unavaiable ? (
                <HeaderUnavaiable />
              ) : (
                <>
                  {!islogin ? (
                    <Header />
                  ) : alliance ? (
                    <HeaderLoginAlliance alliance={alliance} client={client} />
                  ) : (
                    <PostHeader data={{isLogin: islogin}} client={client} />
                  )}
                </>
              )}
              <main>{children}</main>
            </div>
          </div>
        </div>
        <div className={[Style['area-pubprof-sp'], Style.sp].join(' ')}>
          {islogin ? <PostHeader data={{isLogin: islogin}} client={client} /> : <Header />}
          <main>{children}</main>
        </div>
        {isShowContact && <Contact />}

        {alliance ? (
          <div>
            <PostFooter alliance={alliance} />
            <FooterAlliance footer={alliance} />
          </div>
        ) : islogin ? (
          <CastFooter />
        ) : (
          <Footer castCount={castCount}></Footer>
        )}
      </div>
    </>
  )
}
