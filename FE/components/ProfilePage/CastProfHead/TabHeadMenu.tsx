import style from './style.module.css'

const TabHeadMenu = ({ tabHead, onChange }: any) => {
  const handleChangeTab = (value: number) => {
    onChange(value)
  }
  
  return (
    <>
      <div className={style['mypage-castprof-headtab']}>
        <ul className={style['mypage-castprof-headtab__list']}>
          <li className={`${style['mypage-castprof-headtab__list__item']} ${style[tabHead === 1 ? 'current' : '']}`}>
            <a onClick={() => handleChangeTab(1)}>TOP</a>
          </li>
          <li className={`${style['mypage-castprof-headtab__list__item']} ${style[tabHead === 2 ? 'current' : '']}`}>
            <a onClick={() => handleChangeTab(2)}>SKILL</a>
          </li>
          <li className={`${style['mypage-castprof-headtab__list__item']} ${style[tabHead === 3 ? 'current' : '']}`}>
            <a onClick={() => handleChangeTab(3)}>PHOTO</a>
          </li>
          <li className={`${style['mypage-castprof-headtab__list__item']} ${style[tabHead === 4 ? 'current' : '']}`}>
            <a onClick={() => handleChangeTab(4)}>LIMITED</a>
          </li>
        </ul>
      </div>
    </>
  )
}

export default TabHeadMenu
