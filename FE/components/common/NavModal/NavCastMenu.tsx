/* eslint-disable react-hooks/rules-of-hooks */
import Link from 'next/link'
import { useEffect, useState } from 'react'
import { createPortal } from 'react-dom'
import { MenuCastProfItem } from 'utils/myPage'
import castTopApi from '../../../services/cast-top'
import Button from '../Button/MenuButton'
import styles from './NavModal.module.css'

const NavCastMenu = ({
  show,
  onToggle,
  setOfferReception,
  isTopReduce,
  auth,
  hasBankAccount,
  isDisplayPaymentRecord
}: {
  setOfferReception: any
  auth: any
  show: boolean
  onToggle: Function
  isTopReduce: boolean
  hasBankAccount: any
  isDisplayPaymentRecord:any
}) => {
  const [productionIconUrl, setProductionIconUrl] = useState<string>()
  useEffect(() => {
    ;(async () => {
      let productionIconRes = await castTopApi.getProductionIcon()
      if (productionIconRes?.data) {
        setProductionIconUrl(
          `https://stg.cloudcasting.jp/uploaded/castlist/${productionIconRes.data?.tagCastListId}/${productionIconRes.data?.castGenreImage}`
        )
      } else {
        setProductionIconUrl('/images/enterprise/prod-noimage.png')
      }
    })()
  }, [])

  useEffect(() => {
    if (show) {
      document.body.style.cssText = 'overflow-y:hidden;touch-action: none;-ms-touch-action: none;'
    } else {
      document.body.style.cssText = 'overflow-y:auto;touch-action: unset;-ms-touch-action: unset;'
    }
  }, [show])

  if (!show) {
    return null
  }

  return createPortal(
    <>
      <div className={styles['sidemenu']}>
          <div className={styles['sidemenu__head']}>
            <div
              className={`${styles['sidemenu__thumb']} ${styles['usrimg_c']}`}
              style={{ backgroundImage: `url('${auth.imagePath}')` }}
            ></div>
            <div className={styles['sidemenu__prof']}>
              <p className={styles['sidemenu__prof__name']}>{auth.nickname}</p>
              <p className={styles['sidemenu__prof__id']}>
                プロフィールコード：
                <br />
                {auth.profileCode}
              </p>
            </div>
            <button className={styles.closeMenu} onClick={() => onToggle(false)}></button>
          </div>
          <div className={styles['sidemenu__url']}>
            <a href="/cast/mypage/profile">
              <p>プロフィールを見る</p>
            </a>
          </div>
          <ul className={styles['sidemenu__list']}>
            {MenuCastProfItem.map((item: any, index: number) => {
               if (item?.content === '支払調書を確認する' && !isDisplayPaymentRecord) return
               return(
              <li key={index} className={styles['sidemenu__list__item']}>
                <Link href={item.href}>
                  <a {...(item?.target ? { target: item?.target } : '')}>{item.content}</a>
                </Link>
                {item.notice && auth.itemCount.unreadMessages + auth.itemCount.unreadOfferMessage > 0 && (
                  <span className={styles['sidemenu__badge']}>
                    {auth.itemCount.unreadMessages + auth.itemCount.unreadOfferMessage}
                  </span>
                )}
              </li>
               )
            })}
          </ul>
          {/*{!auth.agencyCode && !hasBankAccount && (auth.itemCount.receivedJobs + auth.itemCount.receivedOffers > 0) && (*/}
            <div className={styles['sidemenu__alert']}>
              <a href="/cast/logout">
                <span>ログアウト</span>
              </a>
            </div>
          {/*)}*/}
      </div>
    </>,
    document.body
  )
}

export default NavCastMenu
