import style from './style.module.css'
import Tab1 from './tab_1'
import Tab2 from './tab_2'
import Tab3 from './tab_3'

const TabBox = ({ tab, changeTab, size }: { tab: number; changeTab: (number: any) => void; size: number }) => {
  return (
    <>
      <div className={style['tab-box']}>
        {tab != 1 && (
          <div className={`${style['circle-1']} ${style['circle']}`} onClick={() => changeTab(1)}>
            #01
          </div>
        )}
        {tab != 2 && (
          <div className={`${style['circle-2']} ${style['circle']}`} onClick={() => changeTab(2)}>
            #02
          </div>
        )}
        {tab != 3 && (
          <div className={`${style['circle-3']} ${style['circle']}`} onClick={() => changeTab(3)}>
            #03
          </div>
        )}
        {tab == 1 && <Tab1 size={size} />}
        {tab == 2 && <Tab2 size={size} />}
        {tab == 3 && <Tab3 size={size} />}
      </div>
    </>
  )
}

export default TabBox
