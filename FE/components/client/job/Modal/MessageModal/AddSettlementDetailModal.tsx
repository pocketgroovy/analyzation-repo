import { Dialog } from '@mui/material'
import _ from 'lodash'
import moment from 'moment'
import Head from 'next/head'
import { useEffect, useState } from 'react'
import clientResource from 'services/clientResource'
import { formatCurrency } from 'utils/formats'
import { checkCreditCardBrand } from 'utils/jobConstant/creditCard'
import SuccessMessage from '~/client/error/SuccessMessage'
import LoadingWave from '~/common/Loading/LoadingWave'
import AddSettlementConfirmModal from './AddSettlementConfirmModal'
import style from './style.module.css'

export interface Props {
  onClose: () => void
  data?: any
  job?: any
  subscriber?: any
  messageId: any
  subscriberId: any
}

const AddSettlementDetailModal = (props: Props) => {
  const [settlement, setSettlement] = useState<any>()
  const [openConfirmModal, setOpenConfirmModal] = useState(false)
  const [creditNumber, setCreditNumber] = useState('')
  const [securityCode, setSecurityCode] = useState('')
  const [limitMonth, setLimitMonth] = useState(_.range(1, 12 + 1))
  const [limitYear, setLimitYear] = useState(
    _.range(parseInt(moment().format('YY')), parseInt(moment().format('YY')) + 20 + 1)
  )
  const [month, setMonth] = useState('')
  const [year, setYear] = useState('')
  const [errorValidate, setErrorValidate] = useState(false)
  const [errorValidateCode, setErrorValidateCode] = useState(false)
  const [resultCheck, setResultCheck] = useState(false)
  const [dataCredit, setDataCredit] = useState<any>()
  const [showLoading, setShowLoading] = useState(false)

  const fetchSettlement = async () => {
    if (props.data.job.jobType == 0) {
      const result = await clientResource.getUpdateCaluculateJob(props.subscriberId, props.messageId)
      setSettlement(result?.data)
    } else {
      const result = await clientResource.getUpdateCaluculateOffer(props.subscriberId, props.messageId)
      setSettlement(result?.data)
    }
  }

  const handleChangeCardNumber = (e: any) => {
    const re = /^[0-9\b]+$/
    if (e.target.value !== '' || re.test(e.target.value)) {
      setErrorValidate(false)
      setCreditNumber(e.target.value)
    } else {
      setErrorValidate(true)
    }
  }

  const handleChangeSecurityCode = (e: any) => {
    const re = /^[0-9]{3,4}$/
    if (e.target.value !== '' || re.test(e.target.value)) {
      setErrorValidateCode(false)
      setSecurityCode(e.target.value)
    } else {
      setErrorValidateCode(true)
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

  useEffect(() => {
    fetchSettlement()
  }, [])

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
      <Dialog 
        open={true} 
        onClose={props.onClose} 
        maxWidth={'sm'} 
        style={{ overflowY: 'auto', maxHeight: 'unset' }} 
        PaperProps={{
          sx: {
          overflowY: 'auto',
          },}}>
        <div className={style['block']}>
          <div className={style['modal-header']}>決済内容の確認（カード情報入力）</div>
          <section className={[style['modal-body'], style['form']].join(' ')} style={{ marginBottom: 0 }}>
            <div className={style['settlement-modal-top-wrap']}>
              <div className={style['title']}>{props.job.jobName}</div>
              <div className={style['id']}>
                <span>案件ID：</span>
                {props.job.jobToken}
              </div>
            </div>
            <div className={[style['settlement-modal-cast-data'], style['no-cast-img']].join(' ')}>
              <div className={style['data']}>
                <div className={style['name']}>
                  <span>キャスト名：</span>
                  {props.subscriber.nickname}
                </div>
                <div className={style['code']}>
                  <span>プロフィールコード：</span>
                  {props.subscriber.profileCode}
                </div>
              </div>
            </div>

            <table className={style['table-modal-increase']} style={{marginLeft: '10px'}}>
              <tr>
                <th style={{textAlign: 'left'}}>
                  <p style={{display: 'inline-block'}}>増額報酬</p>
                  {settlement?.increaseType == 2 && <p style={{display: 'inline-block'}}>（税込）</p>}
                  </th>
                <td>{formatCurrency(settlement?.remuneration || 0)} 円</td>
              </tr>
              <tr>
                <th style={{textAlign: 'left'}}>増額条件</th>
                <td style={{ whiteSpace: 'pre-wrap', textAlign: 'left' }}>{settlement?.increaseCondition}</td>
              </tr>
              <tr>
                <th style={{textAlign: 'left'}}>
                  <p style={{display: 'inline-block'}}>システム利用料</p>
                  {settlement?.increaseType == 2 && <p style={{display: 'inline-block'}}>（税込）</p>}
                  <a
                    href="https://guide.cloudcasting.jp/charge/"
                    rel="noreferrer"
                    className={style['icon-link']}
                    target="_blank"
                  >
                    <span className={style['icon-quest']}></span>
                  </a>
                </th>
                <td>
                  {formatCurrency(
                    settlement?.matchingCommissionCost * (settlement?.count - settlement?.matchingCommissionFreeCount) +
                      settlement?.overMatchingCommissionCost || 0
                  )}{' '}
                  円
                </td>
              </tr>
              {settlement?.increaseType != 2 && (
                <tr>
                  <th style={{textAlign: 'left'}}>消費税</th>
                  <td>{formatCurrency(settlement?.consumptionTaxCost || 0)} 円</td>
              </tr>
              )}
              <tr>
                <th className={style['th-goukei']} style={{textAlign: 'left'}}>合計（税込）</th>
                <td className={style['td-goukei']}>{formatCurrency(settlement?.invoiceAmount || 0)} 円</td>
              </tr>
            </table>

            <table className={style['table-modal-increase']}>
              <tr>
                <th>お支払い方法</th>
                <td>カード決済</td>
              </tr>
            </table>

            <div style={{ marginBottom: '20px', fontSize: '12px' }}>
              <p style={{ margin: 0 }}>
                法人の方は、お支払い手続きに「請求書発行（月末締め翌月未払い）」と「カード決済」をご利用いただけます。
              </p>
              <p style={{ margin: 0 }}>ご希望に応じて、アカウント情報編集から決済方法を選択してください。</p>
              <p style={{ margin: 0 }}>
                <a href="https://cloudcasting.jp/client/edit">[アカウント情報を編集する]</a>
              </p>
            </div>

            <form className={style['block']} name="forms.form" noValidate>
              <div className={style['block']}>
                <div className={style['settlement-modal-top-wrap']}>
                  <div>カード情報入力</div>
                </div>
                <section className={[style['modal-body'], style['form']].join(' ')}>
                  <section>
                    <div>
                      カード番号
                      {(creditNumber == '' || errorValidate) && <span className={style['inputRequired']}>（必須）</span>}
                    </div>
                    <div className={style['form-input_card']}>
                      <input
                        type="text"
                        className={style['form-control']}
                        style={{ outline: 'none' }}
                        name="number"
                        required
                        placeholder="半角数字14から16文字まで"
                        onChange={handleChangeCardNumber}
                      ></input>
                    </div>
                  </section>
                  <section>
                    <div>有効期限</div>
                    <div>
                      <select
                        value={month}
                        className={style['form-control_select']}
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
                    </div>
                    <div>
                      <select
                        value={year}
                        className={style['form-control_select']}
                        name="limitYear"
                        required
                        onChange={(e: any) => setYear(e.target.value)}
                      >
                        {Object.keys(limitYear).map((key: any) => (
                          <option key={key} value={limitYear[key]}>
                            {limitYear[key]}
                          </option>
                        ))}
                      </select>
                    </div>
                  </section>
                  <section>
                    <div>
                      セキュリティコード
                      {(securityCode == '' || errorValidateCode) && <span className={style['inputRequired']}>（必須）</span>}
                    </div>
                    <div className={style['form-input_card']}>
                      <input
                        className={style['form-control']}
                        type="text"
                        style={{ outline: 'none' }}
                        name="securityCode"
                        onChange={handleChangeSecurityCode}
                        required
                        placeholder="半角数字3から4文字まで"
                      />
                    </div>
                  </section>
                </section>
              </div>
            </form>
          </section>
          <div className={style['modal-footer']} style={{ marginTop: 0 }}>
            <a
              className={[style['btn'], style['btn-pink'], (creditNumber == '' || securityCode == '' || errorValidate || errorValidateCode) ? style['disabled'] : ''].join(' ')}
              id="tokenButton"
              onClick={() => handleVerifyCard()}
            >
              次へ進む
            </a>
            {settlement?.invoiceAmount == 0 && (
              <a className={[style['btn'], style['btn-pink']].join(' ')} onClick={() => handleVerifyCard()}>
                決済を確定する
              </a>
            )}
            <a className={[style['btn'], style['btn-white']].join(' ')} onClick={props.onClose}>
              戻る
            </a>

            <input type="hidden" name="token" id="Token" />
          </div>
        </div>
      </Dialog>
      {openConfirmModal && (
        <AddSettlementConfirmModal
          settlement={settlement}
          subscriber={props.subscriber}
          data={props.data}
          open={openConfirmModal}
          credit={dataCredit}
          messageId={props.messageId}
          onClose={() => setOpenConfirmModal(false)}
        />
      )}
      {resultCheck && (
        <SuccessMessage
          onClose={() => setResultCheck(false)}
          text={'クレジットカード情報をご確認のうえ再入力してください'}
        />
      )}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default AddSettlementDetailModal
