/* eslint-disable react-hooks/rules-of-hooks */
import React, { useEffect, useRef, useState  } from 'react'
import { createPortal } from 'react-dom'
import { images } from '../../../themes'
import { SideBarCastList } from '../../../utils/constants'
import Button from '../Button/MenuButton'
import { formtSilderImageUrl } from '../../../utils/formats'
import styles from './NavModal.module.css'
import castTopApi from '../../../services/cast-top'

const NavModal = ({
  show,
  onToggle,
  setOfferReception,
  onLogout,
  isTopReduce,
  auth,
  isDisplayPaymentRecord
}: {
  setOfferReception: any
  auth: any
  show: boolean
  onToggle: Function
  onLogout: any
  isTopReduce: boolean
  isDisplayPaymentRecord: any
}) => {
  const ref: any = useRef(null)

  const [productionIconUrl, setProductionIconUrl] = useState<string>()
  useEffect(() => {
    ;(async () => {
      let productionIconRes = await castTopApi.getProductionIcon()
      if (productionIconRes?.data) {
        setProductionIconUrl(
          `/uploaded/castlist/${productionIconRes.data?.tagCastListId}/${productionIconRes.data?.castGenreImage}`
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
      <div className={styles.modalWrapper}>
        <div className={styles.castSideBar}>
          <div className={styles.userBlock}>
            <div className={styles.userAvatar}>
              <div
                className={styles.userAvatarImage}
                style={{
                  backgroundImage: `url(${formtSilderImageUrl(auth?.imagePath)})`,
                }}
              ></div>
               { auth?.productionId ? <div className={styles.productionIcon} style={{ backgroundImage: `url(${formtSilderImageUrl(String(productionIconUrl))})` }} /> : null}
            </div>
            <div className={styles.userInfo}>
              <div className={styles.userName}>{auth?.nickname}</div>
              <div className={styles.userCode}>
                <div className={styles.userCodeContent}>
                  プロフィールコード：
                  <br />
                  {auth?.profileCode}
                </div>
              </div>
            </div>
          </div>
          <a href="/cast/mypage/profile" style={{ margin: '0 auto 1.31rem', width: '240px', display: 'block', fontWeight: '300' }}>
            <Button>プロフィールを見る</Button>
          </a>
          <ul className={styles.sideBarList}>
            {SideBarCastList(isTopReduce).map((item: any, index: number) => {
               if (item?.content === '支払通知書' && !isDisplayPaymentRecord) return
              return (<li key={index} className={styles.sideBarItem}>
                <a
                  href={item.href}
                  {...(item?.target ? { target: item?.target } : '')}
                  className={styles.sideBarItemLink}
                  style={{ background: `url(${formtSilderImageUrl(images.moreIcon)}) no-repeat center right 24px/17px auto` }}
                >
                  {item.content}
                </a>
              </li>
              )
            })}
          </ul>
          {/* <div style={{ margin: '0 auto 1.31rem', width: '240px' }}>
            <Button variant="outline" onClick={() => setOfferReception((prev: boolean) => !prev)}>
              オファー受付URLの発行
            </Button>
          </div> */}
          <div className={styles.sideBarLogout} onClick={onLogout}>
            ログアウト
          </div>
        </div>
        <button className={styles.closeButton} onClick={() => onToggle(false)}></button>
      </div>
      <div className={styles.overlay} ref={ref} onClick={() => onToggle(false)}></div>
    </>,
    document.body
  )
}

export default NavModal
