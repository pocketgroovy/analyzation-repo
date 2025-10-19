import Head from 'next/head'
import Header from '~/ProfilePage/Header/default'
import Style from '~/ProfilePage/layout.module.css'
import Footer from '~/pre/common/footer'
import PostHeader from '~/pre/common/post-header'
import Contact from '~/simulator/common/Contact'
import FooterAlliance from '~/ProfilePage/Footer/alliance'
import HeaderLoginAlliance from '~/ProfilePage/Header/headerLoginAlliance'
import HeaderPreLoginAlliance from '~/ProfilePage/Header/headerPreLoginAlliance'
import PostFooter from '~/ProfilePage/Footer/alliance/PostFooter'
import CastFooter from '~/pre/common/cast-footer'

export default function LoginLayout({
  children,
  islogin,
  data,
  client,
  isShowContact,
  castCount,
  alliance,
  isHomeSearch,
  title,
  description,
  metaName,
  metaContent,
  isLoginForm,
  isAllianceLogin,
  castFooter,
  isNoIndex,
  ogUrl,
  keywords,
  appleTouchIcon,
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
  title?: any
  description?: any
  metaName?: any
  metaContent?: any
  isLoginForm?: any
  isAllianceLogin?: any
  castFooter?: boolean
  isNoIndex?: boolean
  ogUrl?: any
  keywords?: any
  appleTouchIcon?: any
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
          <meta name="description" content={description} />
          <meta property="og:image" content="https://cloudcasting.jp/images/ogp_cc.png" />
          <meta property="og:type" content="website" />
          <meta property="og:locale" content="ja_JP" />
          <meta property="og:site_name" content="CLOUDCASTING" />
          <meta property="og:url" content={ogUrl}></meta>
          <meta property="og:description" content={description} />
          <meta property="og:title" content={title} />
          <meta property="keywords" content={keywords} />
          <meta name={metaName} content={metaContent} />
          <meta property="fb:app_id" content="1730180843936498"></meta>
          {isNoIndex ? <meta name="googlebot" content="noindex" /> : null}
          {appleTouchIcon ? (
            <link rel="apple-touch-icon" href="/images/FE/cast/profile/apple-touch-icon-precomposed.png" sizes="144x144" />
          ) : null}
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
            {!isHomeSearch && isAllianceLogin && <PostFooter alliance={alliance} />}
            <FooterAlliance footer={alliance} />
          </div>
        ) : islogin && !isHomeSearch && !isLoginForm && !castFooter ? (
          <CastFooter />
        ) : (
          <Footer castCount={castCount}></Footer>
        )}
      </div>
    </>
  )
}
