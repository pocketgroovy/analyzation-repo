import { Dialog } from '@mui/material'
import moment from 'moment'
import { useState } from 'react'
import clientResource from 'services/clientResource'
import { formatCurrency } from 'utils/formats'
import style from './rejectDetailModal.module.css'

export interface Props {
  onClose: () => void
  data?: any
  open: boolean
}

const RejectDetailModal = (props: Props) => {
  const [check, setCheck] = useState(false)
  const offerClick = () => {
    if (props.data.offerReject.reOfferRejectFlg == 0) {
      setTimeout(function () {
        window.location.href = '/client/cast-offer?casts=' + props.data.profileCode
      }, 500)
    }
  }

  const callApiDisableNoti = async () => {
    if (check) {
      props.onClose()
      const result = await clientResource.disableNotification(props.data.id)
    } else {
      props.onClose()
    }
  }

  return (
    <>
      <Dialog open={props.open} onClose={props.onClose} maxWidth="lg">
        <div className={style['modal-content']}>
          <div className={style['modal-share-frame']}>
            <div className={style['modal_offer_top']}>
              <p className={style['modal_offer_top__title']}>オファー不成立のご連絡</p>
              <a className={style['modal-box__close']} onClick={()=>callApiDisableNoti()}></a>
            </div>
            <div className={style['modal_offer_cast']}>
              <div
                className={[style['modal_offer_cast__pic'], style['usrimg_c']].join(' ')}
                style={{ backgroundImage: `url('${props.data.imagePath}')` }}
              ></div>
              <p className={style['modal_offer_cast__name']}>{props.data.nickname}</p>
            </div>
            <div className={style['modal_offer_main']}>
              <ul className={style['modal_offer_main__contents']}>
                <li className={[style['modal_offer_main__list'], style['modal_offer_main__list--gray']].join(' ')}>
                  主なオファー不成立の理由
                </li>
                <li className={[style['modal_offer_main__list'], style['modal_offer_main__list--white']].join(' ')}>
                  {props.data.offerReject.rejectTypeDisplayText}
                </li>
                {props.data.offerReject.rejectType == 1 && (
                  <li className={[style['modal_offer_main__list'], style['modal_offer_main__list--gray']].join(' ')}>
                    日程変更希望（調整可能な日時）
                  </li>
                )}
                {props.data.offerReject.rejectType == 1 && (
                  <li className={[style['modal_offer_main__list'], style['modal_offer_main__list--white']].join(' ')}>
                    {props.data.offerReject.scheduleUndecidedFlg == 1 && <p>予定が不透明で回答できない</p>}
                    {props.data.offerReject.scheduleUndecidedFlg == 0 && (
                      <ul className={style['modal_offer_main__list__schedule']}>
                        <li className={style['modal_offer_main__list__schedule__list']}>第一希望</li>
                        <li className={style['modal_offer_main__list__schedule__list']}>
                          {moment(props.data.offerReject.preferredDate1).format('YYYY/MM/DD')}
                        </li>
                        <li className={style['modal_offer_main__list__schedule__list']}>
                          {props.data.offerReject.preferredTimeTypeText1}
                        </li>
                      </ul>
                    )}
                    {props.data.offerReject.scheduleUndecidedFlg == 0 && (
                      <ul className={style['modal_offer_main__list__schedule']}>
                        <li className={style['modal_offer_main__list__schedule__list']}>第二希望</li>
                        <li className={style['modal_offer_main__list__schedule__list']}>
                          {moment(props.data.offerReject.preferredDate2).format('YYYY/MM/DD')}
                        </li>
                        <li className={style['modal_offer_main__list__schedule__list']}>
                          {props.data.offerReject.preferredTimeTypeText2}
                        </li>
                      </ul>
                    )}
                  </li>
                )}
                {props.data.offerReject.rejectType == 2 && (
                  <li className={[style['modal_offer_main__list'], style['modal_offer_main__list--gray']].join(' ')}>
                    検討可能な金額
                  </li>
                )}
                {props.data.offerReject.rejectType == 2 && (
                  <li
                    className={[style['modal_offer_main__list'], style['modal_offer_main__list--white']].join(' ')}
                  >
                    <span className={style['modal_offer_main__list__price']}>
                      {formatCurrency(props.data.offerReject.lowestAmount)}
                    </span>
                    <span className={style['modal_offer_main__list__yen']}>円〜</span>
                  </li>
                )}
                {props.data.offerReject.rejectType == 3 && (
                  <li className={[style['modal_offer_main__list'], style['modal_offer_main__list--gray']].join(' ')}>
                    断る理由
                  </li>
                )}
                {props.data.offerReject.rejectType == 3 && (
                  <li className={[style['modal_offer_main__list'], style['modal_offer_main__list--white']].join(' ')}>
                    <span className={style['modal_offer_main__list__period']}>
                      {props.data.offerReject.contractContentDisplayText}
                    </span>
                  </li>
                )}
                {props.data.offerReject.rejectType == 4 && (
                  <li className={[style['modal_offer_main__list'], style['modal_offer_main__list--gray']].join(' ')}>
                    契約期間
                  </li>
                )}
                {props.data.offerReject.rejectType == 4 && (
                  <li className={[style['modal_offer_main__list'], style['modal_offer_main__list--white']].join(' ')}>
                    <span className={style['modal_offer_main__list__day']}>
                      {moment(props.data.offerReject.contractExpirationDate).format('YYYY/MM/DD')}
                    </span>
                    <span className={style['modal_offer_main__list__contract']}>頃までの契約</span>
                  </li>
                )}

                <li className={[style['modal_offer_main__list'], style['modal_offer_main__list--gray']].join(' ')}>
                  【備考】補足や要望など
                </li>
                <li
                  className={[style['modal_offer_main__list'], style['modal_offer_main__list--white']].join(' ')}
                  style={{ whiteSpace: 'pre-line' }}
                >
                  {props.data.offerReject.freeText}
                </li>
              </ul>
            </div>
            <div className={style['modal_offer_bottom']}>
              <input
                onChange={() => setCheck(!check)}
                type="checkbox"
                id={`schedule-offer${props.data.id}`}
                name="checkbox"
                checked={check}
              />
              <label htmlFor={`schedule-offer${props.data.id}`}>次回以降このメッセージを表示しない</label>
              {props.data.offerReject.reOfferRejectFlg == 1 && (
                <p className={style['modal_offer_bottom__alert']}>
                  このキャストは「オファーの再提案を受けない」を選択しています。
                </p>
              )}
              <p style={{marginTop: '24px'}}
                className={[
                  style['modal_offer_bottom__btn'],
                  props.data.offerReject.reOfferRejectFlg == 0 && style['modal_offer_bottom__btn--on'],
                  props.data.offerReject.reOfferRejectFlg == 1 && style['modal_offer_bottom__btn--off'],
                ].join(' ')}
              >
                <a onClick={offerClick}>条件を変更して再度オファーする</a>
              </p>
              <p className={style['modal_offer_bottom__re']}>
                「過去オファーをコピーする」機能で簡単に再オファーいただけます。
                <a href="https://guide.cloudcasting.jp/howtouse/regist-offer/#i-9" rel="noreferrer" target="_blank">
                  詳しい使い方はこちら
                </a>
              </p>
            </div>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default RejectDetailModal
