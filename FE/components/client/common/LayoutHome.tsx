import Head from 'next/head'
import Header from '~/ProfilePage/Header/default'
import HeaderUnavaiable from '~/ProfilePage/Header/headerUnavaiable'
import Style from '~/ProfilePage/layout.module.css'
import Footer from '~/pre/common/footer'
import PostHeader from '~/pre/common/post-header'
import Contact from '~/simulator/common/Contact'
import FooterAlliance from '~/ProfilePage/Footer/alliance'
import HeaderLoginAlliance from '~/ProfilePage/Header/headerLoginAlliance'
import HeaderPreLoginAlliance from '~/ProfilePage/Header/headerPreLoginAlliance'
import PostFooter from '~/ProfilePage/Footer/alliance/PostFooter'
import CastFooter from '~/pre/common/cast-footer'

export default function LayoutHome({
  children,
  islogin,
  data,
  client,
  isShowContact,
  castCount,
  alliance,
  isHomeSearch,
  isProfilePage,
  title,
  description,
  metaName,
  metaContent,
  isAllianceLogin,
}: {
  children: React.ReactNode
  home?: boolean
  islogin: any
  data?: any
  client?: any
  isShowContact?: boolean
  castCount?: any
  alliance?: any
  isHomeSearch?: any
  isProfilePage?: any
  title?: any
  description?: any
  metaName?: any
  metaContent?: any
  isAllianceLogin?: any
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
          <meta name={metaName} content={metaContent} />
        </Head>
        <div className={Style['area-pubprof']}>
          <div className={Style['area-pubprof-main']}>
            {!islogin && !alliance && <Header />}
            {islogin && !alliance && <PostHeader data={{ isLogin: islogin }} client={client} />}
            {!isAllianceLogin && alliance && <HeaderPreLoginAlliance data={alliance} />}
            {isAllianceLogin && alliance && (
              <HeaderLoginAlliance alliance={alliance} client={{ ...client, isLogin: isAllianceLogin }} />
            )}
            <main>{children}</main>
          </div>
        </div>
        {isShowContact && <Contact />}

        {alliance ? (
          <div>
            {!isHomeSearch && <PostFooter alliance={alliance} />}
            <FooterAlliance footer={alliance} />
          </div>
        ) : islogin && !isHomeSearch && !isProfilePage ? (
          <CastFooter />
        ) : (
          <Footer castCount={castCount}></Footer>
        )}
      </div>
    </>
  )
}
