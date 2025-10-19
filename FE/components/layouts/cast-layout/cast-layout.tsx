import Cookies from 'js-cookie'
import Head from 'next/head'
import { useRouter } from 'next/router'
import React, { ReactElement, ReactNode, useState } from 'react'
import useLoading from '../../../hooks/useLoading'
import Loading from '../../common/Loading/Loading'
import NavModal from '../../common/NavModal/NavModal'
import FooterCast from './footer-cast/footer-cast'
import HeaderCast from './header-cast/header-cast'
import ModalConfirm from './modal-confirm/modal-confirm'
import OfferReception from './offer-reception/offer-reception'
import SideBarCast from './sidebar-cast/sidebar-cast'

type CastLayoutProps = {
  children?: ReactElement | ReactNode | string
  title?: string
  auth: any
  isTopReduce?: boolean
  displayFooter?: boolean
  isDisplayPaymentRecord?: boolean
}
const CastLayout: React.FC<CastLayoutProps> = ({
  isTopReduce = false,
  children = null,
  title,
  auth,
  displayFooter = true,
  isDisplayPaymentRecord,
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
    router.push('/cast/logout')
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
        setShowModal={setShowModal}
        unreadMessage={
          auth?.itemCount?.unreadMessages +
          auth?.itemCount?.unreadOfferMessage +
          auth?.itemCount?.unreadMessagesFromProduct
        }
      />
      <SideBarCast
        isTopReduce={isTopReduce}
        auth={auth}
        setOfferReception={setOfferReception}
        onLogout={handleLogout}
        isDisplayPaymentRecord={isDisplayPaymentRecord}
      />
      <div className="container">
        <div className="main">{children}</div>
        {displayFooter && <FooterCast />}
      </div>
      <NavModal
        isTopReduce={isTopReduce}
        show={showModal}
        auth={auth}
        onToggle={setShowModal}
        setOfferReception={setOfferReception}
        onLogout={handleLogout}
        isDisplayPaymentRecord={isDisplayPaymentRecord}
      />
      <OfferReception
        setShow={setOfferReception}
        show={offerReception}
        profileCode={auth?.profileCode}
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

export default CastLayout
