import { Dialog } from '@mui/material'
import React, { useState } from 'react'
import clientResource from 'services/clientResource'
import { formatCurrency } from 'utils/formats'
import InvoiceModalSuccess from '~/client/error/InvoiceModalSuccess'
import LoadingWave from '~/common/Loading/LoadingWave'
import style from './style.module.css'

export interface Props {
  open: boolean
  onClose: () => void
  data?: any
  id?: any 
  subscriber: any
}

const AddFreeModal = (props: Props) => {
  const [increaseType, setIncreaseType] = useState(1)
  const [addFee, setAddFee] = useState('')
  const [increaseCondition, setIncreaseCondition] = useState('')
  const [paymentFlag, setPaymentFlag] = useState(false)
  const [success, setSuccess] = useState(false)
  const [showLoading, setShowLoading] = useState(false)

  const handleChangeFee = (e: any) => {
    const re = /^[0-9\b]+$/
    if (e.target.value === '' || re.test(e.target.value)) {
      setAddFee(e.target.value)
    }
  }
  const convertData = () => {
    let calc = parseInt(addFee) + parseInt(props.data.appearanceFee)
    if (calc < 0) {
      setPaymentFlag(true)
    } else {
      setPaymentFlag(false)
    }
    if (addFee == '-') {
      setPaymentFlag(true)
    }

    let before = increaseCondition
    let after = increaseCondition.replace('\n', '<br>')
    while (before !== after) {
      before = before.replace('\n', '<br>')
      after = after.replace('\n', '<br>')
    }
    const condition = after
  }

  const save = async () => {
    setShowLoading(true)
    convertData()
    const dataSend = {
      id: props.id,
      increaseType: increaseType,
      addFee: addFee,
      increaseCondition: increaseCondition,
    }

    if (props.data.jobType == 0) {
      const result = await clientResource.updateFee(dataSend)
      setShowLoading(false)
      if (result.status == 200) {
        setSuccess(true)
      }
    } else {
      const result = await clientResource.updateOfferFee(dataSend)
      setShowLoading(false)
      if (result.status == 200) {
        setSuccess(true)
      }
    }
  }

  return (
    <>
      <Dialog open={props.open} onClose={props.onClose} maxWidth={'sm'}>
        <form className={style['block']} name="forms.form" noValidate>
          <div className={style['increase-head']}>報酬の増額</div>

          <ul className={style['increase-detail']}>
            <li className={style['increase-detail__item']}>
              <span className={style['increase-detail__col1']}>現在の報酬</span>
              <span className={style['increase-detail__col2']}>
                {formatCurrency(props.data.appearanceFee)}円
                <span className={style['increase-detail__col2__red']}>※決済済み</span>
              </span>
            </li>
            <li className={style['increase-detail__item']}>
              <span className={style['increase-detail__col1']}>
                <label htmlFor="condition">増額区分</label>
              </span>
              <span className={style['increase-detail__col3']}>
                <div>
                  <input
                      type="radio"
                      className={style['radio']}
                      id="condition1"
                      name="condition"
                      value={1}
                      onChange={(e: any) => setIncreaseType(e.target.value)}
                      checked={increaseType == 1}
                  />{' '}
                  <label htmlFor="condition1" className={style['radio-label']} style={{cursor: 'pointer'}}>報酬の増額</label>
                </div>
                <div>
                  <input
                    type="radio"
                    className={style['radio']}
                    id="condition2"
                    name="condition"
                    value={2}
                    onChange={(e: any) => setIncreaseType(e.target.value)}
                    checked={increaseType == 2}
                  />{' '}
                  <label htmlFor="condition2" className={style['radio-label']} style={{cursor: 'pointer'}}>実費増額</label>
                </div>
              </span>
            </li>
            <li className={style['increase-detail__item']}>
              <span className={style['increase-detail__col1']}>
                <label htmlFor="price">増額</label>
              </span>
              <span className={style['increase-detail__col2']}>
                <input type="text" id="price" placeholder="3000" required onChange={handleChangeFee} />
                円
                <br />
                <p style={{ marginTop: '2px', fontSize: '12px' }}>
                  金額は半角数字のみ入力ください。「カンマ（ , ）」入力不要。
                </p>
                { increaseType == 2 ? (
                  <p style={{
                    marginTop: '2px',
                    fontSize: '12px',
                    fontFamily: 'HiraginoSans-W6',
                    color: '#dc5851',
                    display: "flex"
                  }}>
                    ※実費増額は<p style={{fontWeight: "bold"}}>税込で入力</p>してください。
                  </p>
                ) : ('')
                }
              </span>
              <p className={[style['increase-detail__col2'], style['increase-detail__caution']].join(' ')}>
                ＜注意＞
                <br />
                オファー時に設定いただいた「報酬」は既にご決済されています。
                <br />
                「増額」の金額は元の報酬分を除いた「
                <span className={style['increase-detail__caution__bold']}>増額分の金額のみ</span>」入力してください。
              </p>
            </li>
            <li className={style['increase-detail__item']}>
              <span className={style['increase-detail__col1']}>
                <label htmlFor="condition">増額の条件</label>
              </span>
              <span className={style['increase-detail__col2']}>
                <textarea className={style['increase-detail__textarea']}
                  onChange={(e) => {
                    setIncreaseCondition(e.target.value)
                  }}
                  value={increaseCondition}
                  rows={4}
                  id="condition"
                  placeholder="例）
・撮影の延長に対応してくださったため
・追加撮影分のお支払い
・二次利用のため
・現場までの交通費"
                  style={{ width: '100%', fontSize: '16px', color: '#48485a' }}
                ></textarea>
                <p style={{ marginTop: '2px', fontSize: '12px' }}>
                  ご記入いただけると、スムーズな応対が可能です。
                </p>
              </span>
            </li>
          </ul>

          <p className={style['increase-caption']}>※報酬の変更は事務局の申請が承認され次第、キャストへ通知されます。</p>

          <div className={style['increase-btn-btn']}>
            <a className={style['increase-btn__cancel']} onClick={props.onClose}>
              キャンセル
            </a>
            <a
              className={style['increase-btn__submit']}
              onClick={() => {
                !paymentFlag && save()
              }}
            >
              増額する
            </a>
          </div>
        </form>
      </Dialog>
      {success && <InvoiceModalSuccess profileCode={props.subscriber.profileCode} open={success} onClose={() => setSuccess(false)} text={'報酬増額が申請されました'} />}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default AddFreeModal
