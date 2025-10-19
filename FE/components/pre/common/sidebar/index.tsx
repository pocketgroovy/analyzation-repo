import Link from 'next/link'
import style from './style.module.css'
import { useRouter } from 'next/router'

export const dataSideBar = [
  {
    url: '/client/top',
    className: 'home',
    title: 'ホーム',
  },
  {
    url: '/client/job',
    className: 'offer',
    title: 'オファー管理',
  },
  {
    url: '/client/message',
    className: 'message',
    title: 'メッセージ管理',
  },
  {
    url: '/client/cast',
    className: 'search',
    title: 'キャスト検索',
  },
  {
    url: '/client/settlement',
    className: 'settlement',
    title: '決済履歴',
  },
]

const SideBar = ({ active }: any) => {
  const router = useRouter()
  const pathName = router.pathname;
  return (
    <nav className={[style['vartical-nav'], style['pc']].join(' ')} id="menu">
      <div className={style['left-nav-out']} id="left-nav-out">
        <div className={style['left-navi__wrap']}>
          <ul className={style['left-nav__wrap--link']}>
            {dataSideBar.map((item, index: number) => {
              let url = item.url
              if(item.title === 'オファー管理'){
                url += "?tab=0";
              }
              return (
              <li key={index} className={style['left-nav__wrap--link__item']}>
                <Link href={url}>
                  <a className={[style[item.className], style[(pathName.includes(item.url) || index == 1 && pathName.includes('client/create')) ? "active" : ""]].join(" ")}>
                    <p>{item.title}</p>
                  </a>
                </Link>
              </li>
            )})}
          </ul>
        </div>
      </div>
      <div className={style['left-nav-out']}>
        <div className={style['left-navi__wrap']}>
          <ul className={style['left-nav__wrap--link']}>
            <li className={style['left-nav__wrap--link__item']} style={{ height: '100px' }}>
              <a href="https://guide.cloudcasting.jp/" target="_blank" rel="noreferrer" className={style['help']}>
                <p>ヘルプ</p>
              </a>
            </li>
          </ul>
        </div>
      </div>
    </nav>
  )
}

export default SideBar
