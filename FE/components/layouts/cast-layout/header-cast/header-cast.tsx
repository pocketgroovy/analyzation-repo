import Link from 'next/link'
import React from 'react'
import { images } from '../../../../themes'
import { formtSilderImageUrl } from '../../../../utils/formats'
import styles from './header-cast.module.css'

interface HeaderCastProps {
  setShowModal: Function
  unreadMessage?: number
  isHiddenTodo?: boolean
  isAlwaysShowMenu?: boolean
}

const HeaderCast = ({ setShowModal, unreadMessage, isHiddenTodo, isAlwaysShowMenu }: HeaderCastProps) => {
  let CastHeaderBtnList = [
    { content: 'TODO', icon: images.iconHeaderTodo2x, href: '/cast/todo' },
    { content: 'MYPAGE', icon: images.iconHeaderMyPage2x, href: '/cast/mypage' },
    { content: 'MESSAGE', icon: images.iconHeaderMessage2x, href: '/cast/message', unreadMessage },
    { content: 'MENU', icon: images.iconHeaderMenu2x, iconMenu: true },
  ];

  return (
    <header className={styles.headerBlock}>
      <a className={styles.logo} href="/cast/top">
        <picture>
          <source srcSet={images.logoBlackSmall} type="image/webp" />
          <img src={images.logoBlackSmall} className={styles.logoBlackSmall} alt="logo" />
        </picture>
      </a>
      <ul className={styles.btnHeaderList}>
        {CastHeaderBtnList.map((item: any, index: number) => {
          const _style: React.CSSProperties = {}
          if(isHiddenTodo && item.content === 'TODO'){
            _style.visibility = "hidden";
          }
          if(isAlwaysShowMenu){
            _style.display = 'block';
          }
          return (
          <li key={index} className={styles.btnHeaderItem} style={_style}>
            {!item?.iconMenu && (
              <Link href={item.href}>
                <a
                  className={styles.btnHeaderItemLink}
                  style={{ background: `url(${formtSilderImageUrl(item.icon)})`, backgroundSize: '26px 26px' }}
                >
                  <div className={styles.btnHeaderContent}>{item.content}</div>
                  {item?.unreadMessage >= 1 && <span className={styles.unread}>{item?.unreadMessage}</span>}
                </a>
              </Link>
            )}
            {item?.iconMenu && (
              <button
                onClick={() => setShowModal((prev: boolean) => !prev)}
                className={styles.btnHeaderItemLink}
                style={{ background: `url(${formtSilderImageUrl(item.icon)})` }}
              >
                <div className={styles.btnHeaderContent}>{item.content}</div>
              </button>
            )}
          </li>
        )})}
      </ul>
    </header>
  )
}

export default HeaderCast
