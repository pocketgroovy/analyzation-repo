import { Dialog } from '@mui/material'
import _ from 'lodash'
import moment from 'moment'
import Head from 'next/head'
import { useState } from 'react'
import clientResource from 'services/clientResource'
import { checkCreditCardBrand } from 'utils/jobConstant/creditCard'
import SuccessMessage from '~/client/error/SuccessMessage'
import LoadingWave from '~/common/Loading/LoadingWave'
import SettlementConfirmModal from './SettlementConfirmModal'
import style from './style.module.css'
export interface Props {
  open: boolean
  onClose: () => void
  data?: any
  settlement: any
}

const SettlementInputModal = (props: Props) => {
  const [creditNumber, setCreditNumber] = useState()
  const [securityCode, setSecurityCode] = useState()
  const [limitMonth, setLimitMonth] = useState(_.range(1, 12 + 1))
  const [limitYear, setLimitYear] = useState(
    _.range(parseInt(moment().format('YY')), parseInt(moment().format('YY')) + 20 + 1)
  )
  const [month, setMonth] = useState('')
  const [year, setYear] = useState('')
  const [resultCheck, setResultCheck] = useState(false)
  const [openConfirmModal, setOpenConfirmModal] = useState(false)
  const [dataCredit, setDataCredit] = useState<any>()
  const [showLoading, setShowLoading] = useState(false)

  const handleChangeCode = (e: any) => {
    const re = /^[0-9\b]+$/
    if (e.target.value === '' || re.test(e.target.value)) {
      if (e.target.name == 'number') {
        setCreditNumber(e.target.value)
      } else {
        setSecurityCode(e.target.value)
      }
    }
  }

  const fetchApiCheckCard = async (token: string) => {
    setShowLoading(true)
    const dataCheckCard = {
      limitMonth: month,
      limitYear: year,
      token,
      number: creditNumber,
      securityCode: securityCode
    }
    const result = await clientResource.checkCard(dataCheckCard)
    setShowLoading(false)
    if (result.data.result) {
      document.getElementById('Token')?.setAttribute('value', '')
      window.SpsvApi.spsvCreateToken(creditNumber, year, month, securityCode, '', '', '', '', '')
      const timerId = setInterval(() => {
        const _token = document.getElementById('Token')?.getAttribute('value')
        if (_token) {
          const credit = {
            limitYear: +year,
            limitMonth: +month,
            creditCompanyName: checkCreditCardBrand(creditNumber),
            token: _token,
            number: creditNumber,
            securityCode: securityCode
          }
          setDataCredit(credit)
          setOpenConfirmModal(true)
          clearInterval(timerId)
        }
      }, 100)
    } else {
      document.getElementById('Token')?.setAttribute('value', '')
      setResultCheck(true)
    }
  }

  const handleVerifyCard = () => {
    if (!creditNumber || !securityCode) {
      setResultCheck(true)
    } else {
      window.SpsvApi.spsvCreateToken(creditNumber, year, month, securityCode, '', '', '', '', '')
      const timerId = setInterval(() => {
        const _token = document.getElementById('Token')?.getAttribute('value')
        if (_token) {
          fetchApiCheckCard(_token)
          clearInterval(timerId)
        }
      }, 100)
    }
  }
  return (
    <>
      <Head>
        <script>
          {`function setToken (token,card) {
            var element = document.getElementById('Token');
            element.value = token
          }`}
        </script>
      </Head>
      <Dialog open={props.open} onClose={props.onClose} maxWidth="lg">
        <form className={style['block-input-card']} name="forms.form" noValidate>
          <div className={style['increase-head']}>カード情報入力</div>
          <div className={style['offer-modal']}>
            <div className={style['settlement-input']}>
              <div className={style['settlement-input-list']}>
                <dl className={style['settlement-input-list__list']}>
                  <dt className={style['settlement-input-list__list--item1']}>カード番号</dt>
                  <dd className={style['settlement-input-list__list--item2']}>
                    <div className={style['settlement-input-list__input--cardNumber']}>
                      <input
                        type="text"
                        name="number"
                        required
                        placeholder="0000000000000000"
                        onChange={handleChangeCode}
                      ></input>
                    </div>
                  </dd>
                </dl>
                <dl className={style['settlement-input-list__list']}>
                  <dt className={style['settlement-input-list__list--item1']}>セキュリティコード</dt>
                  <dd className={style['settlement-input-list__list--item2']}>
                    <div className={style['settlement-input-list__input--cardCode']}>
                      <input name="securityCode" required placeholder="0000" onChange={handleChangeCode}></input>
                    </div>
                  </dd>
                </dl>
                <dl className={style['settlement-input-list__list']}>
                  <dt className={style['settlement-input-list__list--item1']}>有効期限</dt>
                  <dd className={style['settlement-input-list__list--item2']}>
                    <div className={style['settlement-input-list__regidate']}>
                      <div className={style['settlement-input-list__regidate--cardDeadline']}>
                        <select
                          value={month}
                          name="limitMonth"
                          required
                          onChange={(e: any) => setMonth(e.target.value)}
                        >
                          {Object.keys(limitMonth).map((value: any) => (
                            <option key={value} value={limitMonth[value]}>
                              {limitMonth[value]}
                            </option>
                          ))}
                        </select>
                        <p>月</p>
                      </div>
                      <div className={style['settlement-input-list__regidate--cardDeadline']}>
                        <select value={year} name="limitYear" required onChange={(e: any) => setYear(e.target.value)}>
                          {Object.keys(limitYear).map((key: any) => (
                            <option key={key} value={limitYear[key]}>
                              {limitYear[key]}
                            </option>
                          ))}
                        </select>
                        <p>年</p>
                      </div>
                    </div>
                  </dd>
                </dl>
              </div>
            </div>
          </div>
          <div className={style['modal_bottom_offer']}>
            <div className={style['increase-btn']}>
              <a className={style['increase-btn__cancel']} onClick={props.onClose}>
                戻る
              </a>
              <a
                className={style['increase-btn__input']}
                id="tokenButton"
                onClick={() => handleVerifyCard()}
              >
                決済を確定する
              </a>
              <input type="hidden" name="token" id="Token" />
            </div>
          </div>
        </form>
      </Dialog>
      {resultCheck && (
        <SuccessMessage onClose={() => setResultCheck(false)} text={'クレジットカード情報をご確認のうえ再入力してください'} />
      )}
      {openConfirmModal && <SettlementConfirmModal settlement={props.settlement} credit={dataCredit} data={props.data} open={openConfirmModal} onClose={() => setOpenConfirmModal(false)} />}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default SettlementInputModal
