import Cookies from 'js-cookie'
import Head from 'next/head'
import { useRouter } from 'next/router'
import React, { ReactElement, ReactNode, useEffect, useState } from 'react'
import CastProfLeft from '~/ProfilePage/CastProfLeft/layout'
import useLoading from '../../../hooks/useLoading'
import Loading from '../../common/Loading/Loading'
import NavModal from '../../common/NavModal/NavModal'
import FooterCast from './footer-cast/footer-cast'
import HeaderCast from './header-cast/header-cast'
import ModalConfirm from './modal-confirm/modal-confirm'
import OfferReception from './offer-reception/offer-reception'
import style from './castprofstyle.module.css'
import NavCastMenu from '~/common/NavModal/NavCastMenu'
import CastProfileHead from '~/ProfilePage/CastProfHead/TabHead'
type CastLayoutProps = {
  data?: any
  children?: ReactElement | ReactNode | string
  title?: string
  isTopReduce?: boolean
  displayFooter?: boolean
  isDisplayPaymentRecord?: boolean
  hasBankAccount: any
}
const CastProfLayout: React.FC<CastLayoutProps> = ({
  isTopReduce = false,
  children = null,
  title,
  displayFooter = true,
  isDisplayPaymentRecord,
  data,
  hasBankAccount,
}) => {
  const router = useRouter()
  const [showModal, setShowModal] = useState(false)
  const [offerReception, setOfferReception] = useState(false)
  const [modalConfirm, setModalConfirm] = useState(false)
  const { loadingData } = useLoading()
  const handleLogout = () => {
    document.cookie = ''

    Cookies.set('XSRF-TOKEN', '')
    Cookies.set('SESSION', '')
    router.push('/cast/login-form')
  }
  return (
    <>
      <Head>
        <title>
          {title
            ? title
            : 'モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING'}
        </title>
        <meta name="viewport" content="viewport-fit=cover" />
      </Head>
      <HeaderCast
        isHiddenTodo
        isAlwaysShowMenu
        setShowModal={setShowModal}
        unreadMessage={
          data.auth?.itemCount?.unreadMessages +
          data.auth?.itemCount?.unreadOfferMessage
        }
      />
      <div className={style['container']}>
        <div className={style['sp']}><CastProfileHead /></div>
        <CastProfLeft data={data} />
        <div className={style['container-right']}>{children}</div>
      </div>
      {displayFooter && <FooterCast />}
      <NavCastMenu
        hasBankAccount={hasBankAccount}
        isTopReduce={isTopReduce}
        show={showModal}
        auth={data.auth}
        onToggle={setShowModal}
        setOfferReception={setOfferReception}
        isDisplayPaymentRecord = {isDisplayPaymentRecord}
      />
      <OfferReception
        setShow={setOfferReception}
        show={offerReception}
        profileCode={data.auth?.profileCode}
        setModalConfirm={setModalConfirm}
        modalConfirm={modalConfirm}
      />
      <ModalConfirm show={modalConfirm} setShow={setModalConfirm} />
      <Loading show={loadingData !== 0} />
      <style global jsx>{`
        html {
          font-size: 16px;
        }
      `}</style>
    </>
  )
}

export default CastProfLayout
