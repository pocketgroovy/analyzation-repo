import { useEffect, useState } from 'react'
import { setSeenFlag } from 'utils/jobConstant'
import style from './style.module.css'

const TabJob = ({ onChange, data }: any) => {
  const [active, setActive] = useState(1)

  const checkAnnounced = () => {
    const now = new Date().getTime()
    let inputTime = 0
    const weekTime = 8 * 24 * 60 * 60 * 1000
    if (data?.job?.selectionAnnouncement) inputTime = data.job.selectionAnnouncement
    if (now > (inputTime + weekTime)) return false
    return true
  }

  const checkRecommendCast = () => {
    const castRecommendList = data?.castRecommendList ?? []
    if (castRecommendList.length > 0) {
      return true
    }
    return false
  }

  useEffect(() => {
    const tabStogare = JSON.parse(sessionStorage.getItem('displayDetailMode' + data.job.id) || '1')
    setActive(tabStogare)
  }, [])

  const handleChangeTab = (value: number) => {
    setActive(value)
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
            オファー詳細
          </a>
          <a
            className={`${style['menu_item']} ${style['newbadge']} ${style[active === 2 ? 'current' : '']}`}
            onClick={() => {
              if (
                (data.job.jobType === 1 || (data.job.jobType === 0 && data.job.jobStatusCode >= 5)) &&
                data.castList.length > 0
              ) {
                handleChangeTab(2)
              }
            }}
          >
            {data.castList.length !== 0 && <span className={style['newbadge__icon']}>{data.castList.length}</span>}
            キャスト管理
          </a>
          {checkAnnounced() && checkRecommendCast() && (
            <a
              className={`${style['menu_item']} ${style['newbadge']} ${style[active === 3 ? 'current' : '']}`}
              onClick={() => {
                if (data.castRecommendList.length > 0 && setSeenFlag(data.castRecommendList[0].userId, data) !== null) {
                  handleChangeTab(3)
                }
              }}
            >
              {data.castRecommendList.length !== 0 && (
                <span className={style['newbadge__icon']}>{data.castRecommendList.length}</span>
              )}
              プロダクションからの提案
            </a>
          )}
        </div>
      </div>
    </>
  )
}

export default TabJob
