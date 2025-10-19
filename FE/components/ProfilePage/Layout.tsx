import Head from 'next/head'
import Header from './Header/default'
import Footer from './Footer/default'
import FooterAlliance from './Footer/alliance'
import HeaderLoginAlliance from './Header/headerLoginAlliance'
import HeaderLogin from './Header/headerLoginClient'
import HeaderAlliancePreLogin from './Header/headerPreLoginAlliance'
import HeaderUnavaiable from './Header/headerUnavaiable'
import Style from './layout.module.css'
export const siteTitle = 'Next.js Sample Website'
import BodySP from './profile/bodySP'

export default function Layout({
  children,
  islogin,
  data,
  client,
  alliance,
  isAlliance,
  castgenreList,
  domain
}: {
  children: React.ReactNode
  home?: boolean
  islogin: any
  data: any
  client?: any
  alliance?: any
  isAlliance: any
  castgenreList: any
  domain: any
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
          <meta name="og:title" content={data?.title
                ? data?.title
                : 'モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING'} />
          <meta name="twitter:card" content="summary_large_image" />
          <meta property="og:image" content={'https://' + domain + data?.model?.bmsImageHash1} />
        </Head>
        <div className={Style['area-pubprof']}>
          <div className={[Style.pc].join(' ')}>
            <div className={Style['area-pubprof-main']}>
              {data?.unavaiable ? (
                <HeaderUnavaiable />
              ) : (
                <>
                  {islogin && isAlliance ? <HeaderLoginAlliance alliance={alliance} client={client} /> : <></>}
                  {!islogin && isAlliance ? <HeaderAlliancePreLogin data={alliance} /> : <></>}
                  {islogin && !isAlliance ? <HeaderLogin data={data} client={client} /> : <></>}
                  {!islogin && !isAlliance ? <Header /> : <></>}
                </>
              )}
              <main>{children}</main>
            </div>
          </div>
        </div>
        <div className={[Style['area-pubprof-sp'], Style.sp].join(' ')}>
          {islogin && isAlliance ? <HeaderLoginAlliance alliance={alliance} client={client} /> : <></>}
          {!islogin && isAlliance ? <HeaderAlliancePreLogin data={alliance} /> : <></>}
          {islogin && !isAlliance ? <HeaderLogin data={data} client={client} /> : <></>}
          {!islogin && !isAlliance ? <Header /> : <></>}
          <main>
            <BodySP data={data}></BodySP>
          </main>
        </div>

        {!isAlliance ? (
          <Footer data={data} castgenreList={castgenreList}></Footer>
        ) : (
          <FooterAlliance footer={alliance} />
        )}
      </div>
    </>
  )
}
