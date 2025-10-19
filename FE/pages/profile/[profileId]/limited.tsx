import React, { useEffect, useState, useCallback } from 'react'
import { GetServerSideProps, NextPage } from 'next'
import clientResource from '../../../services/clientResource'
import allianceRecource from '../../../services/allianceResource'
import LoginLayout from '../../../components/client/common/LoginLayout'
import TagManager from 'react-gtm-module'
import { useRouter } from 'next/router'
import adminResource from 'services/adminResource'
import { scrollToTopSmooth } from 'utils/jobConstant'
import ModalBenefit from './modalBenefit'
import LimitedProfile from './limitedProfile'
import BookmarkModal from './bookmarkModal'
import ModalNotice from './modalNotice'
import style from './style/style.module.css'
import TopContent from './topContent'
import { serialize } from 'cookie'
import LoadingModal from '~/common/Loading/LoadingModal'

const ProfilePage: NextPage = ({
  data,
  client,
  alliance,
  profileCode,
  castCount,
  isLogin,
  isAllianceLogin,
  subdomain,
  authCookie,
}: any) => {
  const router = useRouter()
  const [showLoading, setShowLoading] = useState(false)
  const [showModal, setShowModal] = useState(false)
  const [active, setActive] = useState('limited')
  const [showNoticeModal, setShowNoticeModal] = useState<boolean>(false)
  const [isLikeModel, setIsLikeModel] = useState<boolean>(data?.isLikeModel)
  const [isShowModalBookmark, setIsShowModalBookmark] = useState<boolean>(false)
  const [isScrolled, setIsScrolled] = useState(false)

  const handleShowLoading = (status: boolean) => {
    setShowLoading(status)
    if (status == false) {
      const scroll = localStorage.getItem('scroll-limited')
      if (scroll == 'true') {
        goToTab()
        localStorage.removeItem('scroll-limited')
      }
    }
  }

  const handleCloseNoticeModal = () => {
    setShowNoticeModal(false)
  }
  const handleCloseModal = () => {
    setShowModal(false)
  }

  const onChangeTab = (index: string) => {
    if (index == 'top') {
      window.location.href = `/profile/${profileCode}`
    }
  }

  const onClickLikeModel = () => {
    if (data?.isLogin) {
      handleClickLikeModel()
    } else {
      setShowModal(true)
    }
  }

  const onClickHelpIcon = () => {
    setShowNoticeModal(true)
  }

  const onClickOffer = () => {
    if (data?.isLogin) {
      offerClick()
    } else {
      setShowModal(true)
    }
  }

  const offerClick = () => {
    if (data?.isLogin) {
      setTimeout(() => {
        location.href = '/client/cast-offer?casts=' + data?.model?.profileCode
      }, 500)
    } else {
      setTimeout(() => {
        location.href = '/client/login-form'
      }, 500)
    }
  }

  const handleClickLikeModel = async () => {
    let status = 1
    if (isLikeModel) status = 0
    const response = await clientResource.likeModel(data?.model?.userId, status)
    if (response?.status == 200) {
      setIsLikeModel(!isLikeModel)
      setIsShowModalBookmark(true)
    }
  }

  const handleClickBookmarkModal = () => {
    setIsShowModalBookmark(false)
  }

  const goToTab = () => {
    const boxs = document.getElementsByClassName('section-tab')
    for (let i = 0; i <= boxs.length; i++) {
      boxs[i]?.scrollIntoView({ behavior: 'smooth' })
    }
  }

  useEffect(() => {
    if (data?.error) {
      router.push('/error')
    } else {
      TagManager.initialize({ gtmId: 'GTM-K6DXPC6' })
      TagManager.initialize({ gtmId: 'GTM-5VZL8HV' })
    }
  }, [data, router])

  const handleScroll = useCallback(() => {
    if (window.scrollY == 0) {
      setIsScrolled(false)
    } else {
      setIsScrolled(true)
    }
  }, [])

  useEffect(() => {
    window.addEventListener('scroll', handleScroll)
    return () => {
      window.removeEventListener('scroll', handleScroll)
    }
  }, [handleScroll])

  return (
    <>
      {showLoading && <LoadingModal show={showLoading} />}
      {showNoticeModal && <ModalNotice onClose={handleCloseNoticeModal} />}

      {isShowModalBookmark && (
        <BookmarkModal isLikeModel={isLikeModel} onClickBookmarkModal={handleClickBookmarkModal} />
      )}
      {showModal && (
        <ModalBenefit showModal={showModal} handleCloseModal={handleCloseModal} alliance={alliance}></ModalBenefit>
      )}
      <LoginLayout
        isNoIndex={data?.isNoIndex}
        islogin={isLogin}
        castCount={castCount}
        client={client}
        alliance={alliance}
        isAllianceLogin={isAllianceLogin}
        castFooter={true}
        title={
          data?.title
            ? data?.title
            : 'モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING'
        }
        description={
          data?.description ||
          'モデル、タレント、芸能人、講演会講師のキャスティングならクラウドキャスティング　仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。'
        }
        ogUrl={'https://cloudcasting.jp/client/home/search'}
        keywords={data?.keywords}
        appleTouchIcon={true}
      >
        <div
          className={`${style['container']} ${data?.isLogin ? style['client-pc'] : style['client-sp']} ${
            data?.isAlliance ? style['alliance-pc'] : ''
          }`}
        >
          <>
            <TopContent
              data={data}
              profileCode={profileCode}
              goToTab={goToTab}
              alliance={alliance}
              isLikeModel={isLikeModel}
              onClickLikeModel={onClickLikeModel}
              onClickOffer={onClickOffer}
              active={active}
              onChangeTab={onChangeTab}
            />
            <LimitedProfile
              handleShowLoading={handleShowLoading}
              data={data}
              onClickHelpIcon={onClickHelpIcon}
              isLikeModel={isLikeModel}
              onClickLikeModel={onClickLikeModel}
              onClickOffer={onClickOffer}
              subdomain={subdomain}
              authCookie={authCookie}
            />
          </>
        </div>
        <div
          className={`${style['area-footer-publish__gototop']} ${!isScrolled ? style['hidden'] : ''}`}
          onClick={scrollToTopSmooth}
        ></div>
      </LoginLayout>
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ params, req, res }) => {
  let userData = await clientResource.getUserById({ profileId: params?.profileId, req: req })
  const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = req.cookies['SESSION'] ?? ''
  const subdomain = req.headers['host'] ?? ''
  const domain = req.headers.host
  const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`

  let castCountObj = await adminResource.getCastCount(xsrfToken)
  let castCount = castCountObj.data ?? 0
  let isLoginObj = await clientResource.isLogin(authCookie, subdomain)
  let isLoginAllianceObj = await allianceRecource.isAllianceLogin(authCookie, subdomain)
  let isLogin = isLoginObj?.data ?? false
  let isAllianceLogin = isLoginAllianceObj?.data ?? false
  let alliance = await allianceRecource.getAlliance(authCookie, subdomain)
  let allianceInfo = alliance?.data ?? null
  let client = null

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

  if (isLogin || isAllianceLogin) {
    let clientInfo = await clientResource.getClientInfo(authCookie, subdomain)
    client = clientInfo?.data ?? null
  }

  return {
    props: {
      subdomain,
      authCookie,
      data: typeof userData?.data === 'object' ? userData?.data : null,
      client: typeof client === 'object' ? client : null,
      alliance: typeof allianceInfo === 'object' ? allianceInfo : null,
      domain: domain,
      profileCode: params?.profileId,
      castCount,
      isLogin,
      isAllianceLogin,
    },
  }
}

export default ProfilePage
