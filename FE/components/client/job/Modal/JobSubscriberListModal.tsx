import { Dialog } from '@mui/material'
import moment from 'moment'
import { useState } from 'react'
import { copyToClipBoard } from 'utils/jobConstant'
import style from './style.module.css'

export interface Props {
  open: boolean
  onClose: () => void
  data?: any
}

const JobSubscriberListModal = (props: Props) => {
  const [openSuccess, setOpenSuccess] = useState(false)

  const handleOpenSuccessModal = async () => {
    copyToClipBoard(props.data.job.token)
    setOpenSuccess(true)
  }
  let subscriberUrl = ''
  try {
    subscriberUrl = location.protocol + '//' + location.host + '/subscriber/' + props.data.job.jobToken + '/login'
  } catch {
    subscriberUrl = ''
  }
  const displayEndDatetime = new Date(props.data.job.workEndDatetime)
  displayEndDatetime.setDate(displayEndDatetime.getDate() + 28)
  return (
    <>
      <Dialog open={props.open} onClose={props.onClose}>
        <div className={style['block']}>
          <div className={style['modal-share-frame']}>
            <div className={style['increase-head']}>候補者リスト</div>
            <div className={style['modal-share']}>
              {props.data.job.jobType === 0 && (
                <div className={`${style['modal-share__header']} ${style['recruitment']}`}>
                  <span className={style['modal-share__header--category']}>募集</span>
                  <span className={style['modal-share__header--title']}>{props.data.job.jobName}</span>
                </div>
              )}
              {props.data.job.jobType === 1 && (
                <div className={[style['modal-share__header'], style['nomination']].join(' ')}>
                  <span className={style['modal-share__header--category']}>指名</span>
                  <span className={style['modal-share__header--title']}>{props.data.job.jobName}</span>
                </div>
              )}
              <div className={style['modal-share__url']}>
                <p className={style['modal-share__url--item1']}>候補者リストのURL</p>
                <br />
                <p className={style['candidate-list-url']}>
                  <a href={subscriberUrl} target="_blank" rel="noreferrer">
                    {subscriberUrl}
                  </a>
                </p>
              </div>
              <div className={style['modal-share__block']} style={{ paddingTop: '24px' }}>
                <div className={`${style['modal-share__pass']} ${style['modal-share__pass-sp']}`}>
                  <p className={style['modal-share__pass--item1']}>パスワード</p>
                  <div className={style['modal-share__pass--item2']}>
                    <input type="text" id="" className={style['form-password']} value={props.data.job.token} />
                    <a
                      data-clipboard-target="#foo"
                      onClick={() => {
                        handleOpenSuccessModal()
                      }}
                    >
                      コピーする
                    </a>
                  </div>
                </div>
                <div className={style['modal-share__deadline modal-share__pass-sp']}>
                  <p className={style['modal-share__deadline--item1']}>有効期限</p>
                  <p className={style['modal-share__deadline--item2']}>
                    {moment(displayEndDatetime).format('yyyy年M月D日')}
                    <span>まで</span>
                  </p>
                </div>
              </div>
              <div className={style['modal-share__warning-text']}>
                <p className={style['modal-share__warning-text--item1']}>
                  ※このURLから関係者に共有することができます。関係者外への共有は利用規約違反となり罰則対象となります。取扱注意ください。
                </p>
                <span className={style['modal-share__warning-text--item2']}>
                  ※期限を過ぎるとこのページは自動的に削除されます
                </span>
              </div>
            </div>
            <div className={style['modal_bottom_offer']}>
              <div className={style['increase-btn']} style={{padding: '10px'}}>
                <a className={style['increase-btn__close']} onClick={props.onClose}>
                  閉じる
                </a>
              </div>
            </div>
          </div>
        </div>
      </Dialog>
      {openSuccess && (
        <Dialog open={openSuccess}>
          <div style={{ width: '311px', maxWidth: '640px' }}>
            <div style={{ padding: '20px', fontSize: '12px', color: '#333340' }}>パスワードをコピーしました</div>
            <div className={style['modal-footer']}>
              <button className={style['btn__yes']} onClick={() => setOpenSuccess(!openSuccess)}>
                はい
              </button>
            </div>
          </div>
        </Dialog>
      )}
    </>
  )
}

export default JobSubscriberListModal
