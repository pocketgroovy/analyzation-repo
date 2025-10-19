/* eslint-disable @next/next/no-img-element */
import { useState } from 'react'
import {
  adjustCastName,
  getSubscriberStatusText,
  getOfferStatusText,
  hasNegativeTag,
  offerStatusForClient,
  subscriberStatusForClientCancel,
} from 'utils/jobConstant'
import RejectDetailModal from '../Modal/RejectDetailModal'
import style from './styleCastManager.module.css'
const CastListManager = ({ cast, data, changeSelectedSubscriber, subscriber, changeDisable }: any) => {
  const [openRejectDetailModal, setOpenRejectDetailModal] = useState(false)
  const [castSelect, setCastSelect] = useState()

  return (
    <>
      <ul className={style['offerCast-left__castlist']}>
        {cast.map((cast: any, index: number) => {
          return (
            <li
              key={index}
              style={{ padding: 'unset' }}
              className={`${style['offerCast-left__castlist--item']} ${
                subscriber.userId === cast.userId ? style['selected'] : ''
              }`}
              onClick={() => {
                sessionStorage.setItem('onReload', 'false')
                sessionStorage.setItem('profileCode', `${subscriber.profileCode}`)
                changeSelectedSubscriber(cast)
                if (changeDisable) {
                  changeDisable()
                }
              }}
            >
              <div style={{ display: 'flex' }}>
                <div style={{ paddingLeft: '4px', paddingTop: '4px', width: '35px' }}>
                  {cast.externalCheckFlg === 1 && (
                    <img
                      style={{ marginTop: '6px', width: 'unset', height: 'unset', borderRadius: 0 }}
                      className={style['lazyload']}
                      src="/images/icon-external.png"
                      alt=""
                    />
                  )}
                  {cast.candidateFlag === 1 && cast.externalCheckFlg !== 1 && (
                    <div style={{ width: '24px', height: '30px' }}></div>
                  )}
                  {cast.candidateFlag === 1 && (
                    <img
                      style={{ marginTop: '6px', width: 'unset', height: 'unset' }}
                      className={style['lazyload']}
                      src="/images/icon-pin.png"
                      alt=""
                    />
                  )}
                </div>
                <div
                  style={{ width: '93%', padding: '1rem 1rem 1rem 14px' }}
                  className={style['offerCast-left__index']}
                >
                  <div className={`${style['offerCast-left__thumb']} ${style['usrimg_c']}`}>
                    <img
                      style={{ width: '64px', height: '64px', objectFit: 'cover', borderRadius: '100%' }}
                      className={style['lazyload']}
                      src={cast.imagePath}
                      alt=""
                    />
                    {cast.logo !== null && cast.logo.castGenreImage === null && (
                      <div
                        className={style['offerCast-left__thumb__production_logo']}
                        style={{ backgroundImage: "url('/images/enterprise/prod-noimage.png')" }}
                      ></div>
                    )}
                    {cast.logo !== null && cast.logo.castGenreImage !== null && (
                      <div
                        className={style['offerCast-left__thumb__production_logo']}
                        style={{
                          backgroundImage: `url(/uploaded/castlist/${cast.logo.tagCastListId}/${cast.logo.castGenreImage})`,
                        }}
                      ></div>
                    )}
                  </div>
                  <div className={style['offerCast-left__castNameBox']}>
                    {cast.clientUnreadMessageCount !== 0 && (
                      <span className={style['offerCast-left__newBadge']}>●</span>
                    )}
                    <div className={style['offerCast-left__castName']}>
                      <a className={style['offerCast-left__castName--name']}>{adjustCastName(cast.nickname)}</a>
                      {cast.offerReject !== null && (
                        <div
                          className={style['offerCast-left__refuse']}
                          onClick={() => {
                            setCastSelect(cast)
                            setOpenRejectDetailModal(true)
                          }}
                        ></div>
                      )}
                      {data.job.jobType === 0 && (
                        <div
                          className={style['offerCast-left__status']}
                          style={{ marginLeft: `${cast.offerReject == null} ? 'auto' : '4px'` }}
                        >
                          {getSubscriberStatusText(cast.cancelType, cast.subscriberStatus, cast.settlementOrder)}
                        </div>
                      )}
                      {data.job.jobType === 1 && (
                        <div
                          className={style['offerCast-left__status']}
                          style={{ marginLeft: `${cast.offerReject == null} ? 'auto' : '4px'` }}
                        >
                          {cast.cancelType
                            ? subscriberStatusForClientCancel[cast.cancelType]
                            : getOfferStatusText(data.job.recruitmentEndDatetime, cast.subscriberStatus)}
                        </div>
                      )}
                    </div>
                    <div className={style['offerCast-left__row3']}>
                      <p className={style['offerCast-left__profileCode']}>{cast.profileCode}</p>
                      {hasNegativeTag(cast) && <span className={style['offerCast-left__attention']}>注意</span>}
                    </div>
                  </div>
                </div>
              </div>
            </li>
          )
        })}
      </ul>
      {openRejectDetailModal && (
        <RejectDetailModal
          open={openRejectDetailModal}
          data={castSelect}
          onClose={() => setOpenRejectDetailModal(false)}
        />
      )}
    </>
  )
}

export default CastListManager
