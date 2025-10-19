import style from './header-draft.module.css'

const HeaderDraft = ({ onChange, active }: any) => {
  const handleChangeTab = (value: number) => {
    onChange(value)
  }
  return (
    <>
      <div className={style['head-menu']}>
        <div className={style['menu']}>
          <a
            className={`${style['menu_item']} ${style[active === 1 ? 'current' : '']}`}
            onClick={() => handleChangeTab(1)}
          >
            投稿の下書き
          </a>
          <a
            className={`${style['menu_item']} ${style[active === 2 ? 'current1' : '']}`}
            onClick={() => handleChangeTab(2)}
          >
            投稿報告
          </a>
        </div>
      </div>
    </>
  )
}

export default HeaderDraft
