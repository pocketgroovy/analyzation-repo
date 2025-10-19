import { GetServerSideProps, NextPage } from 'next'
import { useEffect, useState } from 'react'
import adminResource from 'services/adminResource'
import clientResource from 'services/clientResource'
import allianceRecource from 'services/allianceResource'
import Layout from '~/client/common/Layout'
import CustomLayout from '~/client/common/CustomLayout'
import style from './style.module.css'
import { useRouter } from 'next/router'
import SideBar from '~/pre/common/sidebar'
import OfferTop from '~/create/offerTop'
import OfferTopMobile from '~/create/offerTopMobile'
import OfferCreate from '~/create/offerCreate'
import JobCreate from '~/create/jobCreate'
import SupportCreate from '~/create/supportCreate'
import PlanCreate from '~/create/planCreate'
import Tab from './tabs'
import { serialize } from 'cookie'

const CreateOffer: NextPage = ({ castCount, isLogin, client, alliance, isAllianceLogin }: any) => {
  const [screenWidth, setScreenWidth] = useState(1024)
  const [activeKey, setActiveKey] = useState<number>(0)
  const router = useRouter()
  const handleOnChangeTab = (active: number) => {
    setActiveKey(active)
    if (active === 1) {
      router.push(`/client/create/job`, undefined, {
        shallow: true,
      })
    }
    if (active === 2) {
      router.push(`/client/create/offer`, undefined, {
        shallow: true,
      })
    }
    if (active === 3) {
      router.push(`/client/create/support`, undefined, {
        shallow: true,
      })
    }
    if (active === 4) {
      router.push(`/client/create/plan`, undefined, {
        shallow: true,
      })
    }
  }
  useEffect(() => {
    function handleResize() {
      if (typeof window !== 'undefined') {
        setScreenWidth(window.innerWidth)
      }
    }
    handleResize()
    window.addEventListener('resize', handleResize)
    return () => {
      window.removeEventListener('resize', handleResize)
    }
  }, [])

  useEffect(() => {
    const option = router.query.option
    if (option === 'job') {
      setActiveKey(1)
    } else if (option === 'offer') {
      setActiveKey(2)
    } else if (option === 'support') {
      setActiveKey(3)
    } else if (option === 'plan') {
      setActiveKey(4)
    }
  }, [activeKey, isLogin, router, router.pathname, router.query.option])

  return (
    <>
      <SideBar active={4}></SideBar>
      <div className={style['page-content']} style={{ marginLeft: '100px' }}>
        <CustomLayout
          islogin={isLogin || isAllianceLogin}
          castCount={castCount}
          client={client}
          alliance={alliance}
          title="新規オファー作成｜まずはオファーを登録してみましょう、きっとお探しのキャストが見つかります。｜クラウドキャスティング"
          description="オファー作成は、フォームに沿って必要事項を入力してください。公開には事務局の審査がございます。入力内容がわからないなどの場合は、事務局までお問い合わせください、専門のスタッフがサポートをいたします。"
        >
          <div
            className={style['container']}
            style={{ marginTop: isLogin ? '60px' : '130px', borderBottom: '1px solid #ddd' }}
          >
            {screenWidth >= 1024 && <OfferTop />}
            {screenWidth < 1024 && <OfferTopMobile />}
          </div>
          <div className={style['offer-body']}>
            <div className={style['offer-body-content']}>
              <Tab
                items={[
                  { label: '募集オファー', subLabel: 'とにかく人数を集めたい' },
                  { label: '指名オファー', subLabel: '条件が決まっているなら' },
                  { label: 'サポート機能', subLabel: '使いこなそう' },
                  { label: 'パッケージプラン', subLabel: 'カンタン・お得な' },
                ]}
                active={activeKey}
                onClickTab={handleOnChangeTab}
              />
              <div className={style['tab-content']}>
                {activeKey === 1 && <JobCreate />}
                {activeKey === 2 && <OfferCreate />}
                {activeKey === 3 && <SupportCreate />}
                {activeKey === 4 && <PlanCreate />}
              </div>
            </div>
          </div>
        </CustomLayout>
      </div>
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ req, res }) => {
  const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = req.cookies['SESSION'] ?? ''
  const subdomain = req.headers['host'] ?? ''
  const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

  let isLoginObj = await clientResource.isLogin(authCookie, subdomain)
  let isLoginAllianceObj = await allianceRecource.isAllianceLogin(authCookie, subdomain)
  let clientInfo = await clientResource.getClientInfo(authCookie, subdomain)
  let castCountObj = await adminResource.getCastCount(xsrfToken)
  let alliance = await allianceRecource.getAlliance(authCookie, subdomain)
  let allianceInfo = alliance?.data ?? null
  let castCount = castCountObj.data ?? 0
  let client = clientInfo?.data ?? null
  let isLogin = isLoginObj?.data ?? false
  let isAllianceLogin = isLoginAllianceObj?.data ?? false

  if (!isLogin && !isAllianceLogin) {
    const reqUrl = req?.url ?? '/client/top'
    const cookieStrings = serialize('redirect-url', reqUrl, {
      path: '/',
      httpOnly: false,
      expires: new Date(Date.now() + 300000),
    })
    res.setHeader('Set-Cookie', cookieStrings)
    return {
      redirect: {
        destination: '/client/login-form',
        permanent: false,
      },
    }
  }
  return {
    props: {
      isLogin: isLogin,
      isAllianceLogin: isAllianceLogin,
      client: client,
      castCount: castCount,
      alliance: typeof allianceInfo === 'object' ? allianceInfo : null,
    },
  }
}

export default CreateOffer
