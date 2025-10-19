import React, { useEffect, useState } from 'react'
import { images } from '../../../../themes'
import { SideBarCastList } from '../../../../utils/constants'
import Button from '../../../common/Button/Button'
import styles from './sidebar-cast.module.css'
import castTopApi from '../../../../services/cast-top'
import { formtSilderImageUrl } from '../../../../utils/formats'
import Link from 'next/link'

const SideBarCast: React.FC<any> = ({ isTopReduce, auth, setOfferReception, onLogout, isDisplayPaymentRecord }) => {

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

  return (
    <div className={styles.sideBarWrapper}>
      <div>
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
        <Link href="/cast/mypage/profile">
          <a style={{ margin: '0 auto', width: '240px', display: 'block' }}>
            <Button>プロフィールを見る</Button>
          </a>
        </Link>
        <ul className={styles.sideBarList}>
          {SideBarCastList(isTopReduce).map((item: any, index: number) => {
            if (item?.content === '支払通知書' && !isDisplayPaymentRecord) return
            return (
              <li key={index} className={styles.sideBarItem}>
                <a
                  href={item?.href}
                  target={item?.target ?? '_self'}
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
      </div>
      <div className={styles.sideBarLogout} onClick={onLogout}>
        ログアウト
      </div>
    </div>
  )
}

export default SideBarCast
