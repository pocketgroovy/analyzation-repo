import { useEffect, useState } from 'react'
import OfferCastLeftSearch from './offerCastLeftSearch'
import OfferCastRight from './OfferCastRight'
import style from './styleCastManager.module.css'

const CastManager = ({ data }: any) => {
  const [subscriber, setSubscriber] = useState(data?.castList[0])
  const [disable, setDisable] = useState(true)

  const changeDisableStatus = () => {
    setDisable(false)
  }

  useEffect(() => {
    const profileCode = sessionStorage.getItem('profileCode') || data?.castList[0]?.profileCode
    const subcriber = data?.castList.find((x: any) => x.profileCode == profileCode)
    if (subcriber) {
      setSubscriber(subcriber)
    } else {
      setSubscriber(data?.castList[0])
    }
  }, [])

  return (
    <>
      <div className={[style['offerCast-block'], style['pc']].join(' ')}>
        <div className={style['offerCast-block_frame']}>
          <OfferCastLeftSearch
            data={data}
            subscriber={subscriber}
            changeSelectedSubscriber={(subscriber: any) => {
              let storedValue = sessionStorage.getItem("onReload");
              storedValue = storedValue == null ? false : JSON.parse(storedValue)
              if (!storedValue) {
                setSubscriber(subscriber)
              }
            }}
          />
          <OfferCastRight subscriber={subscriber} data={data} />
        </div>
      </div>

      <div className={[style['offerCast-block'], style['sp']].join(' ')}>
        <div className={style['offerCast-block_frame']} style={{ display: 'unset' }}>
          <div style={{ display: !disable ? 'none' : 'block' }}>
            <OfferCastLeftSearch
              changeDisable={changeDisableStatus}
              data={data}
              subscriber={subscriber}
              changeSelectedSubscriber={(subscriber: any) => {
                let storedValue = sessionStorage.getItem("onReload");
                storedValue = storedValue == null ? false : JSON.parse(storedValue)
                if (!storedValue) {
                  setSubscriber(subscriber)
                }
              }}
            />
          </div>
          {!disable && (
            <>
              <div style={{ width: '100%' }} className={`${style['offerCast-right__list-back']} ${style['sp']}`}>
                <a className={[style['offerCast-right__list-back__item']].join('sp')} onClick={() => setDisable(true)}>
                  キャスト一覧へ戻る
                </a>
              </div>
              <OfferCastRight subscriber={subscriber} data={data} />
            </>
          )}
        </div>
      </div>
    </>
  )
}

export default CastManager
